/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime.obj;

import java.util.Objects;

/**
 * RPL symbol object (quoted name), e.g. {@code 'X'}.
 *
 * <p>This is a minimal symbolic representation used to support HP-style
 * symbolic wrapping such as:</p>
 *
 * <pre>
 * 'X' ABS  ->  'ABS(X)'
 * </pre>
 *
 * <p>This is not (yet) a full symbolic algebra system.</p>
 */
public final class RplSymbol implements RplObject {

    /** Raw symbol name without quotes (e.g. {@code X}). */
    public final String name;

    /**
     * Creates a new symbol.
     *
     * @param name symbol name without quotes
     */
    public RplSymbol(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    /**
     * ABS on a symbol returns a wrapped symbolic form.
     *
     * @return {@code 'ABS(name)'}
     */
    @Override
    public RplObject abs() {
        return new RplSymbol("ABS(" + name + ")");
    }

    @Override
    public String toString() {
        return "'" + name + "'";
    }
}
