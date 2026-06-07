// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

/**
 * Partial-update input for {@link InMemoryFileStore#updateFileMetadata}.
 * Null fields mean "no change". When {@code status = "active"} all three of
 * {@code sizeBytes}, {@code checksum}, and {@code storageRef} MUST be non-null.
 */
public record UpdateFileMetadataInput(
        String id,
        String name,        // null = no change
        String status,      // null = no change; "active" triggers pending→active activation
        Long sizeBytes,     // required when activating; null = no change otherwise
        Checksum checksum,  // required when activating; null = no change otherwise
        String storageRef   // required when activating; null = no change otherwise
) {}
