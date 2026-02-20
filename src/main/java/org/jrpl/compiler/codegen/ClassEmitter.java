/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler.codegen;

import org.jrpl.compiler.ir.Instruction;
import org.jrpl.lang.InstructionRegistry;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;

import java.util.List;

import static org.objectweb.asm.Opcodes.*;

/**
 * ClassEmitter generates a JVM class file for a compiled RPL program.
 *
 * <p>The generated class provides:
 *
 * <ul>
 *   <li>{@code public static void run(ExecStack)}</li>
 *   <li>{@code public static void main(String[])} (optional)</li>
 * </ul>
 *
 * <p>This version is fully registry-driven: the same instruction registry
 * is shared between parsing and code generation.
 */
public final class ClassEmitter {

    /**
     * Emits a JVM class for the given IR program.
     *
     * @param internalName JVM internal class name (e.g. org/jrpl/gen/Demo)
     * @param withMain whether to generate a main method
     * @param ir program IR instructions
     * @param registry shared instruction registry
     * @return compiled class bytecode
     */
    public static byte[] emit(String internalName,
                              boolean withMain,
                              List<Instruction> ir,
                              InstructionRegistry registry) {

        // Create class writer with frame computation
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES);

        // Define class header
        cw.visit(
                V21,
                ACC_PUBLIC,
                internalName,
                null,
                "java/lang/Object",
                null
        );

        // Emit default constructor
        emitConstructor(cw);

        // Emit run(stack) method
        emitRunMethod(cw, ir, registry);

        // Emit optional main method
        if (withMain) {
            emitMainMethod(cw, internalName);
        }

        // Finalize class
        cw.visitEnd();
        return cw.toByteArray();
    }

    // ============================================================
    // Constructor emission
    // ============================================================

    /** Emits the default public constructor. */
    private static void emitConstructor(ClassWriter cw) {

        // Create constructor visitor
        MethodVisitor mv = cw.visitMethod(
                ACC_PUBLIC,
                "<init>",
                "()V",
                null,
                null
        );

        mv.visitCode();

        // Call super()
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(
                INVOKESPECIAL,
                "java/lang/Object",
                "<init>",
                "()V",
                false
        );

        // Return
        mv.visitInsn(RETURN);

        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }

    // ============================================================
    // run(stack) emission
    // ============================================================

    /** Emits the static run(ExecStack) method. */
    private static void emitRunMethod(ClassWriter cw,
                                     List<Instruction> ir,
                                     InstructionRegistry registry) {

        // Create run method visitor
        MethodVisitor mv = cw.visitMethod(
                ACC_PUBLIC | ACC_STATIC,
                "run",
                "(Lorg/jrpl/runtime/ExecStack;)V",
                null,
                null
        );

        mv.visitCode();

        // Emit IR through registry-driven emitter
        IrEmitter.emit(ir, mv, registry);

        // Return void
        mv.visitInsn(RETURN);

        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }

    // ============================================================
    // main(String[]) emission
    // ============================================================

    /**
     * Emits the optional main(String[]) method.
     *
     * <p>The generated main method:
     * <ol>
     *   <li>Creates a new ExecStack</li>
     *   <li>Parses CLI args as doubles and pushes them</li>
     *   <li>Calls run(stack)</li>
     *   <li>Prints the top of the stack if non-empty</li>
     * </ol>
     */
    private static void emitMainMethod(ClassWriter cw, String internalName) {

        // Create main method visitor
        MethodVisitor mv = cw.visitMethod(
                ACC_PUBLIC | ACC_STATIC,
                "main",
                "([Ljava/lang/String;)V",
                null,
                null
        );

        mv.visitCode();

        // ========================================================
        // ExecStack stack = new ExecStack();
        // ========================================================

        mv.visitTypeInsn(NEW, "org/jrpl/runtime/ExecStack");
        mv.visitInsn(DUP);
        mv.visitMethodInsn(
                INVOKESPECIAL,
                "org/jrpl/runtime/ExecStack",
                "<init>",
                "()V",
                false
        );

        // Store stack in local 1
        mv.visitVarInsn(ASTORE, 1);

        // ========================================================
        // for each arg: stack.push(Double.parseDouble(arg))
        // ========================================================

        // int i = 0
        mv.visitInsn(ICONST_0);
        mv.visitVarInsn(ISTORE, 2);

        // Labels for loop
        var loopStart = new org.objectweb.asm.Label();
        var loopEnd = new org.objectweb.asm.Label();

        mv.visitLabel(loopStart);

        // if (i >= args.length) goto loopEnd
        mv.visitVarInsn(ILOAD, 2);
        mv.visitVarInsn(ALOAD, 0);
        mv.visitInsn(ARRAYLENGTH);
        mv.visitJumpInsn(IF_ICMPGE, loopEnd);

        // Load stack
        mv.visitVarInsn(ALOAD, 1);

        // Load args[i]
        mv.visitVarInsn(ALOAD, 0);
        mv.visitVarInsn(ILOAD, 2);
        mv.visitInsn(AALOAD);

        // Double.parseDouble(args[i])
        mv.visitMethodInsn(
                INVOKESTATIC,
                "java/lang/Double",
                "parseDouble",
                "(Ljava/lang/String;)D",
                false
        );

        // stack.push(value)
        mv.visitMethodInsn(
                INVOKEVIRTUAL,
                "org/jrpl/runtime/ExecStack",
                "push",
                "(D)V",
                false
        );

        // i++
        mv.visitIincInsn(2, 1);

        // goto loopStart
        mv.visitJumpInsn(GOTO, loopStart);

        mv.visitLabel(loopEnd);

        // ========================================================
        // run(stack)
        // ========================================================

        mv.visitVarInsn(ALOAD, 1);

        mv.visitMethodInsn(
                INVOKESTATIC,
                internalName,
                "run",
                "(Lorg/jrpl/runtime/ExecStack;)V",
                false
        );

        // ========================================================
        // if (!stack.isEmpty()) print(pop()) else print("Stack empty")
        // ========================================================

        var nonEmpty = new org.objectweb.asm.Label();
        var done = new org.objectweb.asm.Label();

        // if (stack.size() == 0) goto empty
        mv.visitVarInsn(ALOAD, 1);
        mv.visitMethodInsn(
                INVOKEVIRTUAL,
                "org/jrpl/runtime/ExecStack",
                "size",
                "()I",
                false
        );

        mv.visitJumpInsn(IFNE, nonEmpty);

        // Print "Stack empty"
        mv.visitFieldInsn(
                GETSTATIC,
                "java/lang/System",
                "out",
                "Ljava/io/PrintStream;"
        );

        mv.visitLdcInsn("Stack empty");

        mv.visitMethodInsn(
                INVOKEVIRTUAL,
                "java/io/PrintStream",
                "println",
                "(Ljava/lang/String;)V",
                false
        );

        mv.visitJumpInsn(GOTO, done);

        // Print top of stack
        mv.visitLabel(nonEmpty);

        mv.visitFieldInsn(
                GETSTATIC,
                "java/lang/System",
                "out",
                "Ljava/io/PrintStream;"
        );

        mv.visitVarInsn(ALOAD, 1);
        mv.visitMethodInsn(
                INVOKEVIRTUAL,
                "org/jrpl/runtime/ExecStack",
                "pop",
                "()D",
                false
        );

        mv.visitMethodInsn(
                INVOKEVIRTUAL,
                "java/io/PrintStream",
                "println",
                "(D)V",
                false
        );

        mv.visitLabel(done);

        // Return
        mv.visitInsn(RETURN);

        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }
}

