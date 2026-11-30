package io.github.cosmicfi.mapsquared.common;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;
import javax.imageio.ImageIO;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.api.MapSquared;
import io.github.cosmicfi.mapsquared.api.MapSquaredProvider;
import io.github.cosmicfi.mapsquared.common.command.Commands;
import io.github.cosmicfi.mapsquared.common.config.Config;
import io.github.cosmicfi.mapsquared.common.config.ConfigManager;
import io.github.cosmicfi.mapsquared.common.config.Messages;
import io.github.cosmicfi.mapsquared.common.player.AbstractPlayerManager;
import io.github.cosmicfi.mapsquared.common.render.scanning.BiomeColorTables;
import io.github.cosmicfi.mapsquared.common.updatechecker.UpdateChecker;
import io.github.cosmicfi.mapsquared.common.util.ReflectionUtil;
import io.github.cosmicfi.mapsquared.common.util.MapSquaredJarAccess;
import io.github.cosmicfi.mapsquared.common.util.concurrent.GlobalBackgroundExecutor;
import io.github.cosmicfi.mapsquared.common.util.concurrent.Threads;
import io.github.cosmicfi.mapsquared.common.util.text.Components;
import io.github.cosmicfi.mapsquared.common.web.WebJsonStore;
import io.github.cosmicfi.mapsquared.common.web.httpd.EmbeddedWebServer;
import io.github.cosmicfi.mapsquared.common.world.WorldManagerImpl;
import io.github.cosmicfi.mapsquared.common.world.layer.SpawnIconLayer;

@DefaultQualifier(NonNull.class)
@Singleton
public final class MapSquaredCommon {
    private final Injector injector;
    private final MapSquaredPlatform platform;
    private final MapSquaredDirectories directories;
    private final ConfigManager configManager;
    private final AbstractPlayerManager playerManager;
    private final WorldManagerImpl worldManager;
    private final Commands commands;
    private final MapSquaredJarAccess mapsquaredJar;
    private final WebJsonStore jsonStore;
    private final GlobalBackgroundExecutor backgroundExecutor;

    @Inject
    private MapSquaredCommon(
        final Injector injector,
        final MapSquaredPlatform platform,
        final MapSquaredDirectories directories,
        final ConfigManager configManager,
        final AbstractPlayerManager playerManager,
        final WorldManagerImpl worldManager,
        final Commands commands,
        final MapSquaredJarAccess mapsquaredJar,
        final WebJsonStore jsonStore,
        final GlobalBackgroundExecutor backgroundExecutor
    ) {
        this.injector = injector;
        this.platform = platform;
        this.directories = directories;
        this.configManager = configManager;
        this.playerManager = playerManager;
        this.worldManager = worldManager;
        this.commands = commands;
        this.mapsquaredJar = mapsquaredJar;
        this.jsonStore = jsonStore;
        this.backgroundExecutor = backgroundExecutor;
    }

    public void init() {
        this.configManager.init();
        this.directories.init();
        this.start();
        this.setupApi();
        this.commands.registerCommands();
    }

    private void start() {
        this.mapsquaredJar.extract("web", this.directories.webDirectory(), Config.UPDATE_WEB_DIR);
        BiomeColorTables.loadImages(this.directories);
        this.backgroundExecutor.start();
        this.worldManager.start();
        this.platform.startCallback();
        if (Config.HTTPD_ENABLED) {
            EmbeddedWebServer.startServer(this.directories, this.jsonStore);
        } else {
            Logging.logger().info(Messages.LOG_INTERNAL_WEB_DISABLED);
        }
    }

    private void stop() {
        if (Config.HTTPD_ENABLED) {
            EmbeddedWebServer.stopServer();
        }
        this.platform.stopCallback();
        this.worldManager.shutdown();
        this.backgroundExecutor.shutdown();
        if (Config.HTTPD_ENABLED && !Config.FLUSH_JSON_IMMEDIATELY) {
            this.jsonStore.flush();
        }
        this.jsonStore.clear();
    }

    public void reload(final Audience audience) {
        this.stop();

        this.configManager.reload();
        this.directories.init();
        this.playerManager.reload();

        this.start();

        final Component success = Messages.PLUGIN_RELOADED.withPlaceholders(
            Components.placeholder("name", "MapSquared"),
            Components.placeholder("version", this.platform.version())
        );
        audience.sendMessage(success);
    }

    public void updateCheck() {
        if (!Config.UPDATE_CHECKER) {
            return;
        }
        Thread.ofVirtual().name(Threads.name("update-checker")).start(() -> new UpdateChecker(Logging.logger()).checkVersion());
    }

    private void setupApi() {
        final MapSquared api = this.injector.getInstance(MapSquared.class);

        try {
            api.iconRegistry().register(SpawnIconLayer.KEY, ImageIO.read(this.directories.webDirectory().resolve("images/icon/spawn.png").toFile()));
        } catch (final IOException ex) {
            Logging.logger().warn("Failed to register spawn icon", ex);
        }

        final Method register = ReflectionUtil.needMethod(MapSquaredProvider.class, List.of("register"), MapSquared.class);
        ReflectionUtil.invokeOrThrow(register, null, api);
    }

    private void shutdownApi() {
        final Method unregister = ReflectionUtil.needMethod(MapSquaredProvider.class, List.of("unregister"));
        ReflectionUtil.invokeOrThrow(unregister, null);
    }

    public void shutdown() {
        this.shutdownApi();
        this.stop();
    }
}
