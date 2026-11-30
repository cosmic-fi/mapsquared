package io.github.cosmicfi.mapsquared.paper;

import com.google.inject.Guice;
import com.google.inject.Injector;
import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.inject.MapSquaredModulesBuilder;
import io.github.cosmicfi.mapsquared.common.util.MapSquaredJarAccess;
import io.github.cosmicfi.mapsquared.paper.config.LegacyDataDirectoryMigration;
import io.github.cosmicfi.mapsquared.paper.inject.module.PaperModule;
import io.github.cosmicfi.mapsquared.paper.util.concurrent.PaperEntityScheduler;
import io.github.cosmicfi.mapsquared.paper.world.PaperMapWorld;
import io.github.cosmicfi.mapsquared.paper.world.PaperWorldManager;

@DefaultQualifier(NonNull.class)
public final class MapSquaredPaperBootstrap extends JavaPlugin {
    private static final String[] BANNER = {
        "███╗   ███╗ █████╗ ██████╗ ███████╗ ██████╗ ██╗   ██╗ █████╗ ██████╗ ███████╗██████╗",
        "████╗ ████║██╔══██╗██╔══██╗██╔════╝██╔═══██╗██║   ██║██╔══██╗██╔══██╗██╔════╝██╔══██╗",
        "██╔████╔██║███████║██████╔╝███████╗██║   ██║██║   ██║███████║██████╔╝█████╗  ██║  ██║",
        "██║╚██╔╝██║██╔══██║██╔═══╝ ╚════██║██║▄▄ ██║██║   ██║██╔══██║██╔══██╗██╔══╝  ██║  ██║",
        "██║ ╚═╝ ██║██║  ██║██║     ███████║╚██████╔╝╚██████╔╝██║  ██║██║  ██║███████╗██████╔╝",
        "╚═╝     ╚═╝╚═╝  ╚═╝╚═╝     ╚══════╝ ╚══▀▀═╝  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚═════╝"
    };
    private static final String PAPER_DOWNLOADS_URL = "https://papermc.io/downloads";
    private static final String MAPSQUARED_RELEASES_URL = "https://github.com/cosmic-fi/mapsquared/releases";
    private static final String TARGET_MINECRAFT_VERSION = Objects.requireNonNull(
        Objects.requireNonNull(
            MapSquaredJarAccess.manifest(MapSquaredPaperBootstrap.class),
            "Missing mapsquared manifest"
        ).getMainAttributes().getValue("mapsquared-target-minecraft-version"),
        "mapsquared manifest missing 'mapsquared-target-minecraft-version' attribute"
    );

    private @Nullable MapSquaredPaper mapsquaredPaper;

    @Override
    public void onEnable() {
        this.printBanner();
        if (!this.checkCompatibility()) {
            return;
        }
        try {
            final LegacyDataDirectoryMigration.Result migration =
                LegacyDataDirectoryMigration.migrate(this.getDataFolder().toPath());
            if (migration.copiedFiles() > 0) {
                this.getLogger().info(
                    "Imported " + migration.copiedFiles() + " file(s) from a legacy plugin data folder. "
                        + migration.skippedEntries() + " existing or unsupported path(s) were left unchanged; "
                        + "the original folder was kept as a backup."
                );
            }
        } catch (final IOException ex) {
            this.getLogger().log(Level.SEVERE, "Could not safely migrate a legacy plugin data folder; disabling MapSquared.", ex);
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }
        final Injector injector = Guice.createInjector(
            MapSquaredModulesBuilder.forPlatform(MapSquaredPaper.class)
                .mapWorld(PaperMapWorld.class)
                .worldManager(PaperWorldManager.class)
                .entityScheduler(PaperEntityScheduler.class)
                .withModule(new PaperModule(this))
                .build()
        );
        this.mapsquaredPaper = injector.getInstance(MapSquaredPaper.class);
        this.mapsquaredPaper.init();
    }

    private void printBanner() {
        this.getLogger().info("  " + this.getName() + " v" + this.getPluginMeta().getVersion());
        for (final String line : BANNER) {
            this.getLogger().info(line);
        }
        this.getLogger().info("  By cosmic-fi | Live Minecraft map viewer | v" + this.getPluginMeta().getVersion());
    }

    @Override
    public void onDisable() {
        if (this.mapsquaredPaper != null) {
            this.mapsquaredPaper.onDisable();
        }
    }

    private static String getMinecraftVersion() {
        String name = Bukkit.getMinecraftVersion();
        name = name.replace(" Pre-Release ", "-pre");
        name = name.replace(" Release Candidate ", "-rc");
        return name;
    }

    private boolean checkCompatibility() {
        try {
            Class.forName("com.destroystokyo.paper.PaperConfig");
        } catch (final ClassNotFoundException ex) {
            return this.incompatible("mapsquared requires a Paper-based server to run. Get Paper from " + PAPER_DOWNLOADS_URL);
        }
        final boolean mojangMapped = mojangMapped();
        if (!mappingsMatch()) {
            return this.incompatible(
                "This mapsquared jar is built using " + (mojangMapped ? "reobfuscated" : "Mojang") + " mappings,",
                "but the current server runtime is " + (mojangMapped ? "Mojang-mapped" : "reobfuscated") + ".",
                "Cannot proceed to load mapsquared with mappings mismatch."
            );
        }
        if (!getMinecraftVersion().equals(TARGET_MINECRAFT_VERSION)) {
            if (mojangMapped) {
                // When we have proper mappings, we may be able to load on a newer version than we compiled for
                // if Minecraft's code didn't change in a way that breaks mapsquared. Still print a warning.
                this.logIncompatibilityMessage(
                    Level.WARNING,
                    "This mapsquared jar is built for Minecraft " + TARGET_MINECRAFT_VERSION + ".",
                    "It will attempt to load even though the current Minecraft version is " + getMinecraftVersion(),
                    "as the environment is Mojang-mapped. This may or may not work, prefer running",
                    "the correct MapSquared version for your server. Check for newer or older releases",
                    "which are intended for your Minecraft version at " + MAPSQUARED_RELEASES_URL + ".",
                    "Keep in mind only the latest release of MapSquared running on the intended Minecraft",
                    "version is officially supported."
                );
                return true;
            }
            return this.incompatible(
                "This mapsquared jar is built for Minecraft " + TARGET_MINECRAFT_VERSION + ".",
                "It cannot run in the current environment (Minecraft " + getMinecraftVersion() + ").",
                "Check for newer or older releases which are compatible with your Minecraft version",
                "at " + MAPSQUARED_RELEASES_URL + ". Keep in mind only the latest release",
                "of MapSquared is officially supported."
            );
        }
        return true;
    }

    private boolean incompatible(final String... messages) {
        this.logIncompatibilityMessage(Level.SEVERE, messages);
        this.getServer().getPluginManager().disablePlugin(this);
        return false;
    }

    private void logIncompatibilityMessage(final Level level, final String... messages) {
        final StringBuilder builder = new StringBuilder("\n**********************************************\n");
        for (final String msg : messages) {
            builder.append("** ").append(msg).append("\n");
        }
        builder.append("**********************************************\n");
        this.getLogger().log(level, builder.toString());
    }

    private static boolean mappingsMatch() {
        try {
            return ServerPlayer.class.getSimpleName() != null;
        } catch (final NoClassDefFoundError err) {
            return false;
        }
    }

    private static boolean mojangMapped() {
        try {
            Class.forName("net.minecraft.server.level.ServerPlayer");
            return true;
        } catch (final ClassNotFoundException ex) {
            return false;
        }
    }
}
