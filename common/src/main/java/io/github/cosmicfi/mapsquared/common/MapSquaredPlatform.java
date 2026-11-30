package io.github.cosmicfi.mapsquared.common;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public interface MapSquaredPlatform {
    void startCallback();

    void stopCallback();

    String version();

    default boolean hasMod(final String id) {
        return false;
    }
}
