// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

/**
 * Input for {@link InMemoryFileStore#createFileMetadata}.
 * When {@code status = active}, all three of {@code sizeBytes}, {@code checksum},
 * and {@code storageRef} MUST be non-null.
 */
public record FileMetadataInput(
        String scope,
        String ownerUsrId,
        String name,
        String contentType,
        Long sizeBytes,        // null ok if status = pending
        Checksum checksum,     // null ok if status = pending
        String storageRef,     // null ok if status = pending
        FileStatus status      // pending or active only (not deleted at create)
) {}
