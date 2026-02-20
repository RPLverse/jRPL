/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

/**
 * Intermediate Representation (IR) for jRPL.
 *
 * The IR is intentionally minimal and stack-oriented.
 *
 * Instruction types:
 *
 *  - PushConst  : pushes a numeric constant
 *  - Intrinsic  : represents built-in operations
 *  - IfElse     : structured conditional branch
 *
 * All arithmetic and builtins are resolved via InstructionRegistry.
 */
package org.jrpl.compiler.ir;
