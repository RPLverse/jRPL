/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler.codegen;

import org.jrpl.compiler.ir.*;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import java.util.List;

import static org.objectweb.asm.Opcodes.*;

/**
 * Low-level backend that translates the compiler IR into JVM bytecode.
 *
 * {@code IrEmitter} is the bridge between the abstract, stack-based
 * {@link org.jrpl.compiler.ir.Instruction IR} and the concrete instruction
 * set of the JVM, accessed through the ASM {@link MethodVisitor} API.
 * Each IR node is "lowered" into one or more JVM instructions that operate
 * on the {@link org.jrpl.runtime.ExecStack} runtime.
 *
 * <p>Conceptually, the pipeline is:
 *
 * <pre>
 *   RPL text
 *       ↓
 *     Tokens
 *       ↓
 *       IR (Instruction)
 *       ↓
 *   IrEmitter
 *       ↓
 *   JVM bytecode (ASM)
 * </pre>
 *
 * <h2>Example</h2>
 *
 * Given the following IR:
 *
 * <pre>
 *   [
 *     PushConst(2.0),
 *     PushConst(3.0),
 *     BinOp(ADD)
 *   ]
 * </pre>
 *
 * {@code IrEmitter} will generate bytecode equivalent to:
 *
 * <pre>
 *   s.push(2.0);
 *   s.push(3.0);
 *   s.add();
 * </pre>
 *
 * At the ASM level, this becomes a sequence of {@code visitLdcInsn} and
 * {@code visitMethodInsn} calls on the {@link MethodVisitor}.
 *
 * <p>This class is intentionally package-private and stateless: it is a pure
 * code generator used internally by {@link ClassEmitter}.
 */
final class IrEmitter {

    // Prevent instantiation
    private IrEmitter() {
    }

    /**
     * Emits a sequence of IR instructions as JVM bytecode.
     *
     * <p>Each {@link Instruction} in the list is dispatched to the corresponding
     * emitter logic, which appends the appropriate ASM instructions to the
     * provided {@link MethodVisitor}. Control-flow nodes such as
     * {@link org.jrpl.compiler.ir.IfElse} are translated into labels and
     * conditional jumps.
     *
     * @param ir the linear list of IR instructions to emit
     * @param mv the ASM {@link MethodVisitor} that receives the generated
     *           bytecode for the {@code run(ExecStack)} method
     */
    static void emit(List<Instruction> ir, MethodVisitor mv) {

        // Dispatch each IR instruction to the corresponding emit method
        for (Instruction i : ir) {
            if (i instanceof PushConst pc) emitPush(pc, mv);
            else if (i instanceof Drop) emitCall(mv, "drop", "()V");
            else if (i instanceof Dup) emitCall(mv, "dup", "()V");
            else if (i instanceof Swap) emitCall(mv, "swap", "()V");
            else if (i instanceof BinOp b) emitBin(b, mv);
            else if (i instanceof CmpOp c) emitCmp(c, mv);
            else if (i instanceof IfElse ie) emitIfElse(ie, mv);
            else throw new IllegalArgumentException("Unknown IR: " + i.getClass());
        }
    }

    // Push a constant double value onto the ExecStack
    private static void emitPush(PushConst pc, MethodVisitor mv) {
        mv.visitVarInsn(ALOAD, 0);
        mv.visitLdcInsn(pc.value);
        mv.visitMethodInsn(INVOKEVIRTUAL, "org/jrpl/runtime/ExecStack", "push", "(D)V", false);
    }

    // Call void method on ExecStack (e.g., dup, drop, swap)
    private static void emitCall(MethodVisitor mv, String name, String desc) {
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKEVIRTUAL, "org/jrpl/runtime/ExecStack", name, desc, false);
    }

    // Emit arithmetic operation (e.g., add, sub, mul, div, pow)
    private static void emitBin(BinOp b, MethodVisitor mv) {
        switch (b.kind) {
            case ADD -> emitCall(mv, "add", "()V");
            case SUB -> emitCall(mv, "sub", "()V");
            case MUL -> emitCall(mv, "mul", "()V");
            case DIV -> emitCall(mv, "div", "()V");
            case POW -> emitCall(mv, "pow", "()V");
        }
    }

    // Emit comparison operation (pushes 1.0 for true, 0.0 for false)
    private static void emitCmp(CmpOp c, MethodVisitor mv) {
        switch (c.kind) {
            case GT -> emitCall(mv, "cmpGT", "()V");
            case LT -> emitCall(mv, "cmpLT", "()V");
            case GE -> emitCall(mv, "cmpGE", "()V");
            case LE -> emitCall(mv, "cmpLE", "()V");
            case EQ -> emitCall(mv, "cmpEQ", "()V");
            case NE -> emitCall(mv, "cmpNE", "()V");
        }
    }

    // Emit conditional control flow for an IfElse instruction
    // Expects a boolean on top of the stack (1.0 = true, 0.0 = false),
    // which is popped and used as the branch condition
    private static void emitIfElse(IfElse ie, MethodVisitor mv) {

        // Pop condition (double), compare with 0.0 and push int (0 if false, 1 if true)
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKEVIRTUAL, "org/jrpl/runtime/ExecStack", "pop", "()D", false);
        mv.visitInsn(DCONST_0);
        mv.visitInsn(DCMPL);

        // Define branch labels
        Label elseL = new Label();
        Label endL  = new Label();

        // If/else branch emission
        if (ie.elseBranch != null) {

            // If zero (false) jump to elseL
            mv.visitJumpInsn(IFEQ, elseL);

            // Then branch
            emit(ie.thenBranch, mv);
            mv.visitJumpInsn(GOTO, endL);

            // Else branch
            mv.visitLabel(elseL);
            emit(ie.elseBranch, mv);
            mv.visitLabel(endL);

        // If-only branch
        } else {

            // If zero (false) jump to endL
            mv.visitJumpInsn(IFEQ, endL);
            emit(ie.thenBranch, mv);
            mv.visitLabel(endL);
        }
    }
}
