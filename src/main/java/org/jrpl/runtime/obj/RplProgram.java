package org.jrpl.runtime.obj;

import java.util.List;
import java.util.Objects;

/**
 * RPL program object (e.g., {@code << ... >>}) in HP48 style.
 *
 * <p>In HP48, programs are first-class objects that contain a sequence of items.
 * Items can be literals (reals, quoted symbols, nested programs, lists...) or executable names.
 *
 * <p>This class stores:
 * <ul>
 *   <li>{@link #items}: object-model representation (HP-style)</li>
 *   <li>{@link #source}: original textual form (for display)</li>
 * </ul>
 */
public final class RplProgram implements RplObject {

    /** Program items in evaluation order. */
    public final List<RplObject> items;

    /** Original textual representation (e.g., "<< 3 4 + >>"). */
    private final String source;

    public RplProgram(List<RplObject> items, String source) {
        this.items = List.copyOf(Objects.requireNonNull(items, "items"));
        this.source = Objects.requireNonNull(source, "source");
    }

    public String source() {
        return source;
    }

    @Override
    public String toString() {
        return source;
    }
}
