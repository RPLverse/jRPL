/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.lang.exec;

import org.jrpl.runtime.ExecStack;

/**
 * Runtime execution action for an instruction.
 *
 * <p>This is used by the direct interpreter to execute intrinsic IR nodes
 * by delegating semantics to the {@code InstructionRegistry} instead of using
 * hardcoded {@code switch} statements.</p>
 *
 * <p>The {@link org.jrpl.lang.InstructionRegistry} is therefore the single
 * source of truth for parsing, bytecode emission, and interpreter execution.</p>
 */
@FunctionalInterface
public interface ExecAction {

    /**
     * Executes the instruction against the provided execution stack.
     *
     * @param stack execution stack (HP48-style)
     */
    void execute(ExecStack stack);
}
