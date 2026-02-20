/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.lang;

import org.jrpl.lang.emit.EmitAction;
import org.jrpl.lang.exec.ExecAction;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * InstructionRegistry is the single source of truth for language instructions.
 *
 * <p>The parser consults this registry to resolve words into parse actions,
 * the backend consults it to resolve intrinsic IR nodes into emit actions,
 * and the direct interpreter consults it to resolve intrinsic IR nodes into
 * execution actions.</p>
 *
 * <p>Instruction names are treated as case-insensitive (HP48-style),
 * therefore all names are normalized to upper-case internally.</p>
 */
public final class InstructionRegistry {

    /** Mapping from normalized instruction name to specification. */
    private final Map<String, InstructionSpec> specs;

    /** Creates an empty registry. */
    public InstructionRegistry() {
        this.specs = new HashMap<>();
    }

    /**
     * Registers a new instruction.
     *
     * <p>The instruction name is normalized to upper-case to enforce
     * case-insensitive lookup.</p>
     *
     * @param spec instruction specification
     */
    public void register(InstructionSpec spec) {

        // Normalize name to upper-case (HP48-style case-insensitive)
        String normalized = normalize(spec.name());

        specs.put(normalized, spec);
    }

    /**
     * Looks up an instruction by name.
     *
     * <p>Lookup is case-insensitive.</p>
     *
     * @param name raw word text
     * @return instruction specification
     */
    public InstructionSpec lookup(String name) {

        String normalized = normalize(name);

        InstructionSpec spec = specs.get(normalized);

        if (spec == null) {
            throw new IllegalStateException("Unknown instruction: " + name);
        }

        return spec;
    }

    /**
     * Looks up the emit action for an instruction name.
     *
     * @param name instruction name
     * @return emit action
     */
    public EmitAction requireEmitAction(String name) {

        InstructionSpec spec = lookup(name);

        if (spec.emitAction() == null) {
            throw new IllegalStateException("Instruction has no emit action: " + name);
        }

        return spec.emitAction();
    }

    /**
     * Looks up the interpreter execution action for an instruction name.
     *
     * @param name instruction name
     * @return interpreter execution action
     */
    public ExecAction requireExecAction(String name) {

        InstructionSpec spec = lookup(name);

        if (spec.execAction() == null) {
            throw new IllegalStateException("Instruction has no exec action: " + name);
        }

        return spec.execAction();
    }

    /**
     * Builds the standard registry with all built-in instructions.
     *
     * @return standard registry
     */
    public static InstructionRegistry standard() {

        InstructionRegistry registry = new InstructionRegistry();

        Builtins.registerAll(registry);

        return registry;
    }

    /**
     * Normalizes instruction names for internal storage and lookup.
     *
     * <p>Uses ROOT locale to avoid locale-dependent issues.</p>
     */
    private static String normalize(String name) {
        return name.toUpperCase(Locale.ROOT);
    }
}
