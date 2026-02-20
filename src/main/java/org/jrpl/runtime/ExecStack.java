/**
 * Copyright (c) 2026 Massimo Costantini.
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE file in the project root for full license information.
 */
package org.jrpl.runtime;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import org.jrpl.runtime.obj.RplObject;
import org.jrpl.runtime.obj.RplReal;

/**
 * Runtime execution stack for jRPL.
 *
 * <p>
 * Internally this is an object stack (HP48-style), but the existing numeric
 * API is preserved for backward compatibility with the current compiler and tests.
 * </p>
 *
 * <p>
 * New commands should progressively use polymorphic dispatch on {@link RplObject}.
 * </p>
 */
public final class ExecStack {

    /** Internal storage for stack objects (bottom -> top). */
    private final Deque<RplObject> stack = new ArrayDeque<>();

    /* ============================================================
     * Backward-compatible numeric API (existing behavior)
     * ============================================================ */

    public void push(double value) {
        stack.addLast(new RplReal(value));
    }

    public double pop() {
        requireSize(1);
        return popReal().value;
    }

    public double peek() {
        requireSize(1);
        return peekReal().value;
    }

    public int size() {
        return stack.size();
    }

    public void clear() {
        stack.clear();
    }

    public void dup() {
        requireSize(1);

        // Duplicate the top object (for now, typically a RplReal).
        // If we later add mutable objects, we can revisit copy semantics.
        stack.addLast(stack.peekLast());
    }

    public void drop() {
        requireSize(1);
        stack.removeLast();
    }

    public void swap() {
        requireSize(2);

        RplObject a = stack.removeLast();
        RplObject b = stack.removeLast();

        stack.addLast(a);
        stack.addLast(b);
    }

    /* ============================================================
     * Arithmetic (numeric-only for now)
     * ============================================================ */

    public void add() {
        binaryOp((a, b) -> b + a);
    }

    public void sub() {
        binaryOp((a, b) -> b - a);
    }

    public void mul() {
        binaryOp((a, b) -> b * a);
    }

    public void div() {
        binaryOp((a, b) -> {
            if (a == 0.0) {
                throw new ArithmeticException("Division by zero");
            }
            return b / a;
        });
    }

    public void pow() {
        binaryOp((a, b) -> Math.pow(b, a));
    }

    /* ============================================================
     * Comparisons (numeric-only for now; 1.0 = true, 0.0 = false)
     * ============================================================ */

    public void cmpGT() {
        binaryOp((a, b) -> b > a ? 1.0 : 0.0);
    }

    public void cmpLT() {
        binaryOp((a, b) -> b < a ? 1.0 : 0.0);
    }

    public void cmpGE() {
        binaryOp((a, b) -> b >= a ? 1.0 : 0.0);
    }

    public void cmpLE() {
        binaryOp((a, b) -> b <= a ? 1.0 : 0.0);
    }

    public void cmpEQ() {
        binaryOp((a, b) -> b == a ? 1.0 : 0.0);
    }

    public void cmpNE() {
        binaryOp((a, b) -> b != a ? 1.0 : 0.0);
    }

    /* ============================================================
     * HP-style object API (new, used in next steps)
     * ============================================================ */

    /**
     * Pushes a first-class RPL object onto the stack.
     */
    public void pushObj(RplObject obj) {
        stack.addLast(obj);
    }

    /**
     * Pops a first-class RPL object from the stack.
     */
    public RplObject popObj() {
        requireSize(1);
        return stack.removeLast();
    }

    /**
     * Peeks the top first-class RPL object from the stack.
     */
    public RplObject peekObj() {
        requireSize(1);
        return stack.peekLast();
    }

    /**
     * Implements the ABS command using polymorphic dispatch.
     *
     * <p>This method removes the top object and pushes the result of invoking
     * {@link RplObject#abs()} on it.</p>
     */
    public void abs() {
        requireSize(1);

        // Pop top object
        RplObject obj = stack.removeLast();

        // Delegate semantics to the object itself
        RplObject result = obj.abs();

        // Push result
        stack.addLast(result);
    }

    /**
     * Returns a snapshot of the stack objects (bottom -> top).
     */
    public List<RplObject> snapshotObjects() {
        return List.copyOf(stack);
    }

    /* ============================================================
     * Introspection helpers (existing consumers: REPL + tests)
     * ============================================================ */

    /**
     * Returns a snapshot copy of the numeric view of the stack.
     * Bottom -> top order.
     *
     * <p>For now this assumes the stack contains only reals; if non-reals
     * are present, this method throws an exception.</p>
     */
    public List<Double> snapshot() {
        return snapshotObjects().stream()
                .map(this::asReal)
                .map(r -> r.value)
                .toList();
    }

    /**
     * Returns the stack content as a primitive double array.
     * Bottom -> top order.
     *
     * <p>Used mainly by unit tests. Assumes the stack contains only reals.</p>
     */
    public double[] toArray() {
        List<RplObject> objs = snapshotObjects();
        double[] arr = new double[objs.size()];
        for (int i = 0; i < objs.size(); i++) {
            arr[i] = asReal(objs.get(i)).value;
        }
        return arr;
    }

    /* ============================================================
     * Internal helpers
     * ============================================================ */

    private interface DoubleBinaryOp {
        double apply(double a, double b);
    }

    private void binaryOp(DoubleBinaryOp op) {
        requireSize(2);

        // Pop top two as reals (a is top, b is second)
        double a = popReal().value;
        double b = popReal().value;

        // Push result as real
        push(op.apply(a, b));
    }

    private void requireSize(int n) {
        if (stack.size() < n) {
            throw new IllegalStateException(
                    "Stack underflow: required " + n +
                            ", but size is " + stack.size());
        }
    }

    private RplReal popReal() {
        RplObject obj = stack.removeLast();
        return asReal(obj);
    }

    private RplReal peekReal() {
        RplObject obj = stack.peekLast();
        return asReal(obj);
    }

    private RplReal asReal(RplObject obj) {
        if (obj instanceof RplReal r) {
            return r;
        }
        throw new IllegalStateException(
                "Type error: expected Real on stack, found " + obj.getClass().getSimpleName());
    }
}
