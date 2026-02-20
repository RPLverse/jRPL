/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime;

import org.jrpl.runtime.obj.RplObject;
import org.jrpl.runtime.obj.RplReal;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Execution stack for jRPL runtime.
 *
 * Internally stores RplObject instances.
 *
 * Provides:
 *  - Object-based API (HP-style)
 *  - Double-based compatibility API (for compiler backend)
 */
public class ExecStack {

    private final Deque<RplObject> stack = new ArrayDeque<>();

    /* ============================================================
       Object API
       ============================================================ */

    /**
     * Pushes a runtime object.
     */
    public void pushObj(RplObject obj) {
        stack.push(obj);
    }

    /**
     * Pops a runtime object.
     */
    public RplObject popObj() {
        return stack.pop();
    }

    /**
     * Peeks at the top object.
     */
    public RplObject peekObj() {
        return stack.peek();
    }

    /**
     * @return current stack size
     */
    public int size() {
        return stack.size();
    }

    /* ============================================================
       Double compatibility API (used by compiled bytecode)
       ============================================================ */

    /**
     * Pushes a double as RplReal.
     */
    public void push(double value) {
        stack.push(new RplReal(value));
    }

    /**
     * Pops a double.
     * Throws if the top is not numeric.
     */
    public double pop() {
        RplObject obj = stack.pop();
        if (obj instanceof RplReal real) {
            return real.value();
        }
        throw new IllegalStateException("Expected numeric value on stack");
    }

    /**
     * Peeks a double.
     */
    public double peek() {
        RplObject obj = stack.peek();
        if (obj instanceof RplReal real) {
            return real.value();
        }
        throw new IllegalStateException("Expected numeric value on stack");
    }

    /* ============================================================
       Stack manipulation
       ============================================================ */

    public void dup() {
        stack.push(stack.peek());
    }

    public void drop() {
        stack.pop();
    }

    public void swap() {
        RplObject a = stack.pop();
        RplObject b = stack.pop();
        stack.push(a);
        stack.push(b);
    }

    /* ============================================================
       Arithmetic
       ============================================================ */

    public void add() {
        double b = pop();
        double a = pop();
        push(a + b);
    }

    public void sub() {
        double b = pop();
        double a = pop();
        push(a - b);
    }

    public void mul() {
        double b = pop();
        double a = pop();
        push(a * b);
    }

    public void div() {
        double b = pop();
        double a = pop();
        push(a / b);
    }

    public void pow() {
        double b = pop();
        double a = pop();
        push(Math.pow(a, b));
    }

    /* ============================================================
       Comparisons (push 1.0 for true, 0.0 for false)
       ============================================================ */

    public void gt() { push(pop2((a, b) -> a > b)); }
    public void lt() { push(pop2((a, b) -> a < b)); }
    public void ge() { push(pop2((a, b) -> a >= b)); }
    public void le() { push(pop2((a, b) -> a <= b)); }
    public void eq() { push(pop2((a, b) -> a == b)); }
    public void ne() { push(pop2((a, b) -> a != b)); }

    /**
     * Utility method for comparison operations.
     */
    private double pop2(Comparison op) {
        double b = pop();
        double a = pop();
        return op.apply(a, b) ? 1.0 : 0.0;
    }

    @FunctionalInterface
    private interface Comparison {
        boolean apply(double a, double b);
    }
}
