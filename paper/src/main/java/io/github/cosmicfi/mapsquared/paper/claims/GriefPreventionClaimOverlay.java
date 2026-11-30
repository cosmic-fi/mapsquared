package io.github.cosmicfi.mapsquared.paper.claims;

import io.github.cosmicfi.mapsquared.api.BukkitAdapter;
import io.github.cosmicfi.mapsquared.api.Key;
import io.github.cosmicfi.mapsquared.api.LayerProvider;
import io.github.cosmicfi.mapsquared.api.MapSquared;
import io.github.cosmicfi.mapsquared.api.MapWorld;
import io.github.cosmicfi.mapsquared.api.Point;
import io.github.cosmicfi.mapsquared.api.SimpleLayerProvider;
import io.github.cosmicfi.mapsquared.api.marker.Marker;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.ryanhamshire.GriefPrevention.Claim;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

public final class GriefPreventionClaimOverlay implements ClaimOverlayIntegration {
    private static final Key LAYER_KEY = Key.of("mapsquared-griefprevention-claims");

    private final MapSquared mapsquared;
    private final Map<String, SimpleLayerProvider> layers = new HashMap<>();

    private GriefPreventionClaimOverlay(final MapSquared mapsquared) {
        this.mapsquared = mapsquared;
    }

    public static ClaimOverlayIntegration create(final JavaPlugin plugin, final MapSquared mapsquared) {
        return new GriefPreventionClaimOverlay(mapsquared);
    }

    @Override
    public void refresh() {
        for (final MapWorld mapWorld : this.mapsquared.mapWorlds()) {
            final World world = BukkitAdapter.bukkitWorld(mapWorld);
            final SimpleLayerProvider layer = this.layerFor(mapWorld);
            layer.clearMarkers();

            final var claims = GriefPrevention.instance.dataStore.getClaims().stream()
                .filter(claim -> world.equals(claim.getLesserBoundaryCorner().getWorld()))
                .sorted(Comparator
                    .comparingInt((Claim claim) -> claim.getLesserBoundaryCorner().getBlockX())
                    .thenComparingInt(claim -> claim.getLesserBoundaryCorner().getBlockZ())
                    .thenComparing(claim -> String.valueOf(claim.getOwnerID())))
                .toList();

            int index = 0;
            for (final Claim claim : claims) {
                final Location min = claim.getLesserBoundaryCorner();
                final Location max = claim.getGreaterBoundaryCorner();
                final String owner = claim.getOwnerName();
                final String label = owner == null || owner.isBlank() ? "Administrative claim" : owner;
                final String popup = this.claimDetails(claim, label);
                layer.addMarker(
                    Key.of("claim-" + index++),
                    Marker.rectangle(
                        Point.point(min.getBlockX(), min.getBlockZ()),
                        Point.point(max.getBlockX(), max.getBlockZ())
                    ).markerOptions(ClaimOverlaySupport.options(new Color(75, 160, 230), "Claim: " + label, popup))
                );
            }
        }
    }

    private String claimDetails(final Claim claim, final String owner) {
        final ArrayList<String> builders = new ArrayList<>();
        final ArrayList<String> containers = new ArrayList<>();
        final ArrayList<String> accessors = new ArrayList<>();
        final ArrayList<String> managers = new ArrayList<>();
        claim.getPermissions(builders, containers, accessors, managers);

        return "<div class=\"mapsquared-claim-details\">"
            + "<div class=\"mapsquared-claim-title\">Claim Details</div>"
            + this.permissionRow("Claim Owner", List.of(owner))
            + this.permissionRow("Permission Trust", managers)
            + this.permissionRow("Trust", builders)
            + this.permissionRow("Container Trust", containers)
            + this.permissionRow("Access Trust", accessors)
            + "</div>";
    }

    private String permissionRow(final String title, final List<String> entries) {
        final String values = entries.stream()
            .map(this::permissionName)
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .map(ClaimOverlaySupport::escapeHtml)
            .reduce((first, second) -> first + ", " + second)
            .orElse("None");
        return "<div class=\"mapsquared-claim-row\"><strong>"
            + ClaimOverlaySupport.escapeHtml(title)
            + "</strong><span>" + values + "</span></div>";
    }

    private String permissionName(final String entry) {
        try {
            final String name = Bukkit.getOfflinePlayer(UUID.fromString(entry)).getName();
            return name == null || name.isBlank() ? entry : name;
        } catch (final IllegalArgumentException ignored) {
            return entry;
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
                throw new IllegalStateException("GriefPrevention overlay key is registered by a different layer provider");
            }
            layer = simpleLayer;
        } else {
            layer = SimpleLayerProvider.builder("Claims")
                .defaultHidden(true)
                .showControls(true)
                .layerPriority(81)
                .zIndex(81)
                .build();
            mapWorld.layerRegistry().register(LAYER_KEY, layer);
        }
        this.layers.put(worldId, layer);
        return layer;
    }
}
