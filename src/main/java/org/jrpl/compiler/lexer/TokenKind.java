/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.compiler.lexer;

/**
 * Generic category of a token produced by the lexer.
 *
 * <p>This design keeps the lexer language-agnostic: it does not hardcode instruction names,
 * keywords, or operators. Resolution of words/symbols into actual language constructs is
 * performed by the parser through the {@code InstructionRegistry}.
 *
 * <p>Historically there was a {@code TokenType} enum that hardcoded language keywords; it has
 * been removed in favor of this more flexible model.
 */
public enum TokenKind {

    /**
     * Numeric literal, stored as raw lexeme and later parsed to double.
     */
    NUMBER,

    /**
     * An identifier-like token (e.g. "DUP", "IF", "THEN").
     */
    WORD,

    /**
     * A symbolic token (e.g. "+", "-", "*", "/", "^", "<=", "==").
     */
    SYMBOL,

    /**
     * Program start delimiter: {@code <<}
     */
    PROGRAM_START,

    /**
     * Program end delimiter: {@code >>}
     */
    PROGRAM_END
}
