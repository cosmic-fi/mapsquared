import { S } from "./MapSquared.js";
import L from "leaflet";
import { MapSquaredTileLayer } from "./MapSquaredTileLayer.js";
/** @import { TileChanges } from "./types.ts" */

class LayerControl {
    /** @type {L.LayerGroup} */
    playersLayer;
    /** @type {L.TileLayer} */
    tileLayer;
    /** @type {L.Layer} */
    ignoreLayer;
    /** @type {Map<string, {id: string, name: string, layer: L.Layer, visible: boolean}>} */
    overlays;

    init() {
        this.playersLayer = new L.LayerGroup();
        this.playersLayer.id = "players_layer";
        this.overlays = new Map();
    }
    /**
     * @param name {string}
     * @param layer {L.Layer}
     * @param hide {boolean}
     */
    addOverlay(name, layer, hide) {
        const hidden = this.shouldHide(layer, hide);
        this.overlays.set(layer.id, { id: layer.id, name, layer, visible: !hidden });
        if (!hidden) {
            layer.addTo(S.map);
        }
        S.sidebar?.updatePlayerCount();
    }
    /**
     * @param layer {L.Layer}
     */
    removeOverlay(layer) {
        this.ignoreLayer = layer;
        this.overlays.delete(layer.id);
        layer.remove();
        this.ignoreLayer = null;
        S.sidebar?.updatePlayerCount();
    }
    /**
     * @returns {{id: string, name: string, visible: boolean}[]}
     */
    getOverlays() {
        return Array.from(this.overlays.values())
            .sort((a, b) => (a.layer.order ?? 0) - (b.layer.order ?? 0))
            .map(({ id, name, visible }) => ({ id, name, visible }));
    }
    /**
     * @param {string} id
     * @param {boolean} visible
     */
    setLayerVisible(id, visible) {
        const overlay = this.overlays.get(id);
        if (overlay == null || overlay.visible === visible) {
            return;
        }
        overlay.visible = visible;
        window.localStorage.setItem(`hide_${id}`, String(!visible));
        if (visible) {
            overlay.layer.addTo(S.map);
        } else {
            overlay.layer.remove();
        }
        S.sidebar?.updatePlayerCount();
    }
    /**
     * @param layer {L.Layer}
     * @param def {boolean}
     * @returns {boolean}
     */
    shouldHide(layer, def) {
        const value = window.localStorage.getItem(`hide_${layer.id}`);
        return value == null ? def : value === "true";
    }
    /**
     * @param layer {L.Layer}
     */
    hideLayer(layer) {
        if (layer !== this.ignoreLayer) {
            window.localStorage.setItem(`hide_${layer.id}`, "true");
            const overlay = this.overlays.get(layer.id);
            if (overlay != null) {
                overlay.visible = false;
                S.sidebar?.updatePlayerCount();
            }
        }
    }
    /**
     * @param layer {L.Layer}
     */
    showLayer(layer) {
        if (layer !== this.ignoreLayer) {
            window.localStorage.setItem(`hide_${layer.id}`, "false");
            const overlay = this.overlays.get(layer.id);
            if (overlay != null) {
                overlay.visible = true;
                S.sidebar?.updatePlayerCount();
            }
        }
    }
    /**
     * @param world {World}
     * @param changes {TileChanges | null}
     * @returns {L.TileLayer}
     */
    setupTileLayer(world, changes) {
        // setup the map tile layer
        if (this.tileLayer != null) {
            S.map.removeLayer(this.tileLayer);
        }
        this.tileLayer = this.createTileLayer(world, changes);

        this.playersLayer.order = world.player_tracker.priority;
        this.playersLayer.setZIndex(world.player_tracker.z_index);

        this.removeOverlay(this.playersLayer);
        if (world.player_tracker.show_controls) {
            this.addOverlay(world.player_tracker.label, this.playersLayer, world.player_tracker.default_hidden);
        }
        return this.tileLayer;
    }
    /**
     * @param world {World}
     * @param changes {TileChanges | null}
     * @returns {L.TileLayer}
     */
    createTileLayer(world, changes) {
        return new MapSquaredTileLayer({
            url: `tiles/${world.name}/{z}/{x}_{y}.png`,
            changes,
            revalidate: !S.staticMode,
            leafletOptions: {
                tileSize: 512,
                minNativeZoom: 0,
                maxNativeZoom: world.zoom.max,
                errorTileUrl: "images/clear.png",
            },
        }).addTo(S.map);
    }
}

export { LayerControl };
