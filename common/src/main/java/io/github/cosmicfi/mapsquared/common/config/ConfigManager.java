package io.github.cosmicfi.mapsquared.common.config;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.api.WorldIdentifier;
import io.github.cosmicfi.mapsquared.common.MapSquaredDirectories;
import io.github.cosmicfi.mapsquared.common.server.ServerAccess;
import io.github.cosmicfi.mapsquared.common.util.MapSquaredJarAccess;
import io.github.cosmicfi.mapsquared.common.world.WorldIdentifiers;

@DefaultQualifier(NonNull.class)
@Singleton
public final class ConfigManager {
    private final MapSquaredDirectories directories;
    private final MapSquaredJarAccess mapsquaredJar;
    private final WorldConfigContainer<WorldConfig, Config> worldConfigContainer;
    private final WorldConfigContainer<WorldAdvanced, Advanced> worldAdvancedContainer;

    @Inject
    private ConfigManager(
        final MapSquaredDirectories directories,
        final MapSquaredJarAccess mapsquaredJar,
        final ServerAccess serverAccess
    ) {
        this.directories = directories;
        this.mapsquaredJar = mapsquaredJar;
        this.worldConfigContainer = new WorldConfigContainer<>(WorldConfig::new, Config::config, serverAccess);
        this.worldAdvancedContainer = new WorldConfigContainer<>(WorldAdvanced::new, Advanced::config, serverAccess);
    }

    public void init() {
        this.reload();
    }

    public void reload() {
        Config.reload(this.directories);
        this.worldConfigContainer.reload();

        Advanced.reload(this.directories);
        this.worldAdvancedContainer.reload();

        Messages.reload(this.mapsquaredJar, this.directories);
    }

    public WorldConfig worldConfig(final ServerLevel level) {
        return this.worldConfigContainer.config(level);
    }

    public WorldAdvanced worldAdvanced(final ServerLevel level) {
        return this.worldAdvancedContainer.config(level);
    }

    private static final class WorldConfigContainer<W extends AbstractWorldConfig<P>, P extends AbstractConfig> {
        private final Map<WorldIdentifier, W> configs = new ConcurrentHashMap<>();
        private final BiFunction<P, ServerLevel, W> worldConfigFactory;
        private final Supplier<P> parentConfigSupplier;
        private final ServerAccess serverAccess;

        WorldConfigContainer(
            final BiFunction<P, ServerLevel, W> worldConfigFactory,
            final Supplier<P> parentConfigSupplier,
            final ServerAccess serverAccess
        ) {
            this.worldConfigFactory = worldConfigFactory;
            this.parentConfigSupplier = parentConfigSupplier;
            this.serverAccess = serverAccess;
        }

        void reload() {
            this.configs.clear();
            for (final ServerLevel level : this.serverAccess.levels()) {
                this.configs.put(WorldIdentifiers.identifier(level), this.create(level));
            }
        }

        W config(final ServerLevel level) {
            return this.configs.computeIfAbsent(WorldIdentifiers.identifier(level), $ -> this.create(level));
        }

        W create(final ServerLevel level) {
            return this.worldConfigFactory.apply(this.parentConfigSupplier.get(), level);
        }
    }
}
