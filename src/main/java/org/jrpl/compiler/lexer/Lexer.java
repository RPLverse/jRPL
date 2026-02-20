/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 */

package org.jrpl.compiler.lexer;

import org.jrpl.scan.Position;
import org.jrpl.scan.Source;
import org.jrpl.scan.Span;

import java.util.ArrayList;
import java.util.List;

/**
 * Lexer converts raw source text into a stream of tokens.
 *
 * Supports:
 *  - Signed numbers (+5, -5)
 *  - Decimal numbers
 *  - Scientific notation (1e-3, 1.2E+5)
 */
public final class Lexer {

    private final Source source;

    public Lexer(String input) {
        this.source = new Source(input);
    }

    public List<Token> lex() {

        List<Token> tokens = new ArrayList<>();

        while (!source.eof()) {

            if (Character.isWhitespace(source.cursor())) {
                source.next();
                continue;
            }

            if (source.cursor() == ';') {
                skipLineComment();
                continue;
            }

            if (source.cursor() == '<') {
                Position start = source.position();
                source.next();

                if (!source.eof() && source.cursor() == '<') {
                    source.next();
                    tokens.add(new Token(
                            TokenKind.PROGRAM_START,
                            source.slice(start),
                            new Span(start, source.position())));
                    continue;
                }

                tokens.add(new Token(
                        TokenKind.SYMBOL,
                        source.slice(start),
                        new Span(start, source.position())));
                continue;
            }

            if (source.cursor() == '>') {
                Position start = source.position();
                source.next();

                if (!source.eof() && source.cursor() == '>') {
                    source.next();
                    tokens.add(new Token(
                            TokenKind.PROGRAM_END,
                            source.slice(start),
                            new Span(start, source.position())));
                    continue;
                }

                tokens.add(new Token(
                        TokenKind.SYMBOL,
                        source.slice(start),
                        new Span(start, source.position())));
                continue;
            }

            // ========================================================
            // Signed number handling
            // ========================================================

            if (source.cursor() == '+' || source.cursor() == '-') {

                Position start = source.position();
                char sign = source.cursor();
                source.next();

                // If next is digit → it's a signed number
                if (!source.eof() && Character.isDigit(source.cursor())) {
                    tokens.add(readNumber(start));
                    continue;
                }

                // Otherwise it's just a symbol
                tokens.add(new Token(
                        TokenKind.SYMBOL,
                        source.slice(start),
                        new Span(start, source.position())));
                continue;
            }

            // Number starting with digit
            if (Character.isDigit(source.cursor())) {
                tokens.add(readNumber(source.position()));
                continue;
            }

            if (Character.isAlphabetic(source.cursor())) {
                tokens.add(readWord());
                continue;
            }

            tokens.add(readSymbol());
        }

        return tokens;
    }

    // ============================================================
    // Number reader
    // ============================================================

    private Token readNumber(Position start) {

        // Integer part
        while (!source.eof() && Character.isDigit(source.cursor())) {
            source.next();
        }

        // Fractional part
        if (!source.eof() && source.cursor() == '.') {
            source.next();

            while (!source.eof() && Character.isDigit(source.cursor())) {
                source.next();
            }
        }

        // Scientific notation
        if (!source.eof()
                && (source.cursor() == 'e' || source.cursor() == 'E')) {

            source.next();

            if (!source.eof()
                    && (source.cursor() == '+' || source.cursor() == '-')) {
                source.next();
            }

            while (!source.eof() && Character.isDigit(source.cursor())) {
                source.next();
            }
        }

        return new Token(
                TokenKind.NUMBER,
                source.slice(start),
                new Span(start, source.position()));
    }

    // ============================================================
    // Other token readers
    // ============================================================

    private Token readWord() {

        Position start = source.position();

        while (!source.eof() && Character.isAlphabetic(source.cursor())) {
            source.next();
        }

        return new Token(
                TokenKind.WORD,
                source.slice(start),
                new Span(start, source.position()));
    }

    private Token readSymbol() {

        Position start = source.position();
        source.next();

        if (!source.eof() && source.cursor() == '=') {
            source.next();
        }

        return new Token(
                TokenKind.SYMBOL,
                source.slice(start),
                new Span(start, source.position()));
    }

    private void skipLineComment() {
        while (!source.eof() && source.cursor() != '\n') {
            source.next();
        }
    }
}
