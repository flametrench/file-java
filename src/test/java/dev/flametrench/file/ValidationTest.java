// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link InMemoryFileStore} validation and lifecycle enforcement (ADR 0020).
 * Covers {@link InvalidFormatError} field paths and {@link PreconditionError} transitions.
 */
class ValidationTest {

    private static final String VALID_SCOPE    = "org_0190f2a81b3c7abc8123000000000004";
    private static final String VALID_OWNER    = "usr_0190f2a81b3c7abc8123000000000002";
    private static final String VALID_CT       = "application/pdf";
    private static final Checksum VALID_CS     =
            new Checksum("sha-256", "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855");
    private static final String VALID_REF      = "s3://bucket/key";

    private FileMetadataInput activeInput() {
        return new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "file.txt", VALID_CT,
                1024L, VALID_CS, VALID_REF, FileStatus.active);
    }

    private FileMetadataInput pendingInput() {
        return new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "file.bin", VALID_CT,
                null, null, null, FileStatus.pending);
    }

    // ── scope ─────────────────────────────────────────────────────────────────

    @Test
    void scope_null_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(null, VALID_OWNER, "f.txt", VALID_CT,
                                1024L, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("scope", ex.field());
    }

    @Test
    void scope_wrong_prefix_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput("usr_0190f2a81b3c7abc8123000000000004",
                                VALID_OWNER, "f.txt", VALID_CT,
                                1024L, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("scope", ex.field());
    }

    @Test
    void scope_bare_uuid_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput("0190f2a81b3c7abc8123000000000004",
                                VALID_OWNER, "f.txt", VALID_CT,
                                1024L, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("scope", ex.field());
    }

    // ── owner_usr_id ──────────────────────────────────────────────────────────

    @Test
    void owner_null_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE, null, "f.txt", VALID_CT,
                                1024L, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("owner_usr_id", ex.field());
    }

    @Test
    void owner_wrong_prefix_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE,
                                "org_0190f2a81b3c7abc8123000000000002",
                                "f.txt", VALID_CT, 1024L, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("owner_usr_id", ex.field());
    }

    // ── content_type ──────────────────────────────────────────────────────────

    @Test
    void content_type_null_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "f.txt", null,
                                1024L, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("content_type", ex.field());
    }

    @Test
    void content_type_no_slash_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "f.txt", "image",
                                1024L, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("content_type", ex.field());
    }

    @Test
    void content_type_with_slash_accepted() {
        assertDoesNotThrow(() -> new InMemoryFileStore().createFileMetadata(
                new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "f.txt", "image/png",
                        1024L, VALID_CS, VALID_REF, FileStatus.active)));
    }

    // ── status ────────────────────────────────────────────────────────────────

    @Test
    void status_deleted_at_create_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "f.txt", VALID_CT,
                                1024L, VALID_CS, VALID_REF, FileStatus.deleted)));
        assertEquals("status", ex.field());
    }

    // ── active create requires byte-facts ─────────────────────────────────────

    @Test
    void active_create_missing_size_bytes_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "f.txt", VALID_CT,
                                null, VALID_CS, VALID_REF, FileStatus.active)));
        assertEquals("size_bytes", ex.field());
    }

    @Test
    void active_create_missing_checksum_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "f.txt", VALID_CT,
                                1024L, null, VALID_REF, FileStatus.active)));
        assertEquals("checksum", ex.field());
    }

    @Test
    void active_create_missing_storage_ref_throws() {
        var ex = assertThrows(InvalidFormatError.class,
                () -> new InMemoryFileStore().createFileMetadata(
                        new FileMetadataInput(VALID_SCOPE, VALID_OWNER, "f.txt", VALID_CT,
                                1024L, VALID_CS, null, FileStatus.active)));
        assertEquals("storage_ref", ex.field());
    }

    // ── lifecycle: deleted is terminal ────────────────────────────────────────

    @Test
    void update_deleted_file_throws() {
        InMemoryFileStore store = new InMemoryFileStore();
        String id = store.createFileMetadata(activeInput());
        store.deleteFileMetadata(id);

        var ex = assertThrows(PreconditionError.class,
                () -> store.updateFileMetadata(
                        new UpdateFileMetadataInput(id, "new-name.txt", null, null, null, null)));
        assertTrue(ex.getMessage().contains(id));
    }

    @Test
    void delete_deleted_file_throws() {
        InMemoryFileStore store = new InMemoryFileStore();
        String id = store.createFileMetadata(activeInput());
        store.deleteFileMetadata(id);

        assertThrows(PreconditionError.class, () -> store.deleteFileMetadata(id));
    }

    // ── pending→active requires all byte-facts ────────────────────────────────

    @Test
    void activate_missing_size_bytes_throws() {
        InMemoryFileStore store = new InMemoryFileStore();
        String id = store.createFileMetadata(pendingInput());

        var ex = assertThrows(InvalidFormatError.class,
                () -> store.updateFileMetadata(
                        new UpdateFileMetadataInput(id, null, "active", null, VALID_CS, VALID_REF)));
        assertEquals("size_bytes", ex.field());
    }

    @Test
    void activate_missing_checksum_throws() {
        InMemoryFileStore store = new InMemoryFileStore();
        String id = store.createFileMetadata(pendingInput());

        var ex = assertThrows(InvalidFormatError.class,
                () -> store.updateFileMetadata(
                        new UpdateFileMetadataInput(id, null, "active", 1024L, null, VALID_REF)));
        assertEquals("checksum", ex.field());
    }

    @Test
    void activate_missing_storage_ref_throws() {
        InMemoryFileStore store = new InMemoryFileStore();
        String id = store.createFileMetadata(pendingInput());

        var ex = assertThrows(InvalidFormatError.class,
                () -> store.updateFileMetadata(
                        new UpdateFileMetadataInput(id, null, "active", 1024L, VALID_CS, null)));
        assertEquals("storage_ref", ex.field());
    }

    @Test
    void activate_non_pending_throws() {
        InMemoryFileStore store = new InMemoryFileStore();
        String id = store.createFileMetadata(activeInput());

        assertThrows(PreconditionError.class,
                () -> store.updateFileMetadata(
                        new UpdateFileMetadataInput(id, null, "active", 2048L, VALID_CS, VALID_REF)));
    }

    // ── get unknown ──────────────────────────────────────────────────────────

    @Test
    void get_unknown_throws() {
        assertThrows(NotFoundError.class,
                () -> new InMemoryFileStore().getFileMetadata("file_000000000000000000000000000000ff"));
    }
}
