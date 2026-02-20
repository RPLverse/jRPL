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
 * ParseAction defines how a language instruction expands
 * into IR instructions.
 *
 * <p>This allows the parser to remain generic and driven
 * entirely by the registry.
 */
@FunctionalInterface
public interface ParseAction {

    /**
     * Parses the instruction and appends IR instructions.
     *
     * @param parser the active parser
     * @param out the IR output list
     */
    void parse(Parser parser, List<Instruction> out);
}

