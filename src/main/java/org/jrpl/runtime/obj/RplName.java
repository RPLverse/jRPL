package org.jrpl.runtime.obj;

import java.util.Objects;

/**
 * Executable name token inside an RPL program (HP48-style).
 *
 * <p>This represents an unquoted identifier or operator inside a program object.
 * When evaluated, it is executed (looked up in the environment, or resolved as a builtin/instruction),
 * rather than being pushed as a literal value.
 *
 * <p>Examples inside a program:
 * <ul>
 *   <li>{@code +} (operator)</li>
 *   <li>{@code DUP} (stack op)</li>
 *   <li>{@code A} (name recall if defined)</li>
 * </ul>
 */
public final class RplName implements RplObject {

    /** Name text (case preserved). */
    public final String name;

    public RplName(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    @Override
    public String toString() {
        return name;
    }
}
