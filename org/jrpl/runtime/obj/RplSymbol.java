/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime.obj;

/**
 * Represents a quoted symbol (e.g. 'X').
 *
 * Symbols are not executed.
 * They are typically used for STO/RCL/PURGE.
 */
public final class RplSymbol implements RplObject {

    private final String name;

    /**
     * Constructs a quoted symbol.
     *
     * @param name symbol name (without quotes)
     */
    public RplSymbol(String name) {
        this.name = name;
    }

    /**
     * @return symbol name
     */
    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "'" + name + "'";
    }
}
