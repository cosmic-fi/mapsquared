package io.github.cosmicfi.mapsquared.paper.world;

import com.google.inject.assistedinject.Assisted;
import com.google.inject.assistedinject.AssistedInject;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.Server;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.MapSquaredDirectories;
import io.github.cosmicfi.mapsquared.common.config.ConfigManager;
import io.github.cosmicfi.mapsquared.common.render.RenderFactory;
import io.github.cosmicfi.mapsquared.common.web.MarkerDataPublisher;
import io.github.cosmicfi.mapsquared.common.web.WebJsonStore;
import io.github.cosmicfi.mapsquared.common.world.MapWorldInternal;
import io.github.cosmicfi.mapsquared.paper.util.Folia;

@DefaultQualifier(NonNull.class)
public final class PaperMapWorld extends MapWorldInternal {
    private final MarkerTaskHandler markerTaskHandler;

    @AssistedInject
    private PaperMapWorld(
        @Assisted final ServerLevel level,
        final JavaPlugin plugin,
        final RenderFactory renderFactory,
        final MapSquaredDirectories directories,
        final Server server,
        final ConfigManager configManager,
        final MarkerDataPublisher.Factory taskFactory,
        final WebJsonStore jsonStore
    ) {
        super(level, renderFactory, directories, configManager, jsonStore);

        if (Folia.FOLIA) {
            this.markerTaskHandler = new FoliaMarkerTaskHandler(plugin, server, taskFactory);
        } else {
            this.markerTaskHandler = new PaperMarkerTaskHandler(plugin, server, taskFactory);
        }
    }

    @Override
    public BlockPos getSpawnPos() {
        return this.serverLevel().serverLevelData.getRespawnData().pos();
    }

    @Override
    public void shutdown() {
        this.markerTaskHandler.shutdown();
        super.shutdown();
    }

    private interface MarkerTaskHandler {
        void shutdown();
    }

    private final class PaperMarkerTaskHandler implements MarkerTaskHandler {
        private final BukkitTask updateMarkersTask;

        private PaperMarkerTaskHandler(
            final JavaPlugin plugin,
            final Server server,
            final MarkerDataPublisher.Factory taskFactory
        ) {
            this.updateMarkersTask = server.getScheduler()
                .runTaskTimer(plugin, taskFactory.create(PaperMapWorld.this), 20 * 5, 20L * PaperMapWorld.this.config().MARKER_API_UPDATE_INTERVAL_SECONDS);
        }

        @Override
        public void shutdown() {
            this.updateMarkersTask.cancel();
        }
    }

    private final class FoliaMarkerTaskHandler implements MarkerTaskHandler {
        private final ScheduledTask updateMarkersTask;

        private FoliaMarkerTaskHandler(
            final JavaPlugin plugin,
            final Server server,
            final MarkerDataPublisher.Factory taskFactory
        ) {
            final MarkerDataPublisher publisher = taskFactory.create(PaperMapWorld.this);
            this.updateMarkersTask = server.getAsyncScheduler().runAtFixedRate(
                plugin,
                task -> publisher.run(),
                5,
                PaperMapWorld.this.config().MARKER_API_UPDATE_INTERVAL_SECONDS,
                TimeUnit.SECONDS
            );
        }

        @Override
        public void shutdown() {
            this.updateMarkersTask.cancel();
        }
    }
}
