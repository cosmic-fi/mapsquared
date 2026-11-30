package io.github.cosmicfi.mapsquared.common.chunksnapshot;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import net.minecraft.server.level.ServerLevel;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.MapSquaredPlatform;

@DefaultQualifier(NonNull.class)
@Singleton
public final class VanillaChunkSnapshotProviderFactory implements ChunkSnapshotProviderFactory {
    private final MapSquaredPlatform platform;

    @Inject
    private VanillaChunkSnapshotProviderFactory(final MapSquaredPlatform platform) {
        this.platform = platform;
    }

    @Override
    public ChunkSnapshotProvider createChunkSnapshotProvider(final ServerLevel level) {
        return new VanillaChunkSnapshotProvider(level, this.platform.hasMod("moonrise"), SectionDecoder.create(level));
    }
}
