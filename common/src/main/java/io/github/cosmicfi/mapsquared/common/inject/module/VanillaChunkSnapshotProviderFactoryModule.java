package io.github.cosmicfi.mapsquared.common.inject.module;

import com.google.inject.AbstractModule;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.chunksnapshot.ChunkSnapshotProviderFactory;
import io.github.cosmicfi.mapsquared.common.chunksnapshot.VanillaChunkSnapshotProviderFactory;

@DefaultQualifier(NonNull.class)
public final class VanillaChunkSnapshotProviderFactoryModule extends AbstractModule {
    @Override
    protected void configure() {
        this.bind(ChunkSnapshotProviderFactory.class)
            .to(VanillaChunkSnapshotProviderFactory.class);
    }
}
