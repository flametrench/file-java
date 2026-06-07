// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

/**
 * File content checksum. {@code algo} is {@code "sha-256"} (the only v0.4 algorithm);
 * {@code value} is 64 lowercase hex characters.
 */
public record Checksum(String algo, String value) {}
