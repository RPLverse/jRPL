/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler;

import org.jrpl.compiler.codegen.ClassEmitter;
import org.jrpl.compiler.ir.Instruction;
import org.jrpl.compiler.lexer.Lexer;
import org.jrpl.compiler.parser.Parser;
import org.jrpl.lang.InstructionRegistry;

import java.util.List;

/**
 * Compiler entry point for the jRPL pipeline.
 *
 * <p>The compiler creates a single instruction registry and shares it
 * consistently across parsing and code generation.
 */
public final class Compiler {

    /**
     * Compiles a source program into JVM bytecode.
     *
     * @param source raw program text
     * @param internalClassName JVM internal class name
     * @param withMain whether to generate a main method
     * @return compiled class bytecode
     */
    public static byte[] compile(String source,
                                 String internalClassName,
                                 boolean withMain) {

        // Create the shared language registry
        InstructionRegistry registry = InstructionRegistry.standard();

        // Lex the source program
        var tokens = new Lexer(source).lex();

        // Parse using the shared registry
        Parser parser = new Parser(tokens, registry);
        List<Instruction> ir = parser.parseProgram();

        // Emit class bytecode using the same registry
        return ClassEmitter.emit(internalClassName, withMain, ir, registry);
    }
}

