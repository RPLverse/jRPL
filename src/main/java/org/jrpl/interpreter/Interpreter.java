/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.interpreter;

import org.jrpl.compiler.ir.IfElse;
import org.jrpl.compiler.ir.Instruction;
import org.jrpl.compiler.ir.Intrinsic;
import org.jrpl.compiler.ir.PushConst;
import org.jrpl.lang.InstructionRegistry;
import org.jrpl.lang.exec.ExecAction;
import org.jrpl.runtime.ExecStack;

import java.util.List;

/**
 * Direct interpreter for jRPL IR.
 *
 * <p>This interpreter is fully registry-driven for {@link Intrinsic} nodes:
 * the intrinsic name is resolved through {@link InstructionRegistry} to obtain
 * an {@link ExecAction} which implements runtime semantics.</p>
 *
 * <p>This avoids hardcoding instruction semantics in a {@code switch} statement
 * and keeps the registry as the single source of truth for the language.</p>
 */
public final class Interpreter {

    private final InstructionRegistry registry;

    /**
     * Creates a new interpreter.
     *
     * @param registry instruction registry (single source of truth)
     */
    public Interpreter(InstructionRegistry registry) {
        this.registry = registry;
    }

    /**
     * Executes a program (a list of IR instructions) on the given execution stack.
     *
     * @param program IR program
     * @param stack execution stack
     */
    public void execute(List<Instruction> program, ExecStack stack) {
        for (Instruction insn : program) {
            executeOne(insn, stack);
        }
    }

    private void executeOne(Instruction insn, ExecStack stack) {

        // ------------------------------------------------------------
        // Constant push
        // ------------------------------------------------------------
        if (insn instanceof PushConst c) {
            stack.push(c.value);
            return;
        }

        // ------------------------------------------------------------
        // Registry-driven intrinsic execution
        // ------------------------------------------------------------
        if (insn instanceof Intrinsic i) {
            executeIntrinsic(i.name, stack);
            return;
        }

        // ------------------------------------------------------------
        // IF/ELSE control flow
        // ------------------------------------------------------------
        if (insn instanceof IfElse ife) {

            // In the compiler IR, the condition is numeric:
            // non-zero means "true", zero means "false".
            double cond = stack.pop();

            if (cond != 0.0) {
                execute(ife.thenBranch, stack);
            } else if (ife.elseBranch != null) {
                execute(ife.elseBranch, stack);
            }
            return;
        }

        throw new IllegalStateException("Unknown IR instruction: " + insn);
    }

    private void executeIntrinsic(String name, ExecStack stack) {

        // Resolve semantics through the registry (case-insensitive).
        ExecAction action = registry.requireExecAction(name);

        // Execute against runtime stack.
        action.execute(stack);
    }
}
