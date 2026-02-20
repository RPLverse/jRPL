/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime.obj;

/**
 * Base interface for all first-class RPL runtime objects.
 *
 * <p>jRPL follows an HP48-style model where many commands are dynamically
 * dispatched based on the runtime type of the object on the stack.
 * This interface defines those polymorphic operations as default methods.</p>
 *
 * <p>Concrete object types override the operations they support.
 * Unsupported operations should throw {@link UnsupportedOperationException}.</p>
 */
public interface RplObject {

    /**
     * Absolute value.
     *
     * <p>HP48 semantics depend on the object type:
     * reals/complex -> magnitude, symbolic objects -> symbolic wrapping, etc.</p>
     *
     * @return the absolute value of this object
     */
    default RplObject abs() {
        throw new UnsupportedOperationException(
                "ABS not supported for type: " + getClass().getSimpleName());
    }
}
