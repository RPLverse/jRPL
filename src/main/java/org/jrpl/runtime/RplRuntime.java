/*
 * Copyright 2026 jRPL
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */

package org.jrpl.runtime;

import java.util.HashMap;
import java.util.Map;

import org.jrpl.runtime.obj.RplObject;

/**
 * Represents the full HP-style runtime state.
 *
 * <p>This class encapsulates all mutable runtime state required
 * by the REPL:
 *
 * <ul>
 *   <li>The data stack</li>
 *   <li>The current directory (flat namespace for now)</li>
 * </ul>
 *
 * <p>This abstraction prepares the architecture for:
 * <ul>
 *   <li>Hierarchical directories</li>
 *   <li>Mode flags (FIX/SCI/ENG, RAD/DEG...)</li>
 *   <li>System variables</li>
 * </ul>
 */
public final class RplRuntime {

    /** Data stack (HP-style stack). */
    private final ExecStack stack = new ExecStack();

    /** Current directory (flat map for now). */
    private final Map<String, RplObject> directory = new HashMap<>();

    /**
     * Returns the runtime stack.
     */
    public ExecStack stack() {
        return stack;
    }

    /**
     * Returns the current directory.
     */
    public Map<String, RplObject> directory() {
        return directory;
    }
}
