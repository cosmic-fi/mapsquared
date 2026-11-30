package io.github.cosmicfi.mapsquared.api;

import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * Represents a world mapped by mapsquared.
 */
public interface MapWorld {

    /**
     * Gets the layer registry for this world.
     *
     * @return the layer registry
     */
    @NonNull Registry<LayerProvider> layerRegistry();

    /**
     * Get the identifier of this world.
     *
     * @return identifier
     */
    @NonNull WorldIdentifier identifier();

}
