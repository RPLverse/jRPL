/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime.obj;

/**
 * Represents a real numeric value in RPL.
 *
 * Internally wraps a Java double.
 */
public final class RplReal implements RplObject {

    private final double value;

    /**
     * Constructs a real number.
     *
     * @param value numeric value
     */
    public RplReal(double value) {
        this.value = value;
    }

    /**
     * @return wrapped double value
     */
    public double value() {
        return value;
    }

    @Override
    public RplObject abs() {
        return new RplReal(Math.abs(value));
    }

    @Override
    public String toString() {
        return Double.toString(value);
    }
}
