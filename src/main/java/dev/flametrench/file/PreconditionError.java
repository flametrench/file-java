// Copyright 2026 NDC Digital, LLC
// SPDX-License-Identifier: Apache-2.0

package dev.flametrench.file;

/** Raised for immutability violations and invalid lifecycle transitions. */
public class PreconditionError extends FileError {
    public PreconditionError(String message) {
        super(message);
    }
}
