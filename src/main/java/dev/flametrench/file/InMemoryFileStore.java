// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

import dev.flametrench.ids.Id;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reference in-memory FileStore. Behaviorally spec-conformant for ADR 0020:
 * lifecycle enforced (pending→active, pending→deleted, active→deleted, deleted terminal);
 * byte-facts (size_bytes/checksum/storage_ref) immutable once set at active;
 * content_type/owner_usr_id/scope immutable after create; name is mutable.
 */
public class InMemoryFileStore {

    private final Map<String, FileMetadata> files = new LinkedHashMap<>();
    private final Clock clock;

    public InMemoryFileStore() {
        this(Clock.systemUTC());
    }

    public InMemoryFileStore(Clock clock) {
        this.clock = clock;
    }

    /**
     * Register new file metadata. Status must be {@code pending} or {@code active}.
     * When active, all three byte-facts must be non-null.
     *
     * @return the {@code file_<32hex>} id
     * @throws InvalidFormatError if input fails shape validation
     */
    public String createFileMetadata(FileMetadataInput input) {
        validate(input);

        String id = Id.generate("file");
        Instant now = Instant.now(clock);

        FileMetadata metadata = new FileMetadata(
                id,
                input.scope(),
                input.ownerUsrId(),
                input.name(),
                input.contentType(),
                input.sizeBytes(),
                input.checksum(),
                input.storageRef(),
                input.status(),
                now,
                now
        );
        files.put(id, metadata);
        return id;
    }

    /**
     * Fetch file metadata by id.
     *
     * @throws NotFoundError if not found
     */
    public FileMetadata getFileMetadata(String id) {
        FileMetadata f = files.get(id);
        if (f == null) throw new NotFoundError(id);
        return f;
    }

    /**
     * Partial update. Handles {@code pending → active} activation (supplying all byte-facts)
     * and name-only updates. Deleted records accept no updates.
     *
     * @throws NotFoundError      if not found
     * @throws InvalidFormatError if activation is missing required byte-facts
     * @throws PreconditionError  if the record is deleted, or if activating a non-pending record
     */
    public FileMetadata updateFileMetadata(UpdateFileMetadataInput input) {
        FileMetadata f = getFileMetadata(input.id());

        if (f.status() == FileStatus.deleted) {
            throw new PreconditionError(
                    "File " + input.id() + " is deleted and accepts no further updates");
        }

        String name = input.name() != null ? input.name() : f.name();
        FileStatus newStatus = f.status();
        Long sizeBytes = f.sizeBytes();
        Checksum checksum = f.checksum();
        String storageRef = f.storageRef();

        if (input.status() != null) {
            FileStatus target = FileStatus.valueOf(input.status());
            if (target == FileStatus.active) {
                if (f.status() != FileStatus.pending) {
                    throw new PreconditionError(
                            "File " + input.id() + " is not pending; cannot activate");
                }
                if (input.sizeBytes() == null) throw new InvalidFormatError("size_bytes");
                if (input.checksum() == null) throw new InvalidFormatError("checksum");
                if (input.storageRef() == null) throw new InvalidFormatError("storage_ref");
                sizeBytes = input.sizeBytes();
                checksum = input.checksum();
                storageRef = input.storageRef();
            }
            newStatus = target;
        }

        FileMetadata updated = new FileMetadata(
                f.id(), f.scope(), f.ownerUsrId(), name,
                f.contentType(), sizeBytes, checksum, storageRef,
                newStatus, f.createdAt(), Instant.now(clock)
        );
        files.put(f.id(), updated);
        return updated;
    }

    /**
     * Soft-delete a file. Transitions status to {@code deleted}; record is retained.
     *
     * @throws NotFoundError     if not found
     * @throws PreconditionError if already deleted
     */
    public void deleteFileMetadata(String id) {
        FileMetadata f = getFileMetadata(id);
        if (f.status() == FileStatus.deleted) {
            throw new PreconditionError("File " + id + " is already deleted");
        }
        files.put(id, new FileMetadata(
                f.id(), f.scope(), f.ownerUsrId(), f.name(),
                f.contentType(), f.sizeBytes(), f.checksum(), f.storageRef(),
                FileStatus.deleted, f.createdAt(), Instant.now(clock)
        ));
    }

    private void validate(FileMetadataInput input) {
        if (input.scope() == null || input.scope().isBlank()) throw new InvalidFormatError("scope");
        if (input.ownerUsrId() == null || input.ownerUsrId().isBlank()) throw new InvalidFormatError("owner_usr_id");
        if (input.name() == null || input.name().isBlank()) throw new InvalidFormatError("name");
        if (input.contentType() == null || input.contentType().isBlank()) throw new InvalidFormatError("content_type");
        if (input.status() == null) throw new InvalidFormatError("status");
        if (input.status() == FileStatus.deleted) throw new InvalidFormatError("status");
        if (input.status() == FileStatus.active) {
            if (input.sizeBytes() == null) throw new InvalidFormatError("size_bytes");
            if (input.checksum() == null) throw new InvalidFormatError("checksum");
            if (input.storageRef() == null) throw new InvalidFormatError("storage_ref");
        }
    }
}
