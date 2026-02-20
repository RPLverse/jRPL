/*
 * Copyright 2026 jRPL
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */

package org.jrpl.runtime.obj;

import java.util.List;
import java.util.Objects;

/**
 * RPL list object (HP48-style).
 *
 * Example:
 *   { 1 2 3 }
 *
 * Lists are first-class objects and are never executed.
 */
public final class RplList implements RplObject {

    /** Elements contained in the list. */
    public final List<RplObject> elements;

    /** Original textual representation. */
    private final String source;

    public RplList(List<RplObject> elements, String source) {
        this.elements = List.copyOf(Objects.requireNonNull(elements));
        this.source = Objects.requireNonNull(source);
    }

    public String source() {
        return source;
    }

    @Override
    public String toString() {
        return source;
    }
}
