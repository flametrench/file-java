// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

/** ADR 0020 file lifecycle. Valid transitions: pending→active, pending→deleted, active→deleted. */
public enum FileStatus {
    pending,
    active,
    deleted
}
