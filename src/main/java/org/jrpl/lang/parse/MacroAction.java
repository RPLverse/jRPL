/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.lang.parse;

import org.jrpl.compiler.ir.Instruction;
import org.jrpl.compiler.parser.Parser;

import java.util.List;

/**
 * MacroAction implements a simple macro expansion strategy.
 *
 * <p>A macro is defined as a textual expansion that is lexed and parsed
 * as if it were part of the original program.
 */
public final class MacroAction implements ParseAction {

    // The macro expansion source text
    private final String expansion;

    /**
     * Creates a new macro action.
     *
     * @param expansion the source text to expand into the current parse stream
     */
    public MacroAction(String expansion) {
        this.expansion = expansion;
    }

    @Override
    public void parse(Parser parser, List<Instruction> out) {

        // Expand the macro by lexing and parsing its expansion text
        parser.parseInline(expansion, out);
    }

    @Override
    public String toString() {
        return "MacroAction(" + expansion + ")";
    }
}

