package io.github.cosmicfi.mapsquared.common.world;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.api.WorldIdentifier;

@DefaultQualifier(NonNull.class)
public interface WorldManager {
    Collection<MapWorldInternal> worlds();

    Optional<MapWorldInternal> getWorldIfEnabled(WorldIdentifier worldIdentifier);

    Optional<MapWorldInternal> getWorldIfEnabled(ServerLevel level);
}
