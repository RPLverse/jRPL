/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

/**
 * Intermediate Representation (IR) for jRPL.
 *
 * <p>The IR is intentionally minimal and stack-oriented.
 *
 * <p>Current instruction types:
 * <ul>
 *   <li>{@link org.jrpl.compiler.ir.PushConst} - pushes a numeric constant</li>
 *   <li>{@link org.jrpl.compiler.ir.Intrinsic} - a built-in operation identified by name</li>
 *   <li>{@link org.jrpl.compiler.ir.IfElse} - structured conditional branching</li>
 * </ul>
 *
 * <p>Most language operations (arithmetic, comparisons, stack ops, etc.) are represented as
 * {@code Intrinsic} nodes and resolved via {@code InstructionRegistry} during emission.
 */
package org.jrpl.compiler.ir;
