package org.jrpl.interpreter;

import org.jrpl.runtime.RplRuntime;

/**
 * Represents a runtime-only REPL command.
 *
 * <p>These commands are specific to the HP-style REPL
 * and are not part of the jRPL compiler language.
 */
@FunctionalInterface
public interface ReplCommand {

    /**
     * Executes this command using the given runtime.
     *
     * @param runtime current HP-style runtime state
     */
    void execute(RplRuntime runtime);
}
