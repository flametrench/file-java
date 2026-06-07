// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

public class InvalidFormatError extends FileError {

    private final String field;

    public InvalidFormatError(String field) {
        super("Invalid format for field: " + field);
        this.field = field;
    }

    public String field() {
        return field;
    }
}
