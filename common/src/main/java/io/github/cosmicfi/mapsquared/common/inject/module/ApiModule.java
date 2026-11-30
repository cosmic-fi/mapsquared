package io.github.cosmicfi.mapsquared.common.inject.module;

import com.google.inject.AbstractModule;
import io.github.cosmicfi.mapsquared.api.MapSquared;
import io.github.cosmicfi.mapsquared.common.api.MapSquaredImpl;

public final class ApiModule extends AbstractModule {
    @Override
    protected void configure() {
        this.bind(MapSquared.class)
            .to(MapSquaredImpl.class);
    }
}
