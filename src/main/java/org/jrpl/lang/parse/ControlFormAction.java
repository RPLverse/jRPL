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
 * ControlFormAction represents a structured instruction
 * that consumes additional tokens from the parser.
 *
 * <p>Examples are IF/THEN/ELSE/END blocks.
 *
 * <p>Unlike simple instructions, control forms manage their
 * own internal parsing logic.
 */
public interface ControlFormAction extends ParseAction {

    /**
     * Parses a structured control form and emits IR.
     *
     * @param parser the active parser
     * @param out the IR output list
     */
    @Override
    void parse(Parser parser, List<Instruction> out);
}

