package io.github.cosmicfi.mapsquared.paper.claims;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector2;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedPolygonalRegion;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import io.github.cosmicfi.mapsquared.api.Key;
import io.github.cosmicfi.mapsquared.api.MapSquared;
import io.github.cosmicfi.mapsquared.api.MapWorld;
import io.github.cosmicfi.mapsquared.api.Point;
import io.github.cosmicfi.mapsquared.api.SimpleLayerProvider;
import io.github.cosmicfi.mapsquared.api.marker.Marker;
import io.github.cosmicfi.mapsquared.api.LayerProvider;
import java.awt.Color;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

public final class WorldGuardClaimOverlay implements ClaimOverlayIntegration {
    private static final Key LAYER_KEY = Key.of("mapsquared-worldguard-regions");

    private final MapSquared mapsquared;
    private final Map<String, SimpleLayerProvider> layers = new HashMap<>();

    private WorldGuardClaimOverlay(final MapSquared mapsquared) {
        this.mapsquared = mapsquared;
    }

    public static ClaimOverlayIntegration create(final JavaPlugin plugin, final MapSquared mapsquared) {
        return new WorldGuardClaimOverlay(mapsquared);
    }

    @Override
    public void refresh() {
        for (final MapWorld mapWorld : this.mapsquared.mapWorlds()) {
            final World world = io.github.cosmicfi.mapsquared.api.BukkitAdapter.bukkitWorld(mapWorld);
            final SimpleLayerProvider layer = this.layerFor(mapWorld);
            layer.clearMarkers();

            final RegionManager manager = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(world));
            if (manager == null) {
                continue;
            }

            final List<ProtectedRegion> regions = manager.getRegions().values().stream()
                .filter(region -> !"__global__".equals(region.getId()))
                .sorted(Comparator.comparing(ProtectedRegion::getId))
                .toList();
            int index = 0;
            for (final ProtectedRegion region : regions) {
                final Marker marker = this.marker(region);
                if (marker != null) {
                    layer.addMarker(Key.of("region-" + index++), marker);
                }
            }
        }
    }

    @Override
    public void close() {
        for (final MapWorld mapWorld : this.mapsquared.mapWorlds()) {
            final SimpleLayerProvider layer = this.layers.get(mapWorld.identifier().asString());
            if (layer != null && mapWorld.layerRegistry().hasEntry(LAYER_KEY) && mapWorld.layerRegistry().get(LAYER_KEY) == layer) {
                mapWorld.layerRegistry().unregister(LAYER_KEY);
            }
        }
        this.layers.clear();
    }

    private SimpleLayerProvider layerFor(final MapWorld mapWorld) {
        final String worldId = mapWorld.identifier().asString();
        final SimpleLayerProvider existing = this.layers.get(worldId);
        if (existing != null) {
            return existing;
        }
        final SimpleLayerProvider layer;
        if (mapWorld.layerRegistry().hasEntry(LAYER_KEY)) {
            final LayerProvider registered = mapWorld.layerRegistry().get(LAYER_KEY);
            if (!(registered instanceof SimpleLayerProvider simpleLayer)) {
                throw new IllegalStateException("WorldGuard overlay key is registered by a different layer provider");
            }
            layer = simpleLayer;
        } else {
            layer = SimpleLayerProvider.builder("Regions")
                .defaultHidden(true)
                .showControls(true)
                .layerPriority(80)
                .zIndex(80)
                .build();
            mapWorld.layerRegistry().register(LAYER_KEY, layer);
        }
        this.layers.put(worldId, layer);
        return layer;
    }

    private Marker marker(final ProtectedRegion region) {
        final String popup = "<div class=\"mapsquared-claim-details\">"
            + "<div class=\"mapsquared-claim-title\">Region Details</div>"
            + "<div class=\"mapsquared-claim-row\"><strong>Region</strong><span>"
            + ClaimOverlaySupport.escapeHtml(region.getId())
            + "</span></div></div>";
        if (region instanceof ProtectedPolygonalRegion polygonal) {
            final List<Point> points = polygonal.getPoints().stream()
                .map(point -> Point.point(point.x(), point.z()))
                .toList();
            if (points.size() < 3) {
                return null;
            }
            return Marker.polygon(points).markerOptions(ClaimOverlaySupport.options(new Color(220, 70, 70), popup));
        }

        final BlockVector3 min = region.getMinimumPoint();
        final BlockVector3 max = region.getMaximumPoint();
        return Marker.rectangle(
            Point.point(min.x(), min.z()),
            Point.point(max.x(), max.z())
        ).markerOptions(ClaimOverlaySupport.options(new Color(220, 70, 70), popup));
    }
}
