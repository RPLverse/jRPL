/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.interpreter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.jrpl.compiler.lexer.Lexer;
import org.jrpl.compiler.lexer.Token;
import org.jrpl.compiler.lexer.TokenKind;
import org.jrpl.compiler.parser.Parser;
import org.jrpl.compiler.ir.Instruction;
import org.jrpl.lang.InstructionRegistry;
import org.jrpl.runtime.ExecStack;
import org.jrpl.runtime.RplRuntime;
import org.jrpl.runtime.obj.RplList;
import org.jrpl.runtime.obj.RplName;
import org.jrpl.runtime.obj.RplObject;
import org.jrpl.runtime.obj.RplProgram;
import org.jrpl.runtime.obj.RplReal;
import org.jrpl.runtime.obj.RplSymbol;

/**
 * HP48-style REPL environment.
 *
 * <p>The REPL uses HP-pure semantics even if they diverge
 * from the compiler IR semantics.</p>
 *
 * <p>All runtime state is encapsulated in {@link RplRuntime}.</p>
 */
public final class Repl {

    public static void main(String[] args) throws Exception {

        InstructionRegistry registry = InstructionRegistry.standard();
        Interpreter interpreter = new Interpreter(registry);
        RplRuntime runtime = new RplRuntime();

        // Inject dependencies directly (no InstructionBridge)
        ReplCommandRegistry replRegistry =
                new ReplCommandRegistry(registry, interpreter);

        BufferedReader reader =
                new BufferedReader(new InputStreamReader(System.in));

        System.out.println("jRPL REPL - type QUIT to exit\n");

        while (true) {

            printStack(runtime.stack());
            System.out.print("jRPL> ");

            String line = reader.readLine();

            if (line == null || line.equalsIgnoreCase("QUIT")) {
                break;
            }

            try {
                evalLine(line, registry, interpreter, replRegistry, runtime);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void evalLine(
            String line,
            InstructionRegistry registry,
            Interpreter interpreter,
            ReplCommandRegistry replRegistry,
            RplRuntime runtime) {

        List<Token> tokens = new Lexer(line).lex();
        List<RplObject> items = parseItems(tokens);
        evalItems(items, registry, interpreter, replRegistry, runtime);
    }

    // ============================================================
    // Parsing
    // ============================================================

    private static List<RplObject> parseItems(List<Token> tokens) {

        List<RplObject> out = new ArrayList<>();
        int i = 0;

        while (i < tokens.size()) {

            Token t = tokens.get(i);

            if (t.kind == TokenKind.PROGRAM_START) {
                ParseProgramResult pr = parseProgram(tokens, i);
                out.add(pr.program);
                i = pr.nextIndex;
                continue;
            }

            if (t.kind == TokenKind.SYMBOL && t.lexeme.equals("{")) {
                ParseListResult lr = parseList(tokens, i);
                out.add(lr.list);
                i = lr.nextIndex;
                continue;
            }

            if (t.kind == TokenKind.SYMBOL
                    && t.lexeme.equals("'")
                    && i + 2 < tokens.size()
                    && tokens.get(i + 1).kind == TokenKind.WORD
                    && tokens.get(i + 2).kind == TokenKind.SYMBOL
                    && tokens.get(i + 2).lexeme.equals("'")) {

                out.add(new RplSymbol(tokens.get(i + 1).lexeme));
                i += 3;
                continue;
            }

            if (t.kind == TokenKind.NUMBER) {
                out.add(new RplReal(Double.parseDouble(t.lexeme)));
                i++;
                continue;
            }

            out.add(new RplName(t.lexeme));
            i++;
        }

        return out;
    }

    private static ParseProgramResult parseProgram(List<Token> tokens, int startIndex) {

        int i = startIndex;
        StringBuilder source = new StringBuilder();
        source.append(tokens.get(i).lexeme);
        i++;

        List<RplObject> body = new ArrayList<>();

        while (i < tokens.size()) {

            Token t = tokens.get(i);

            if (t.kind == TokenKind.PROGRAM_END) {
                source.append(" ").append(t.lexeme);
                i++;
                break;
            }

            if (t.kind == TokenKind.PROGRAM_START) {
                ParseProgramResult nested = parseProgram(tokens, i);
                body.add(nested.program);
                source.append(" ").append(nested.program.source());
                i = nested.nextIndex;
                continue;
            }

            if (t.kind == TokenKind.SYMBOL && t.lexeme.equals("{")) {
                ParseListResult nested = parseList(tokens, i);
                body.add(nested.list);
                source.append(" ").append(nested.list.source());
                i = nested.nextIndex;
                continue;
            }

            if (t.kind == TokenKind.NUMBER) {
                body.add(new RplReal(Double.parseDouble(t.lexeme)));
                source.append(" ").append(t.lexeme);
                i++;
                continue;
            }

            body.add(new RplName(t.lexeme));
            source.append(" ").append(t.lexeme);
            i++;
        }

        return new ParseProgramResult(
                new RplProgram(body, source.toString()),
                i
        );
    }

    private static ParseListResult parseList(List<Token> tokens, int startIndex) {

        int i = startIndex;
        StringBuilder source = new StringBuilder();
        source.append("{");
        i++;

        List<RplObject> elements = new ArrayList<>();

        while (i < tokens.size()) {

            Token t = tokens.get(i);

            if (t.kind == TokenKind.SYMBOL && t.lexeme.equals("}")) {
                source.append(" }");
                i++;
                break;
            }

            if (t.kind == TokenKind.PROGRAM_START) {
                ParseProgramResult nested = parseProgram(tokens, i);
                elements.add(nested.program);
                source.append(" ").append(nested.program.source());
                i = nested.nextIndex;
                continue;
            }

            if (t.kind == TokenKind.SYMBOL && t.lexeme.equals("{")) {
                ParseListResult nested = parseList(tokens, i);
                elements.add(nested.list);
                source.append(" ").append(nested.list.source());
                i = nested.nextIndex;
                continue;
            }

            if (t.kind == TokenKind.NUMBER) {
                elements.add(new RplReal(Double.parseDouble(t.lexeme)));
                source.append(" ").append(t.lexeme);
                i++;
                continue;
            }

            elements.add(new RplName(t.lexeme));
            source.append(" ").append(t.lexeme);
            i++;
        }

        return new ParseListResult(
                new RplList(elements, source.toString()),
                i
        );
    }

    private record ParseProgramResult(RplProgram program, int nextIndex) {}
    private record ParseListResult(RplList list, int nextIndex) {}

    // ============================================================
    // Evaluation
    // ============================================================

    static void evalItems(
            List<RplObject> items,
            InstructionRegistry registry,
            Interpreter interpreter,
            ReplCommandRegistry replRegistry,
            RplRuntime runtime) {

        StringBuilder buffer = new StringBuilder();
        ExecStack stack = runtime.stack();

        for (RplObject obj : items) {

            if (obj instanceof RplReal
                    || obj instanceof RplSymbol
                    || obj instanceof RplProgram
                    || obj instanceof RplList) {

                flush(buffer, registry, interpreter, stack);
                stack.pushObj(obj);
                continue;
            }

            if (obj instanceof RplName nameObj) {

                String name = nameObj.name;

                if (replRegistry.executeIfPresent(name, runtime)) {
                    flush(buffer, registry, interpreter, stack);
                    continue;
                }

                if (runtime.directory().containsKey(name)) {
                    flush(buffer, registry, interpreter, stack);
                    stack.pushObj(runtime.directory().get(name));
                    continue;
                }

                if (buffer.length() > 0) buffer.append(" ");
                buffer.append(name);
            }
        }

        flush(buffer, registry, interpreter, stack);
    }

    private static void flush(
            StringBuilder buffer,
            InstructionRegistry registry,
            Interpreter interpreter,
            ExecStack stack) {

        if (buffer.length() == 0) return;

        List<Instruction> program =
                new Parser(new Lexer(buffer.toString()).lex(), registry)
                        .parseProgram();

        interpreter.execute(program, stack);
        buffer.setLength(0);
    }

    // ============================================================
    // Display
    // ============================================================

    private static void printStack(ExecStack stack) {

        List<RplObject> snapshot = stack.snapshotObjects();

        for (int level = 4; level >= 1; level--) {

            int index = snapshot.size() - level;

            if (index >= 0 && index < snapshot.size()) {
                System.out.println(level + ": " + formatObject(snapshot.get(index)));
            } else {
                System.out.println(level + ":");
            }
        }
    }

    private static String formatObject(RplObject obj) {

        if (obj instanceof RplReal r) {
            return formatNumber(r.value);
        }

        if (obj instanceof RplSymbol s) {
            return "'" + s.name + "'";
        }

        if (obj instanceof RplProgram p) {
            return p.source();
        }

        if (obj instanceof RplList l) {
            return l.source();
        }

        return obj.toString();
    }

    private static String formatNumber(double value) {

        if (value == (long) value) {
            return Long.toString((long) value);
        }

        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toString();
    }
}
