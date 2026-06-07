// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

import java.time.Instant;

/**
 * An immutable file-metadata record (ADR 0020).
 *
 * <p>{@code sizeBytes}, {@code checksum}, and {@code storageRef} are null while
 * {@code status == pending} and become non-null (and immutable) on
 * {@code pending → active} transition or at create when starting as {@code active}.
 */
public record FileMetadata(
        String id,             // file_<32hex>; UUIDv7 underneath
        String scope,          // org_<32hex>; immutable after create
        String ownerUsrId,     // usr_<32hex>; immutable after create
        String name,           // mutable
        String contentType,    // immutable after create
        Long sizeBytes,        // null while pending; immutable once set
        Checksum checksum,     // null while pending; immutable once set
        String storageRef,     // null while pending; immutable once set; opaque adopter pointer
        FileStatus status,
        Instant createdAt,
        Instant updatedAt
) {}
