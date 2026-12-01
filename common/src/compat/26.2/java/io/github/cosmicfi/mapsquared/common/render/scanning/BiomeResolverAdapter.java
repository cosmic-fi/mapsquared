package io.github.cosmicfi.mapsquared.common.render.scanning;

import net.minecraft.world.level.biome.BiomeManager;

final class BiomeResolverAdapter {
    private BiomeResolverAdapter() {
    }

    static BiomeManager.NoiseBiomeSource create(final BiomeColorSampler sampler) {
        return sampler::noiseBiome;
    }
}
