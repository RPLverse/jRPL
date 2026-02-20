/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

/**
 * Lexical analysis for jRPL.
 *
 * <p>This package converts source characters into {@link org.jrpl.compiler.lexer.Token}s
 * categorized by {@link org.jrpl.compiler.lexer.TokenKind}, with optional source-location
 * metadata (when available).
 *
 * <p>The lexer is intentionally language-agnostic: it does not hardcode keywords or
 * built-in instruction names. Keyword/builtin resolution is performed later by the parser
 * using the {@code InstructionRegistry}.
 *
 * @see org.jrpl.compiler.lexer.Lexer
 * @see org.jrpl.compiler.lexer.Token
 * @see org.jrpl.compiler.lexer.TokenKind
 */
package org.jrpl.compiler.lexer;
