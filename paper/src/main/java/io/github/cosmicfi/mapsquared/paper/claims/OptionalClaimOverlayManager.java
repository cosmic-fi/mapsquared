package io.github.cosmicfi.mapsquared.paper.claims;

import io.github.cosmicfi.mapsquared.api.MapSquared;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import org.bukkit.Server;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class OptionalClaimOverlayManager implements Listener {
    private static final Map<String, String> INTEGRATIONS = Map.of(
        "WorldGuard", "io.github.cosmicfi.mapsquared.paper.claims.WorldGuardClaimOverlay",
        "GriefPrevention", "io.github.cosmicfi.mapsquared.paper.claims.GriefPreventionClaimOverlay"
    );

    private final JavaPlugin plugin;
    private final Server server;
    private final MapSquared mapsquared;
    private final Map<String, ClaimOverlayIntegration> integrations = new HashMap<>();
    private ScheduledTask refreshTask;

    public OptionalClaimOverlayManager(final JavaPlugin plugin, final Server server, final MapSquared mapsquared) {
        this.plugin = plugin;
        this.server = server;
        this.mapsquared = mapsquared;
    }

    public void start() {
        this.server.getPluginManager().registerEvents(this, this.plugin);
        for (final String pluginName : INTEGRATIONS.keySet()) {
            if (this.server.getPluginManager().isPluginEnabled(pluginName)) {
                this.install(pluginName);
            }
        }
        this.refreshTask = this.server.getGlobalRegionScheduler().runAtFixedRate(
            this.plugin,
            task -> this.refresh(),
            20,
            100
        );
    }

    public void stop() {
        if (this.refreshTask != null) {
            this.refreshTask.cancel();
            this.refreshTask = null;
        }
        this.integrations.values().forEach(ClaimOverlayIntegration::close);
        this.integrations.clear();
        HandlerList.unregisterAll(this);
    }

    @EventHandler
    public void onPluginEnable(final PluginEnableEvent event) {
        final String pluginName = event.getPlugin().getName();
        if (INTEGRATIONS.containsKey(pluginName)) {
            this.install(pluginName);
        }
    }

    @EventHandler
    public void onPluginDisable(final PluginDisableEvent event) {
        final String pluginName = event.getPlugin().getName();
        final ClaimOverlayIntegration integration = this.integrations.remove(pluginName);
        if (integration != null) {
            integration.close();
            this.plugin.getLogger().info("Disabled " + pluginName + " claim overlays.");
        }
    }

    private void install(final String pluginName) {
        if (this.integrations.containsKey(pluginName)) {
            return;
        }
        try {
            final Class<?> integrationClass = Class.forName(
                INTEGRATIONS.get(pluginName),
                true,
                this.plugin.getClass().getClassLoader()
            );
            final Method create = integrationClass.getMethod("create", JavaPlugin.class, MapSquared.class);
            final ClaimOverlayIntegration integration = (ClaimOverlayIntegration) create.invoke(null, this.plugin, this.mapsquared);
            this.integrations.put(pluginName, integration);
            this.plugin.getLogger().info("Enabled " + pluginName + " claim overlays.");
            this.refresh();
        } catch (final InvocationTargetException ex) {
            this.logIntegrationFailure(pluginName, ex.getCause());
        } catch (final ReflectiveOperationException | LinkageError ex) {
            this.logIntegrationFailure(pluginName, ex);
        }
    }

    private void refresh() {
        new HashMap<>(this.integrations).forEach((pluginName, integration) -> {
            try {
                integration.refresh();
            } catch (final RuntimeException | LinkageError ex) {
                this.logIntegrationFailure(pluginName, ex);
                this.integrations.remove(pluginName);
                integration.close();
            }
        });
    }

    private void logIntegrationFailure(final String pluginName, final Throwable error) {
        this.plugin.getLogger().log(Level.SEVERE, "Could not update " + pluginName + " claim overlays.", error);
    }
}
