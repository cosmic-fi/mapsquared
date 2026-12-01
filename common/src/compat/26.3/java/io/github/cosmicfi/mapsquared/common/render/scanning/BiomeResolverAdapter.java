package io.github.cosmicfi.mapsquared.common.render.scanning;

import net.minecraft.world.level.biome.BiomeResolver;

final class BiomeResolverAdapter {
    private BiomeResolverAdapter() {
    }

    static BiomeResolver create(final BiomeColorSampler sampler) {
        return sampler::noiseBiome;
    }
}
