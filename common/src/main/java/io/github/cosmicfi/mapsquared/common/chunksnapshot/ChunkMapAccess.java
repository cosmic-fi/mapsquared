package io.github.cosmicfi.mapsquared.common.chunksnapshot;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.world.level.ChunkPos;

public interface ChunkMapAccess {
    ChunkHolder mapsquared$getVisibleChunkIfPresent(long pos);

    CompletableFuture<Optional<CompoundTag>> mapsquared$readChunk(ChunkPos pos);

    Long2ObjectLinkedOpenHashMap<ChunkHolder> mapsquared$pendingUnloads();

    CompoundTag mapsquared$upgradeChunkTag(CompoundTag compoundTag);
}
