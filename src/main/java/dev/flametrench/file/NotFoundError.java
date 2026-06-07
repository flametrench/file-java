// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

public class NotFoundError extends FileError {
    public NotFoundError(String id) {
        super("File metadata not found: " + id);
    }
}
