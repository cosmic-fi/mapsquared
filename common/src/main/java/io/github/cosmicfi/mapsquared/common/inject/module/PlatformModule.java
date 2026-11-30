package io.github.cosmicfi.mapsquared.common.inject.module;

import com.google.inject.AbstractModule;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.MapSquaredPlatform;
import io.github.cosmicfi.mapsquared.common.util.MapSquaredJarAccess;
import io.github.cosmicfi.mapsquared.common.util.concurrent.EntityScheduler;
import io.github.cosmicfi.mapsquared.common.world.WorldManager;
import io.github.cosmicfi.mapsquared.common.world.WorldManagerImpl;

@DefaultQualifier(NonNull.class)
public final class PlatformModule extends AbstractModule {
    private final @Nullable MapSquaredPlatform platform;
    private final @Nullable Class<? extends MapSquaredPlatform> platformClass;
    private final Class<? extends MapSquaredJarAccess> jarAccess;
    private final Class<? extends EntityScheduler> entitySchedulerClass;
    private final Class<? extends WorldManagerImpl> worldManagerClass;

    public PlatformModule(
        final @Nullable MapSquaredPlatform platform,
        final @Nullable Class<? extends MapSquaredPlatform> platformClass,
        final Class<? extends MapSquaredJarAccess> jarAccess,
        final Class<? extends EntityScheduler> entitySchedulerClass,
        final Class<? extends WorldManagerImpl> worldManagerClass
    ) {
        this.platform = platform;
        this.platformClass = platformClass;
        this.jarAccess = jarAccess;
        this.entitySchedulerClass = entitySchedulerClass;
        this.worldManagerClass = worldManagerClass;
    }

    @Override
    protected void configure() {
        if (this.platformClass != null) {
            this.bind(MapSquaredPlatform.class).to(this.platformClass);
        } else if (this.platform != null) {
            this.bind(MapSquaredPlatform.class).toInstance(this.platform);
        } else {
            throw new IllegalArgumentException();
        }

        this.bind(MapSquaredJarAccess.class)
            .to(this.jarAccess);

        this.bind(EntityScheduler.class)
            .to(this.entitySchedulerClass);

        this.bind(WorldManager.class)
            .to(this.worldManagerClass);

        if (!this.worldManagerClass.equals(WorldManagerImpl.class)) {
            this.bind(WorldManagerImpl.class)
                .to(this.worldManagerClass);
        }
    }
}
