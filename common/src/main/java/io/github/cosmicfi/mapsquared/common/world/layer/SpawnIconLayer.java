package io.github.cosmicfi.mapsquared.common.world.layer;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.api.Key;
import io.github.cosmicfi.mapsquared.api.LayerProvider;
import io.github.cosmicfi.mapsquared.api.marker.Marker;
import io.github.cosmicfi.mapsquared.api.marker.MarkerOptions;
import io.github.cosmicfi.mapsquared.common.config.Messages;
import io.github.cosmicfi.mapsquared.common.config.WorldConfig;
import io.github.cosmicfi.mapsquared.common.world.MapWorldInternal;

import static io.github.cosmicfi.mapsquared.api.Point.point;

@DefaultQualifier(NonNull.class)
public final class SpawnIconLayer implements LayerProvider {
    public static final Key KEY = Key.of("mapsquared-spawn_icon");

    private final String label;
    private final boolean showControls;
    private final boolean defaultHidden;
    private final int layerPriority;
    private final int zIndex;
    private final MapWorldInternal world;
    private final MarkerOptions options;

    public SpawnIconLayer(final MapWorldInternal world) {
        this.world = world;
        final WorldConfig config = world.config();
        this.label = Messages.UI_SPAWN_MARKER_ICON_LABEL;
        this.showControls = config.SPAWN_MARKER_ICON_SHOW_CONTROLS;
        this.defaultHidden = config.SPAWN_MARKER_ICON_DEFAULT_HIDDEN;
        this.layerPriority = config.SPAWN_MARKER_ICON_LAYER_PRIORITY;
        this.zIndex = config.SPAWN_MARKER_ICON_Z_INDEX;
        this.options = MarkerOptions.builder().hoverTooltip(this.label).build();
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    @Override
    public boolean showControls() {
        return this.showControls;
    }

    @Override
    public boolean defaultHidden() {
        return this.defaultHidden;
    }

    @Override
    public int layerPriority() {
        return this.layerPriority;
    }

    @Override
    public int zIndex() {
        return this.zIndex;
    }

    @Override
    public Collection<Marker> getMarkers() {
        final @Nullable BlockPos spawn = this.world.getSpawnPos();
        if (spawn != null) {
            return List.of(
                Marker.icon(point(spawn.getX(), spawn.getZ()), KEY, 32)
                    .markerOptions(this.options)
            );
        }
        return List.of();
    }
}
