/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.lang;

import org.jrpl.compiler.ir.Intrinsic;
import org.jrpl.lang.emit.EmitAction;
import org.jrpl.lang.exec.ExecAction;
import org.jrpl.lang.parse.IfFormAction;
import org.jrpl.lang.parse.MacroAction;
import org.jrpl.lang.parse.ParseAction;
import org.jrpl.runtime.ExecStack;

/**
 * Builtins registers the default instruction set.
 *
 * <p>This file is intended to be the single place where new language features
 * are added (keywords, operators, macros, control forms).</p>
 */
public final class Builtins {

    private Builtins() {
        // Utility class
    }

    /** Registers all built-in instructions into the registry. */
    public static void registerAll(InstructionRegistry registry) {

        // ------------------------------------------------------------------
        // Stack operations (runtime calls)
        // ------------------------------------------------------------------
        registerRuntimeCall(registry, "DUP", ExecStack::dup, "dup");
        registerRuntimeCall(registry, "DROP", ExecStack::drop, "drop");
        registerRuntimeCall(registry, "SWAP", ExecStack::swap, "swap");

        // ------------------------------------------------------------------
        // Arithmetic operators (runtime calls)
        // ------------------------------------------------------------------
        registerRuntimeCall(registry, "+", ExecStack::add, "add");
        registerRuntimeCall(registry, "-", ExecStack::sub, "sub");
        registerRuntimeCall(registry, "*", ExecStack::mul, "mul");
        registerRuntimeCall(registry, "/", ExecStack::div, "div");
        registerRuntimeCall(registry, "^", ExecStack::pow, "pow");
        registerRuntimeCall(registry, "ABS", ExecStack::abs, "abs");

        // ------------------------------------------------------------------
        // Comparisons (runtime calls)
        // ------------------------------------------------------------------
        registerRuntimeCall(registry, ">", ExecStack::cmpGT, "cmpGT");
        registerRuntimeCall(registry, "<", ExecStack::cmpLT, "cmpLT");
        registerRuntimeCall(registry, ">=", ExecStack::cmpGE, "cmpGE");
        registerRuntimeCall(registry, "<=", ExecStack::cmpLE, "cmpLE");
        registerRuntimeCall(registry, "==", ExecStack::cmpEQ, "cmpEQ");
        registerRuntimeCall(registry, "!=", ExecStack::cmpNE, "cmpNE");

        // ------------------------------------------------------------------
        // Macro instructions
        // ------------------------------------------------------------------
        registry.register(new InstructionSpec(
                "OVER",
                new MacroAction("SWAP DUP SWAP"),
                null,
                null
        ));

        // ------------------------------------------------------------------
        // Control forms
        // ------------------------------------------------------------------
        registry.register(new InstructionSpec(
                "IF",
                new IfFormAction(),
                null,
                null
        ));

        // Note: THEN / ELSE / END are handled by IfFormAction and are not standalone instructions
    }

    // ============================================================
    // Helpers
    // ============================================================

    /**
     * Registers an instruction that lowers to a void method call on {@link ExecStack}.
     *
     * <p>This is the common case for "intrinsics":</p>
     * <ul>
     *   <li>Parser: emits {@link Intrinsic} IR with the instruction name.</li>
     *   <li>Bytecode backend: emits a call to {@code ExecStack.<runtimeMethod>()}.</li>
     *   <li>Interpreter: directly calls the corresponding stack operation.</li>
     * </ul>
     *
     * @param registry       target registry
     * @param name           instruction name as written in source
     * @param execAction     interpreter semantics (direct execution)
     * @param runtimeMethod  name of the {@link ExecStack} method for bytecode emission
     */
    private static void registerRuntimeCall(
            InstructionRegistry registry,
            String name,
            ExecAction execAction,
            String runtimeMethod) {

        // ------------------------------------------------------------------
        // Parse action: lower to a generic intrinsic IR node.
        // ------------------------------------------------------------------
        ParseAction parse = (parser, out) -> {

            // Append intrinsic instruction (semantics are resolved later via registry)
            out.add(new Intrinsic(name));
        };

        // ------------------------------------------------------------------
        // Emit action: call the runtime method through the stable context API.
        // ------------------------------------------------------------------
        EmitAction emit = (ctx) -> {

            // Invoke runtime method on ExecStack
            ctx.callStackVoid(runtimeMethod);
        };

        // ------------------------------------------------------------------
        // Register spec (single source of truth).
        // ------------------------------------------------------------------
        registry.register(new InstructionSpec(name, parse, emit, execAction));
    }
}
