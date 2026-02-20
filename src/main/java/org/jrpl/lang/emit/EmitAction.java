/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.lang.emit;

import org.jrpl.compiler.codegen.EmitContext;

/**
 * EmitAction defines how a registry instruction is lowered into JVM bytecode.
 *
 * <p>Emit actions are used by the backend when it encounters an
 * {@code Intrinsic} instruction in the IR.
 */
@FunctionalInterface
public interface EmitAction {

    /**
     * Emits JVM bytecode for an instruction.
     *
     * @param ctx emission context for the current method
     */
    void emit(EmitContext ctx);
}

