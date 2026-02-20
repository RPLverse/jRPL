/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.interpreter;

import org.jrpl.lang.InstructionRegistry;

/**
 * Temporary bridge between REPL runtime world and compiler world.
 *
 * <p>This avoids polluting {@link ReplCommandRegistry} with direct references
 * to parser/interpreter wiring logic. Long-term, this can be replaced by a
 * proper dependency injection mechanism.</p>
 */
final class InstructionBridge {

    private static InstructionRegistry registry;
    private static Interpreter interpreter;

    private InstructionBridge() {
        // Utility holder
    }

    static void init(InstructionRegistry r, Interpreter i) {
        registry = r;
        interpreter = i;
    }

    static InstructionRegistry registry() {
        return registry;
    }

    static Interpreter interpreter() {
        return interpreter;
    }
}
