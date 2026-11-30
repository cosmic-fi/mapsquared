package io.github.cosmicfi.mapsquared.common.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RenderConfigTest {
    @Test
    void acceptsDefaultAutomaticValue() {
        assertEquals(4, RenderConfig.parse("default", "workers", 4, 1, RenderConfig.MAX_WORKERS, true));
    }

    @Test
    void capsOutOfRangeAutomaticFallback() {
        assertEquals(RenderConfig.MAX_WORKERS,
            RenderConfig.parse("default", "workers", 1000, 1, RenderConfig.MAX_WORKERS, true));
    }

    @Test
    void invalidAndTooSmallValuesUseFallback() {
        assertEquals(4, RenderConfig.parse("not-a-number", "workers", 4, 1, RenderConfig.MAX_WORKERS, true));
        assertEquals(4, RenderConfig.parse("0", "workers", 4, 1, RenderConfig.MAX_WORKERS, true));
    }

    @Test
    void excessiveValuesAreCapped() {
        assertEquals(RenderConfig.MAX_WORKERS,
            RenderConfig.parse("1000", "workers", 4, 1, RenderConfig.MAX_WORKERS, true));
    }

    @Test
    void acceptsValuesWithinBounds() {
        assertEquals(8, RenderConfig.parse("8", "workers", 4, 1, RenderConfig.MAX_WORKERS, true));
    }
}
