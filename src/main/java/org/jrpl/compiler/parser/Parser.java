/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler.parser;

import org.jrpl.compiler.ir.Instruction;
import org.jrpl.compiler.ir.PushConst;
import org.jrpl.compiler.lexer.Lexer;
import org.jrpl.compiler.lexer.Token;
import org.jrpl.compiler.lexer.TokenKind;
import org.jrpl.lang.InstructionRegistry;

import java.util.ArrayList;
import java.util.List;

/**
 * Registry-driven parser from tokens to IR.
 *
 * <p>The parser does not hardcode instruction names.
 * All words and symbols are resolved through the provided registry.
 *
 * <p>The registry must be created once by the compiler pipeline and
 * shared consistently with the backend.
 */
public final class Parser {

    // Input token stream and current index
    private final List<Token> tokens;
    private int i = 0;

    // Registry used to resolve instructions
    private final InstructionRegistry registry;

    /**
     * Creates a new parser over a token stream using a caller-provided registry.
     *
     * @param tokens token stream
     * @param registry instruction registry
     */
    public Parser(List<Token> tokens, InstructionRegistry registry) {

        // Store parser inputs
        this.tokens = tokens;
        this.registry = registry;
    }

    /**
     * Parses an entire program into IR.
     *
     * @return list of IR instructions
     */
    public List<Instruction> parseProgram() {

        // Parse until end of token list
        List<Instruction> out = new ArrayList<>();
        while (!isAtEnd()) {
            parseInstruction(out);
        }

        return out;
    }

    /**
     * Parses a macro expansion inline using the same registry.
     *
     * @param source macro expansion text
     * @param out IR output list
     */
    public void parseInline(String source, List<Instruction> out) {

        // Lex the expansion source
        List<Token> macroTokens = new Lexer(source).lex();

        // Parse expansion using the same registry
        Parser subParser = new Parser(macroTokens, registry);

        // Append IR result
        out.addAll(subParser.parseProgram());
    }

    // ============================================================
    // Control form helpers
    // ============================================================

    /**
     * Returns true if the next token is a WORD matching the given keyword.
     *
     * @param keyword the keyword text
     * @return true if matched
     */
    public boolean peekWord(String keyword) {

        // Stop if at EOF
        if (isAtEnd()) {
            return false;
        }

        Token t = tokens.get(i);

        return t.kind == TokenKind.WORD && t.lexeme.equals(keyword);
    }

    /**
     * Consumes the next token and verifies it is the given keyword.
     *
     * @param keyword expected keyword
     */
    public void expectWord(String keyword) {

        // Ensure next token matches
        if (!peekWord(keyword)) {
            throw new IllegalArgumentException("Expected keyword: " + keyword);
        }

        // Consume keyword
        advance();
    }

    /**
     * Parses instructions until one of the stop keywords is encountered.
     *
     * @param out branch output list
     * @param stopKeywords stopping keywords
     */
    public void parseUntilKeyword(List<Instruction> out, String... stopKeywords) {

        // Parse until stop token or EOF
        while (!isAtEnd()) {

            // Stop if we reached a stop keyword
            for (String kw : stopKeywords) {
                if (peekWord(kw)) {
                    return;
                }
            }

            // Otherwise parse next instruction
            parseInstruction(out);
        }

        throw new IllegalArgumentException("Unexpected EOF inside control form");
    }

    // ============================================================
    // Instruction parsing
    // ============================================================

    /** Parses a single instruction into IR. */
    private void parseInstruction(List<Instruction> out) {

        // Read next token
        Token token = advance();

        // Ignore optional program delimiters
        if (token.kind == TokenKind.PROGRAM_START) {
            return;
        }

        if (token.kind == TokenKind.PROGRAM_END) {
            return;
        }

        // Numeric literal pushes a constant
        if (token.kind == TokenKind.NUMBER) {

            // Parse numeric value
            double value = Double.parseDouble(token.lexeme);

            out.add(new PushConst(value));
            return;
        }

        // Word or symbol must be a registered instruction
        if (token.kind == TokenKind.WORD || token.kind == TokenKind.SYMBOL) {

            // Lookup instruction spec
            var spec = registry.lookup(token.lexeme);

            // Delegate parse behavior to spec
            spec.parseAction().parse(this, out);
            return;
        }

        throw new IllegalArgumentException("Unexpected token: " + token);
    }

    // ============================================================
    // Token helpers
    // ============================================================

    /** Returns true if we reached EOF. */
    private boolean isAtEnd() {
        return i >= tokens.size();
    }

    /** Advances and returns the next token. */
    private Token advance() {
        return tokens.get(i++);
    }
}

