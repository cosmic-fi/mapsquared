package io.github.cosmicfi.mapsquared.common.inject;

import com.google.inject.Module;
import com.google.inject.assistedinject.FactoryModuleBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.MapSquaredPlatform;
import io.github.cosmicfi.mapsquared.common.inject.module.ApiModule;
import io.github.cosmicfi.mapsquared.common.inject.module.PlatformModule;
import io.github.cosmicfi.mapsquared.common.inject.module.VanillaChunkSnapshotProviderFactoryModule;
import io.github.cosmicfi.mapsquared.common.inject.module.VanillaRegionFileDirectoryResolverModule;
import io.github.cosmicfi.mapsquared.common.util.MapSquaredJarAccess;
import io.github.cosmicfi.mapsquared.common.util.concurrent.EntityScheduler;
import io.github.cosmicfi.mapsquared.common.web.MarkerDataPublisher;
import io.github.cosmicfi.mapsquared.common.world.MapWorldInternal;
import io.github.cosmicfi.mapsquared.common.world.WorldManagerImpl;

import static java.util.Objects.requireNonNull;

@DefaultQualifier(NonNull.class)
public final class MapSquaredModulesBuilder {
    private final @Nullable MapSquaredPlatform platform;
    private final @Nullable Class<? extends MapSquaredPlatform> platformClass;
    private final List<Module> extraModules = new ArrayList<>();
    private boolean vanillaRegionFileDirectoryResolver;
    private boolean vanillaChunkSnapshotProviderFactory;
    private @Nullable Class<? extends MapWorldInternal> mapWorldClass;
    private Class<? extends MapSquaredJarAccess> mapsquaredJarAccess = MapSquaredJarAccess.JarFromCodeSource.class;
    private Class<? extends EntityScheduler> entitySchedulerClass = EntityScheduler.ImmediateEntityScheduler.class;
    private Class<? extends WorldManagerImpl> worldManagerClass = WorldManagerImpl.class;

    private MapSquaredModulesBuilder(final MapSquaredPlatform platform) {
        this.platform = platform;
        this.platformClass = null;
    }

    private MapSquaredModulesBuilder(final Class<? extends MapSquaredPlatform> platformClass) {
        this.platform = null;
        this.platformClass = platformClass;
    }

    public MapSquaredModulesBuilder worldManager(final Class<? extends WorldManagerImpl> worldManagerClass) {
        this.worldManagerClass = worldManagerClass;
        return this;
    }

    public MapSquaredModulesBuilder mapWorld(final Class<? extends MapWorldInternal> mapWorldClass) {
        this.mapWorldClass = mapWorldClass;
        return this;
    }

    public MapSquaredModulesBuilder vanillaChunkSnapshotProviderFactory() {
        this.vanillaChunkSnapshotProviderFactory = true;
        return this;
    }

    public MapSquaredModulesBuilder vanillaRegionFileDirectoryResolver() {
        this.vanillaRegionFileDirectoryResolver = true;
        return this;
    }

    public MapSquaredModulesBuilder entityScheduler(final Class<? extends EntityScheduler> entitySchedulerClass) {
        this.entitySchedulerClass = entitySchedulerClass;
        return this;
    }

    public MapSquaredModulesBuilder withModules(final Module... modules) {
        this.extraModules.addAll(Arrays.asList(modules));
        return this;
    }

    public MapSquaredModulesBuilder withModule(final Module module) {
        this.extraModules.add(module);
        return this;
    }

    public MapSquaredModulesBuilder mapsquaredJarAccess(final Class<? extends MapSquaredJarAccess> mapsquaredJarAccess) {
        this.mapsquaredJarAccess = mapsquaredJarAccess;
        return this;
    }

    public List<Module> build() {
        requireNonNull(this.mapWorldClass, "mapWorldClass");

        final List<Module> baseModules = List.of(
            new ApiModule(),
            new PlatformModule(this.platform, this.platformClass, this.mapsquaredJarAccess, this.entitySchedulerClass, this.worldManagerClass),
            new FactoryModuleBuilder().implement(MapWorldInternal.class, this.mapWorldClass).build(MapWorldInternal.Factory.class),
            new FactoryModuleBuilder().build(MarkerDataPublisher.Factory.class)
        );

        final List<Module> modules = new ArrayList<>(baseModules);

        if (this.vanillaChunkSnapshotProviderFactory) {
            modules.add(new VanillaChunkSnapshotProviderFactoryModule());
        }

        if (this.vanillaRegionFileDirectoryResolver) {
            modules.add(new VanillaRegionFileDirectoryResolverModule());
        }

        modules.addAll(this.extraModules);
        return modules;
    }

    public static MapSquaredModulesBuilder forPlatform(final MapSquaredPlatform platform) {
        return new MapSquaredModulesBuilder(platform);
    }

    public static MapSquaredModulesBuilder forPlatform(final Class<? extends MapSquaredPlatform> platformClass) {
        return new MapSquaredModulesBuilder(platformClass);
    }
}
