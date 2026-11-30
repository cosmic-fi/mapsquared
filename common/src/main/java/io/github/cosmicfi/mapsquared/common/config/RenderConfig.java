package io.github.cosmicfi.mapsquared.common.config;

import io.github.cosmicfi.mapsquared.common.Logging;

/**
 * Execution limits for one render mode.
 */
public class RenderConfig {
    static final int MAX_WORKERS = 32;
    static final int MAX_CHUNK_REQUESTS = 8_192;
    static final int MAX_ACTIVE_CHUNKS = 8_192;
    static final int MAX_ACTIVE_REGIONS = 256;
    static final int MAX_COLUMN_CHUNKS = 256;
    static final int MAX_IDLE_CHUNK_CACHE_SIZE = 8_192;

    public final int workers;
    public final int maxChunkRequests;
    public final int maxActiveChunks;
    public final int maxActiveRegions;
    public final int maxColumnChunks;
    public final int idleChunkCacheSize;

    RenderConfig(final AbstractWorldConfig<?> config, final String path) {
        this(config, path, automaticWorkers());
    }

    RenderConfig(final AbstractWorldConfig<?> config, final String path, final int defaultWorkers) {
        this.workers = automatic(config, path + ".workers", defaultWorkers, 1, MAX_WORKERS);
        this.maxChunkRequests = automatic(config, path + ".max-chunk-requests", Math.multiplyExact(this.workers, 96), 1, MAX_CHUNK_REQUESTS);
        this.maxActiveChunks = automatic(config, path + ".max-active-chunks", Math.multiplyExact(this.workers, 64), 1, MAX_ACTIVE_CHUNKS);
        this.maxActiveRegions = fixed(config, path + ".max-active-regions", 2, 1, MAX_ACTIVE_REGIONS);
        this.maxColumnChunks = fixed(config, path + ".max-column-chunks", 16, 1, MAX_COLUMN_CHUNKS);
        this.idleChunkCacheSize = automatic(config, path + ".idle-chunk-cache-size", this.maxActiveChunks, 0, MAX_IDLE_CHUNK_CACHE_SIZE);
    }

    private static int automatic(final AbstractWorldConfig<?> config, final String path, final int fallback, final int minimum, final int maximum) {
        return parse(override(path, config.getString(path, "default")), path, fallback, minimum, maximum, true);
    }

    static int fixed(final AbstractWorldConfig<?> config, final String path, final int fallback, final int minimum, final int maximum) {
        return parse(override(path, Integer.toString(config.getInt(path, fallback))), path, fallback, minimum, maximum, false);
    }

    static String override(final String path, final String configured) {
        return System.getProperty("mapsquared." + path, configured);
    }

    static int parse(
        final String value,
        final String path,
        final int fallback,
        final int minimum,
        final int maximum,
        final boolean automatic
    ) {
        final int safeFallback = Math.max(minimum, Math.min(maximum, fallback));
        if (automatic && value.equalsIgnoreCase("default")) {
            return safeFallback;
        }
        final int parsed;
        try {
            parsed = Integer.parseInt(value);
        } catch (final NumberFormatException ex) {
            Logging.logger().warn("{} must be an integer{}; using {} instead of '{}'", path, automatic ? " or 'default'" : "", safeFallback, value);
            return safeFallback;
        }
        if (parsed < minimum) {
            Logging.logger().warn("{} must be at least {}; using {} instead of {}", path, minimum, safeFallback, parsed);
            return safeFallback;
        }
        if (parsed > maximum) {
            Logging.logger().warn("{} must be at most {}; limiting {} to {}", path, maximum, parsed, maximum);
            return maximum;
        }
        return parsed;
    }

    static int automaticWorkers() {
        final int halfProcessors = Runtime.getRuntime().availableProcessors() / 2;
        if (halfProcessors <= 4) {
            return halfProcessors <= 3 ? 1 : 2;
        }
        return halfProcessors / 2;
    }
}
