// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

public class FileError extends RuntimeException {
    public FileError(String message) {
        super(message);
    }
}
