package io.github.cosmicfi.mapsquared.api;

import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * Static singleton for conveniently accessing the mapsquared API instance.
 * Prefer using the platform's service manager when available.
 */
public final class MapSquaredProvider {
    private static MapSquared instance = null;

    private MapSquaredProvider() {
        throw new UnsupportedOperationException("This class cannot be instantiated.");
    }

    /**
     * Gets an instance of the {@link MapSquared} service,
     * throwing {@link IllegalStateException} if an instance is not yet loaded.
     *
     * <p>Will never return null.</p>
     *
     * @return an api instance
     * @throws IllegalStateException if the api is not loaded
     */
    public static @NonNull MapSquared get() {
        if (instance == null) {
            throw new IllegalStateException("The mapsquared API is not loaded.");
        }
        return instance;
    }

    static void register(final @NonNull MapSquared instance) {
        MapSquaredProvider.instance = instance;
    }

    static void unregister() {
        MapSquaredProvider.instance = null;
    }
}
