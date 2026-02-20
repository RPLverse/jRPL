/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime.obj;

/**
 * Base interface for all RPL runtime objects.
 *
 * This models the HP-style object system where every value
 * on the stack is a first-class object.
 *
 * Operations such as ABS can be dispatched polymorphically.
 */
public interface RplObject {

    /**
     * Absolute value operation.
     *
     * Default implementation throws because not all objects
     * support ABS (e.g. programs, lists, symbols).
     *
     * @return a new RplObject representing the absolute value
     */
    default RplObject abs() {
        throw new UnsupportedOperationException(
                "ABS not supported for type: " + getClass().getSimpleName()
        );
    }

    /**
     * Returns a human-readable representation.
     * Used by REPL stack display.
     */
    @Override
    String toString();
}
