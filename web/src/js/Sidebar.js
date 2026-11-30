import { mount, unmount } from "svelte";
import App from "../ui/App.svelte";
import { S } from "./MapSquared.js";

class Sidebar {
    /** @type {boolean} */
    showSidebar;
    /** @type {{refresh: () => void, setCoordinates: (text: string) => void, show: (value: boolean) => void}} */
    ui;
    /**
     * @param {Settings_UI_Sidebar} json
     * @param {boolean} show
     */
    constructor(json, show) {
        this.showSidebar = show;

        const target = document.getElementById("ui-root");
        if (target == null) {
            throw new Error("Missing Svelte UI mount point");
        }

        this.ui = mount(App, {
            target,
            props: {
                api: {
                    sidebarEnabled: show,
                    title: S.title,
                    initialOpen: show && json.pinned === "pinned",
                    initialPinned: json.pinned === "pinned",
                    showPin: json.pinned !== "hide",
                    worldListLabel: json.world_list_label,
                    playerListLabel: json.player_list_label,
                    showControls: S.showControls,
                    showCoordinates: S.coordinates.showCoordinates,
                    coordinatesEnabled: S.coordinates.enabled,
                    coordinatesText: S.coordinates.text,
                    showLinkButton: S.uiLink.showLinkButton,
                    linkEnabled: S.uiLink.enabled,
                    getWorlds: () => Array.from(S.worldList.worlds.values()),
                    getPlayers: () =>
                        Array.from(S.playerList.players.values()).sort((a, b) =>
                            a.displayName.localeCompare(b.displayName),
                        ),
                    getLayers: () => S.layerControl.getOverlays(),
                    getCurrentWorld: () => S.worldList.curWorld,
                    getPlayerLimit: () => (S.playerList.jsonCache == null ? 0 : (S.playerList.jsonCache.max ?? "???")),
                    getFollowingPlayer: () => S.playerList.following,
                    getViewUrl: () => S.getUrlFromView(),
                    selectWorld: (name) => {
                        const world = S.worldList.worlds.get(name);
                        if (world == null) {
                            return;
                        }
                        if (S.worldList.curWorld?.name === name) {
                            S.centerOn(world.spawn.x, world.spawn.z, world.zoom.def);
                            return;
                        }
                        S.playerList.followPlayerMarker(null);
                        S.playerList.clearPlayerMarkers();
                        S.worldList.loadWorld(name, (world) => {
                            S.centerOn(world.spawn.x, world.spawn.z, world.zoom.def);
                        });
                    },
                    selectPlayer: (uuid) => {
                        if (S.playerList.showPlayer(uuid)) {
                            S.playerList.followPlayerMarker(uuid);
                        }
                    },
                    setLayerVisible: (id, visible) => S.layerControl.setLayerVisible(id, visible),
                    zoomIn: () => S.map.zoomIn(),
                    zoomOut: () => S.map.zoomOut(),
                },
            },
        });
    }

    updatePlayerCount() {
        this.ui.refresh();
    }

    show(show) {
        this.ui.show(show);
    }

    updateCoordinates(text) {
        this.ui.setCoordinates(text);
    }

    remove() {
        void unmount(this.ui);
    }
}

export { Sidebar };
