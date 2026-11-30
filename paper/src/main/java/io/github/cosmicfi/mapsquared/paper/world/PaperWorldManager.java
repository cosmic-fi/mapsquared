package io.github.cosmicfi.mapsquared.paper.world;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.World;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.MapSquaredDirectories;
import io.github.cosmicfi.mapsquared.common.config.ConfigManager;
import io.github.cosmicfi.mapsquared.common.server.ServerAccess;
import io.github.cosmicfi.mapsquared.common.world.MapWorldInternal;
import io.github.cosmicfi.mapsquared.common.world.WorldManagerImpl;
import io.github.cosmicfi.mapsquared.paper.config.WorldNameToKeyMigration;
import io.github.cosmicfi.mapsquared.paper.util.CraftBukkitHelper;

@DefaultQualifier(NonNull.class)
@Singleton
public final class PaperWorldManager extends WorldManagerImpl {
    private final MapSquaredDirectories directories;

    @Inject
    private PaperWorldManager(
        final MapWorldInternal.Factory factory,
        final ServerAccess serverAccess,
        final MapSquaredDirectories directories,
        final ConfigManager configManager
    ) {
        super(factory, serverAccess, configManager);
        this.directories = directories;
    }

    @Override
    public void initWorld(final ServerLevel level) {
        WorldNameToKeyMigration.tryMoveDirectories(this.directories, level);
        super.initWorld(level);
    }

    public Optional<MapWorldInternal> getWorldIfEnabled(final World world) {
        return this.getWorldIfEnabled(CraftBukkitHelper.serverLevel(world));
    }
}
