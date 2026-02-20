/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler.ir;

/**
 * Intrinsic represents an instruction that is resolved and emitted through
 * the central language registry.
 *
 * <p>This IR node is intentionally generic: it carries only the instruction
 * name (word or symbol). The parser produces {@code Intrinsic} nodes for all
 * registry-defined simple operations, and the backend asks the registry how
 * to emit them as bytecode.
 */
public final class Intrinsic implements Instruction {

    /** The instruction name as written in source (e.g. DUP, +, OVER). */
    public final String name;

    /**
     * Creates a new intrinsic instruction.
     *
     * @param name instruction name
     */
    public Intrinsic(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Intrinsic(" + name + ")";
    }
}

