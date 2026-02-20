/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.lang;

import org.jrpl.lang.emit.EmitAction;
import org.jrpl.lang.exec.ExecAction;
import org.jrpl.lang.parse.ParseAction;

/**
 * InstructionSpec describes a single instruction supported by the language.
 *
 * <p>The registry is the single source of truth for:
 * <ul>
 *   <li>Name</li>
 *   <li>Syntax / parsing behavior</li>
 *   <li>Semantics / bytecode emission behavior</li>
 *   <li>Semantics / interpreter execution behavior</li>
 * </ul>
 *
 * <p>Most built-in instructions are "intrinsics": the parser lowers them to
 * {@code Intrinsic} IR nodes, while both bytecode backend and interpreter
 * look up semantics in the registry.</p>
 */
public record InstructionSpec(

        /** The instruction name (e.g. DUP, +, IF). */
        String name,

        /** The parse action associated with this instruction. */
        ParseAction parseAction,

        /** The emission action associated with this instruction (nullable). */
        EmitAction emitAction,

        /** The interpreter execution action associated with this instruction (nullable). */
        ExecAction execAction
) {}
