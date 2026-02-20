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
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Code generation test for the jRPL compiler pipeline.
 *
 * <p>This test ensures that bytecode emission succeeds
 * with the registry-driven architecture.
 */
public final class CodegenTest {

    @Test
    public void testCodegenProducesClassFile() throws Exception {

        // Simple input program
        String program = "2 3 + DUP *";

        // Lex input
        var tokens = new Lexer(program).lex();

        // Create shared registry
        InstructionRegistry registry = InstructionRegistry.standard();

        // Parse program into IR
        Parser parser = new Parser(tokens, registry);
        List<Instruction> ir = parser.parseProgram();

        // Emit bytecode
        String internalName = "org/jrpl/gen/TestProgram";
        byte[] bytecode = ClassEmitter.emit(internalName, true, ir, registry);

        // Write class file to temp output
        Path outFile = Path.of("build/tmp/TestProgram.class");
        Files.createDirectories(outFile.getParent());
        Files.write(outFile, bytecode);

        // Verify file exists and is non-empty
        assertTrue(Files.exists(outFile));
        assertTrue(Files.size(outFile) > 0);
    }
}

