package io.github.cosmicfi.mapsquared.paper.inject.module;

import com.google.inject.AbstractModule;
import io.papermc.paper.text.PaperComponents;
import java.nio.file.Path;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import org.bukkit.Server;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.chunksnapshot.ChunkSnapshotProviderFactory;
import io.github.cosmicfi.mapsquared.common.command.PlatformCommands;
import io.github.cosmicfi.mapsquared.common.inject.annotation.DataDirectory;
import io.github.cosmicfi.mapsquared.common.player.AbstractPlayerManager;
import io.github.cosmicfi.mapsquared.common.render.RegionFileDirectoryResolver;
import io.github.cosmicfi.mapsquared.common.server.ServerAccess;
import io.github.cosmicfi.mapsquared.paper.chunksnapshot.PaperChunkSnapshotProviderFactory;
import io.github.cosmicfi.mapsquared.paper.command.PaperCommands;
import io.github.cosmicfi.mapsquared.paper.player.PaperPlayerManager;
import io.github.cosmicfi.mapsquared.paper.render.PaperRegionFileDirectoryResolver;
import io.github.cosmicfi.mapsquared.paper.server.PaperServerAccess;

@DefaultQualifier(NonNull.class)
public final class PaperModule extends AbstractModule {
    private final JavaPlugin plugin;

    public PaperModule(final JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    protected void configure() {
        this.bind(JavaPlugin.class)
            .toInstance(this.plugin);

        this.bind(Server.class)
            .toInstance(this.plugin.getServer());

        this.bind(ServerAccess.class)
            .to(PaperServerAccess.class);

        this.bind(Path.class)
            .annotatedWith(DataDirectory.class)
            .toInstance(this.plugin.getDataFolder().toPath());

        this.bind(RegionFileDirectoryResolver.class)
            .to(PaperRegionFileDirectoryResolver.class);

        this.bind(PlatformCommands.class)
            .to(PaperCommands.class);

        this.bind(ChunkSnapshotProviderFactory.class)
            .to(PaperChunkSnapshotProviderFactory.class);

        this.bind(AbstractPlayerManager.class)
            .to(PaperPlayerManager.class);

        this.bind(ComponentFlattener.class)
            .toInstance(PaperComponents.flattener());
    }
}
