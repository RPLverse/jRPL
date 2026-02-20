/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.lang.parse;

import org.jrpl.compiler.ir.IfElse;
import org.jrpl.compiler.ir.Instruction;
import org.jrpl.compiler.parser.Parser;

import java.util.ArrayList;
import java.util.List;

/**
 * IfFormAction implements the IF THEN [ELSE] END control form.
 *
 * <p>Syntax:
 *
 * <pre>
 *   IF THEN
 *      ... then branch ...
 *   ELSE
 *      ... else branch ...
 *   END
 * </pre>
 *
 * <p>The condition value is expected to be on the stack.
 */
public final class IfFormAction implements ControlFormAction {

    @Override
    public void parse(Parser parser, List<Instruction> out) {

        // Expect mandatory THEN keyword
        parser.expectWord("THEN");

        // Parse then-branch instructions
        List<Instruction> thenBranch = new ArrayList<>();
        parser.parseUntilKeyword(thenBranch, "ELSE", "END");

        // Check whether we stopped at ELSE or END
        if (parser.peekWord("ELSE")) {

            // Consume ELSE
            parser.expectWord("ELSE");

            // Parse else-branch instructions
            List<Instruction> elseBranch = new ArrayList<>();
            parser.parseUntilKeyword(elseBranch, "END");

            // Consume END
            parser.expectWord("END");

            // Emit full IF/ELSE IR node
            out.add(new IfElse(thenBranch, elseBranch));
            return;
        }

        // Otherwise we must stop at END
        parser.expectWord("END");

        // Emit IF with no else branch
        out.add(new IfElse(thenBranch, null));
    }
}

