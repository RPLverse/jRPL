/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.interpreter;

import org.jrpl.lang.InstructionRegistry;
import org.jrpl.runtime.ExecStack;
import org.jrpl.runtime.RplRuntime;
import org.jrpl.runtime.obj.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Registry for REPL-only commands (EVAL, STO, RCL, PURGE).
 *
 * These commands are not part of the compiled language
 * and therefore are not in InstructionRegistry.
 *
 * Dependencies (registry + interpreter) are injected explicitly.
 */
public final class ReplCommandRegistry {

    private final InstructionRegistry registry;
    private final Interpreter interpreter;

    private final Map<String, ReplCommand> commands = new HashMap<>();

    public ReplCommandRegistry(
            InstructionRegistry registry,
            Interpreter interpreter) {

        this.registry = registry;
        this.interpreter = interpreter;

        commands.put("EVAL", this::eval);
        commands.put("STO", this::sto);
        commands.put("RCL", this::rcl);
        commands.put("PURGE", this::purge);
    }

    public boolean executeIfPresent(String name, RplRuntime runtime) {

        ReplCommand cmd = commands.get(name.toUpperCase());

        if (cmd == null) return false;

        cmd.execute(runtime);
        return true;
    }

    // ============================================================
    // Commands
    // ============================================================

    private void eval(RplRuntime runtime) {

        ExecStack stack = runtime.stack();

        RplObject obj = stack.popObj();

        if (!(obj instanceof RplProgram prog)) {
            throw new IllegalStateException(
                    "EVAL expects a program object on the stack");
        }

        // Re-evaluate program body using injected dependencies
        Repl.evalItems(
                prog.items,
                registry,
                interpreter,
                this,
                runtime);
    }

    private void sto(RplRuntime runtime) {

        ExecStack stack = runtime.stack();

        RplObject nameObj = stack.popObj();
        RplObject value = stack.popObj();

        if (!(nameObj instanceof RplSymbol sym)) {
            throw new IllegalStateException(
                    "STO expects a quoted symbol");
        }

        runtime.directory().put(sym.name, value);
    }

    private void rcl(RplRuntime runtime) {

        ExecStack stack = runtime.stack();

        RplObject nameObj = stack.popObj();

        if (!(nameObj instanceof RplSymbol sym)) {
            throw new IllegalStateException(
                    "RCL expects a quoted symbol");
        }

        RplObject value = runtime.directory().get(sym.name);

        if (value == null) {
            throw new IllegalStateException(
                    "Undefined name: " + sym.name);
        }

        stack.pushObj(value);
    }

    private void purge(RplRuntime runtime) {

        ExecStack stack = runtime.stack();

        RplObject nameObj = stack.popObj();

        if (!(nameObj instanceof RplSymbol sym)) {
            throw new IllegalStateException(
                    "PURGE expects a quoted symbol");
        }

        runtime.directory().remove(sym.name);
    }

    @FunctionalInterface
    private interface ReplCommand {
        void execute(RplRuntime runtime);
    }
}
