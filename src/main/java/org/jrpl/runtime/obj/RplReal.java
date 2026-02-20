/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime.obj;

/**
 * RPL real number object.
 *
 * <p>HP48 has multiple numeric types; we start with Real (double-based) and
 * will extend later if needed (integers, complex, ...).</p>
 */
public final class RplReal implements RplObject {

    /** Numeric value. */
    public final double value;

    /**
     * Creates a new real value.
     *
     * @param value numeric value
     */
    public RplReal(double value) {
        this.value = value;
    }

    /**
     * Absolute value for reals.
     *
     * @return a new {@link RplReal} with {@code |value|}
     */
    @Override
    public RplObject abs() {
        return new RplReal(Math.abs(value));
    }

    @Override
    public String toString() {
        // Keep it simple for now; display formatting belongs to the REPL display mode.
        return Double.toString(value);
    }
}
