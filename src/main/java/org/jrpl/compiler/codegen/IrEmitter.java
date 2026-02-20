/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler.codegen;

import org.jrpl.compiler.ir.IfElse;
import org.jrpl.compiler.ir.Instruction;
import org.jrpl.compiler.ir.Intrinsic;
import org.jrpl.compiler.ir.PushConst;
import org.jrpl.lang.InstructionRegistry;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import java.util.List;

import static org.objectweb.asm.Opcodes.*;

/**
 * Low-level backend that translates IR into JVM bytecode.
 *
 * <p>This emitter is registry-driven:
 * <ul>
 *   <li>{@link PushConst} and {@link IfElse} are emitted directly.</li>
 *   <li>{@link Intrinsic} nodes are emitted through the provided registry.</li>
 * </ul>
 */
final class IrEmitter {

    // Prevent instantiation
    private IrEmitter() {
    }

    /**
     * Emits a sequence of IR instructions as JVM bytecode.
     *
     * @param ir the IR instruction list
     * @param mv the ASM visitor
     * @param registry the shared instruction registry
     */
    static void emit(List<Instruction> ir,
                     MethodVisitor mv,
                     InstructionRegistry registry) {

        // Create stable emission context
        EmitContext ctx = new EmitContext(mv);

        // Emit each instruction
        for (Instruction i : ir) {
            if (i instanceof PushConst pc) emitPush(pc, mv);
            else if (i instanceof IfElse ie) emitIfElse(ie, mv, registry);
            else if (i instanceof Intrinsic in) emitIntrinsic(in, ctx, registry);
            else throw new IllegalArgumentException("Unknown IR: " + i.getClass());
        }
    }

    // ============================================================
    // Direct IR emission
    // ============================================================

    /** Pushes a constant double value onto the ExecStack. */
    private static void emitPush(PushConst pc, MethodVisitor mv) {

        // Load ExecStack
        mv.visitVarInsn(ALOAD, 0);

        // Push constant value
        mv.visitLdcInsn(pc.value);

        // Call ExecStack.push(double)
        mv.visitMethodInsn(INVOKEVIRTUAL, "org/jrpl/runtime/ExecStack", "push", "(D)V", false);
    }

    /** Emits an intrinsic instruction through the registry. */
    private static void emitIntrinsic(Intrinsic in,
                                     EmitContext ctx,
                                     InstructionRegistry registry) {

        // Lookup emit action and invoke it
        registry.requireEmitAction(in.name).emit(ctx);
    }

    /** Emits conditional control flow for an IfElse instruction. */
    private static void emitIfElse(IfElse ie,
                                  MethodVisitor mv,
                                  InstructionRegistry registry) {

        // Pop condition (double) and compare with 0.0
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKEVIRTUAL, "org/jrpl/runtime/ExecStack", "pop", "()D", false);
        mv.visitInsn(DCONST_0);
        mv.visitInsn(DCMPL);

        // Define branch labels
        Label elseL = new Label();
        Label endL = new Label();

        if (ie.elseBranch != null) {

            // Jump to else if false
            mv.visitJumpInsn(IFEQ, elseL);

            // Emit then branch
            emitBranch(ie.thenBranch, mv, registry);
            mv.visitJumpInsn(GOTO, endL);

            // Emit else branch
            mv.visitLabel(elseL);
            emitBranch(ie.elseBranch, mv, registry);
            mv.visitLabel(endL);

        } else {

            // Jump to end if false
            mv.visitJumpInsn(IFEQ, endL);

            // Emit then branch
            emitBranch(ie.thenBranch, mv, registry);
            mv.visitLabel(endL);
        }
    }

    // ============================================================
    // Branch helper
    // ============================================================

    /** Emits a nested branch using the same registry. */
    private static void emitBranch(List<Instruction> branch,
                                   MethodVisitor mv,
                                   InstructionRegistry registry) {

        // Create emission context
        EmitContext ctx = new EmitContext(mv);

        // Emit nested instructions
        for (Instruction i : branch) {
            if (i instanceof PushConst pc) emitPush(pc, mv);
            else if (i instanceof IfElse ie) emitIfElse(ie, mv, registry);
            else if (i instanceof Intrinsic in) emitIntrinsic(in, ctx, registry);
            else throw new IllegalArgumentException("Unknown IR: " + i.getClass());
        }
    }
}

