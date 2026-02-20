/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler.lexer;

import org.jrpl.scan.Span;

/**
 * Token represents a single lexical unit produced by the lexer.
 *
 * Tokens are now generic: the lexer does not know which
 * words are instructions.
 */
public final class Token {

    /** The token category. */
    public final TokenKind kind;

    /** The raw lexeme text. */
    public final String lexeme;

    /** The source span of the token. */
    public final Span span;

    /**
     * Creates a new token.
     *
     * @param kind the token kind
     * @param lexeme the raw token text
     * @param span the source span
     */
    public Token(TokenKind kind, String lexeme, Span span) {
        this.kind = kind;
        this.lexeme = lexeme;
        this.span = span;
    }

    @Override
    public String toString() {
        return kind + "(" + lexeme + ")";
    }
}

