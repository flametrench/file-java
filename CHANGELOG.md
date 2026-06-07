# Changelog

## [v0.4.0] — 2026-06-07

### Added
- Initial release: file-metadata primitive implementing [ADR 0020](https://github.com/flametrench/spec/blob/main/decisions/0020-file-metadata-primitive.md).
- `FileMetadata` record: `id` (file_<32hex>/UUIDv7), `scope`, `owner_usr_id`, `name` (mutable), `content_type` (immutable), `size_bytes`/`checksum`/`storage_ref` (null while pending, non-null + immutable once active), `status` (pending/active/deleted), `created_at`, `updated_at`.
- `InMemoryFileStore`: `createFileMetadata`, `getFileMetadata`, `updateFileMetadata`, `deleteFileMetadata` with full lifecycle enforcement (pending→active, pending→deleted, active→deleted; deleted terminal; byte-facts immutable once set).
- `Checksum` record: `algo` (sha-256), `value` (64 lowercase hex).
- `InvalidFormatError(field)`, `PreconditionError`, `NotFoundError`.
- Conformance test harness wired to `file-metadata/lifecycle-shape.json` (spec@aaf66ae, 5 tests, superset matching).
