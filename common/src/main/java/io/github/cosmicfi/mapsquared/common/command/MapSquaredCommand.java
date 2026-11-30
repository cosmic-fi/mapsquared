package io.github.cosmicfi.mapsquared.common.command;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public abstract class MapSquaredCommand {
    protected final Commands commands;

    protected MapSquaredCommand(final Commands commands) {
        this.commands = commands;
    }

    public abstract void register();
}
