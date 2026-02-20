/*
 * Copyright (c) 2025 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */

package org.jrpl.compiler.codegen;

import org.objectweb.asm.MethodVisitor;

import static org.objectweb.asm.Opcodes.ALOAD;
import static org.objectweb.asm.Opcodes.INVOKEVIRTUAL;

/**
 * EmitContext provides a small, stable API surface for registry-driven
 * bytecode emission.
 *
 * <p>The registry must not depend on low-level emitter internals; instead,
 * it emits through this context.
 */
public final class EmitContext {

    /** The ASM method visitor receiving bytecode. */
    public final MethodVisitor mv;

    /**
     * Creates a new emission context.
     *
     * @param mv the method visitor
     */
    public EmitContext(MethodVisitor mv) {
        this.mv = mv;
    }

    /**
     * Emits a call to a void method on {@code ExecStack}.
     *
     * @param methodName the runtime method name
     */
    public void callStackVoid(String methodName) {

        // Load ExecStack (run(ExecStack) => local 0)
        mv.visitVarInsn(ALOAD, 0);

        // Invoke runtime method
        mv.visitMethodInsn(
                INVOKEVIRTUAL,
                "org/jrpl/runtime/ExecStack",
                methodName,
                "()V",
                false
        );
    }

    /**
     * Emits a call to a specific method on {@code ExecStack}.
     *
     * <p>This is useful if you later introduce non-void or argument methods.
     *
     * @param methodName runtime method name
     * @param descriptor JVM descriptor (e.g. "()V")
     */
    public void callStack(String methodName, String descriptor) {

        // Load ExecStack (run(ExecStack) => local 0)
        mv.visitVarInsn(ALOAD, 0);

        // Invoke runtime method
        mv.visitMethodInsn(
                INVOKEVIRTUAL,
                "org/jrpl/runtime/ExecStack",
                methodName,
                descriptor,
                false
        );
    }
}

