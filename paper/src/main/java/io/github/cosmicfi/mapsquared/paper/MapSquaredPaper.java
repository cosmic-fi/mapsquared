package io.github.cosmicfi.mapsquared.paper;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bstats.bukkit.Metrics;
import org.bukkit.Server;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.api.MapSquared;
import io.github.cosmicfi.mapsquared.common.MapSquaredCommon;
import io.github.cosmicfi.mapsquared.common.MapSquaredPlatform;
import io.github.cosmicfi.mapsquared.common.web.PlayerDataPublisher;
import io.github.cosmicfi.mapsquared.common.web.WebSettingsPublisher;
import io.github.cosmicfi.mapsquared.paper.listener.FoliaInitListener;
import io.github.cosmicfi.mapsquared.paper.listener.MapUpdateListeners;
import io.github.cosmicfi.mapsquared.paper.listener.WorldLoadListener;
import io.github.cosmicfi.mapsquared.paper.claims.OptionalClaimOverlayManager;
import io.github.cosmicfi.mapsquared.paper.util.Folia;

@DefaultQualifier(NonNull.class)
@Singleton
public final class MapSquaredPaper implements MapSquaredPlatform {
    private final Injector injector;
    private final MapSquaredCommon common;
    private final JavaPlugin plugin;
    private final Server server;
    private @MonotonicNonNull MapSquared api;
    private @Nullable ScheduledTask updateWorldData;
    private @Nullable ScheduledTask updatePlayers;
    private @Nullable MapUpdateListeners mapUpdateListeners;
    private @Nullable WorldLoadListener worldLoadListener;
    private @Nullable OptionalClaimOverlayManager claimOverlayManager;

    @Inject
    private MapSquaredPaper(
        final Injector injector,
        final MapSquaredCommon mapsquaredCommon,
        final Server server,
        final JavaPlugin plugin
    ) {
        this.injector = injector;
        this.common = mapsquaredCommon;
        this.server = server;
        this.plugin = plugin;
    }

    void init() {
        this.common.init();
        this.api = this.injector.getInstance(MapSquared.class);
        this.claimOverlayManager = new OptionalClaimOverlayManager(this.plugin, this.server, this.api);
        this.claimOverlayManager.start();
        this.server.getServicesManager().register(MapSquared.class, this.api, this.plugin, ServicePriority.Normal);
        new Metrics(this.plugin, 13571); // https://bstats.org/plugin/bukkit/mapsquared/13571
        if (Folia.FOLIA) {
            this.server.getPluginManager().registerEvents(new FoliaInitListener(this.plugin, this.common::updateCheck), this.plugin);
        } else {
            this.server.getScheduler().runTask(this.plugin, this.common::updateCheck);
        }
    }

    void onDisable() {
        if (this.claimOverlayManager != null) {
            this.claimOverlayManager.stop();
            this.claimOverlayManager = null;
        }
        if (this.api != null) {
            this.server.getServicesManager().unregister(MapSquared.class, this.api);
        }
        this.common.shutdown();
    }

    @Override
    public void startCallback() {
        this.worldLoadListener = this.injector.getInstance(WorldLoadListener.class);
        this.server.getPluginManager().registerEvents(this.worldLoadListener, this.plugin);

        this.mapUpdateListeners = this.injector.getInstance(MapUpdateListeners.class);
        this.mapUpdateListeners.register();

        final Runnable updatePlayersTask = this.injector.getInstance(PlayerDataPublisher.class);
        this.updatePlayers = this.server.getGlobalRegionScheduler().runAtFixedRate(
            this.plugin,
            $ -> updatePlayersTask.run(),
            20,
            20
        );
        final Runnable updateWorldDataTask = this.injector.getInstance(WebSettingsPublisher.class);
        this.updateWorldData = this.server.getGlobalRegionScheduler().runAtFixedRate(
            this.plugin,
            $ -> updateWorldDataTask.run(),
            1,
            5 * 20
        );
    }

    @Override
    public void stopCallback() {
        if (this.updateWorldData != null) {
            this.updateWorldData.cancel();
            this.updateWorldData = null;
        }

        if (this.updatePlayers != null) {
            this.updatePlayers.cancel();
            this.updatePlayers = null;
        }

        if (this.mapUpdateListeners != null) {
            this.mapUpdateListeners.unregister();
            this.mapUpdateListeners = null;
        }

        if (this.worldLoadListener != null) {
            HandlerList.unregisterAll(this.worldLoadListener);
            this.worldLoadListener = null;
        }
    }

    @Override
    public String version() {
        return this.plugin.getPluginMeta().getVersion();
    }
}
