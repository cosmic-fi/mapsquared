<script>
    import { onMount, tick } from "svelte";
    import { iconMarkup } from "../js/util/Icons.js";

    let { api } = $props();
    let open = $state(false);
    let pinned = $state(false);
    let infoOpen = $state(false);
    let activeTab = $state("worlds");
    let playerQuery = $state("");
    let layersOpen = $state(false);
    let coordinatesText = $state("");
    let toastMessage = $state("");
    let toastTimer = null;
    let revision = $state(0);

    const worlds = $derived.by(() => {
        revision;
        return api.getWorlds();
    });
    const players = $derived.by(() => {
        revision;
        return api.getPlayers();
    });
    const layers = $derived.by(() => {
        revision;
        return api.getLayers();
    });
    const currentWorld = $derived.by(() => {
        revision;
        return api.getCurrentWorld();
    });
    const selectedPlayer = $derived.by(() => {
        revision;
        return api.getFollowingPlayer();
    });
    const filteredPlayers = $derived(
        players.filter((player) => player.displayName.toLocaleLowerCase().includes(playerQuery.trim().toLocaleLowerCase())),
    );
    const playerLabel = $derived(
        api.playerListLabel.replace(/{cur}/g, players.length).replace(/{max}/g, api.getPlayerLimit()),
    );

    function setOpen(value) {
        const wasOpen = open;
        open = value && api.sidebarEnabled;
        void tick().then(() => {
            if (open && !wasOpen) {
                document.getElementById("sidebar-close")?.focus();
            } else if (!open && wasOpen) {
                document.getElementById("sidebar-toggle")?.focus();
            }
        });
    }

    function handleTabKey(event, index) {
        const nextIndex =
            event.key === "ArrowRight"
                ? (index + 1) % 2
                : event.key === "ArrowLeft"
                  ? (index + 1) % 2
                  : event.key === "Home"
                    ? 0
                    : event.key === "End"
                      ? 1
                      : -1;
        if (nextIndex < 0) {
            return;
        }
        event.preventDefault();
        activeTab = nextIndex === 0 ? "worlds" : "players";
        document.getElementById(nextIndex === 0 ? "worlds-tab" : "players-tab")?.focus();
    }

    function togglePin() {
        pinned = !pinned;
        if (pinned) {
            setOpen(true);
        }
    }

    function openInfo() {
        infoOpen = true;
        void tick().then(() => document.getElementById("about-close")?.focus());
    }

    function closeInfo() {
        infoOpen = false;
        void tick().then(() => document.getElementById("sidebar-info")?.focus());
    }

    async function copyMapLink() {
        const url = api.getViewUrl();
        window.history.replaceState(null, "", url);
        try {
            await navigator.clipboard.writeText(window.location.href);
            showToast("Map link copied");
        } catch (error) {
            console.error("Could not copy the map link", error);
            showToast("Could not copy map link");
        }
    }

    function showToast(message) {
        toastMessage = message;
        window.clearTimeout(toastTimer);
        toastTimer = window.setTimeout(() => {
            toastMessage = "";
        }, 2600);
    }

    export function refresh() {
        revision += 1;
    }

    export function setCoordinates(text) {
        coordinatesText = text;
    }

    export function show(value) {
        setOpen(value);
    }

    onMount(() => {
        open = api.initialOpen;
        pinned = api.initialPinned;
        coordinatesText = api.coordinatesText;
        const onDocumentClick = (event) => {
            if (infoOpen) {
                return;
            }
            const toggleButton = document.getElementById("sidebar-toggle");
            if (
                open &&
                !toggleButton?.contains(event.target) &&
                !document.getElementById("sidebar")?.contains(event.target) &&
                !pinned
            ) {
                setOpen(false);
            }
        };
        const onKeydown = (event) => {
            if (event.key === "Escape" && infoOpen) {
                closeInfo();
            } else if (event.key === "Escape" && open) {
                setOpen(false);
            }
        };
        document.addEventListener("click", onDocumentClick);
        document.addEventListener("keydown", onKeydown);
        return () => {
            document.removeEventListener("click", onDocumentClick);
            document.removeEventListener("keydown", onKeydown);
            window.clearTimeout(toastTimer);
        };
    });
</script>

<div class="map-ui" class:sidebar-open={open}>
<header id="map-header" aria-label="MapSquared">
    <span class="map-brand">
        <img src="favicon.ico" alt="" />
        {api.title || "MapSquared"}
    </span>
    <span class="map-header-divider" aria-hidden="true"></span>
    <span id="current-world" aria-live="polite">{currentWorld?.display_name ?? "World map"}</span>
</header>

{#if api.showControls || (api.linkEnabled && api.showLinkButton)}
    <div class="map-toolbar map-toolbar-layers">
        {#if api.showControls}
            <button
                class="map-control-button"
                type="button"
                aria-label="Toggle map layers"
                aria-expanded={layersOpen}
                onclick={() => (layersOpen = !layersOpen)}
            >
                {@html iconMarkup("layers", 17)}
            </button>
        {/if}
        {#if api.linkEnabled && api.showLinkButton}
            <button
                class="map-control-button map-link-button"
                type="button"
                aria-label="Copy link to this map view"
                onclick={copyMapLink}
            >
                {@html iconMarkup("link", 17)}
            </button>
        {/if}
        {#if api.showControls && layersOpen}
            <div class="map-layer-menu" aria-label="Map layers">
                {#each layers as layer (layer.id)}
                    <label>
                        <input
                            type="checkbox"
                            checked={layer.visible}
                            onchange={(event) => api.setLayerVisible(layer.id, event.currentTarget.checked)}
                        />
                        <span>{layer.name}</span>
                    </label>
                {:else}
                    <p class="map-layer-empty">No map layers available</p>
                {/each}
            </div>
        {/if}
    </div>
{/if}

<div class="map-toolbar map-toolbar-zoom" aria-label="Map zoom controls">
    <button class="map-control-button" type="button" aria-label="Zoom in" onclick={() => api.zoomIn()}>
        {@html iconMarkup("plus", 17)}
    </button>
    <button class="map-control-button" type="button" aria-label="Zoom out" onclick={() => api.zoomOut()}>
        {@html iconMarkup("minus", 17)}
    </button>
</div>

<div id="map-toolbar-bottom">
    {#if api.coordinatesEnabled && api.showCoordinates}
        <div class="map-coordinate-control" aria-live="polite">{@html coordinatesText}</div>
    {/if}
</div>

{#if api.sidebarEnabled}
    <button
        id="sidebar-toggle"
        type="button"
        aria-label={open ? "Map tools open" : "Open map tools"}
        aria-controls="sidebar"
        aria-expanded={open}
        hidden={open}
        onclick={() => setOpen(!open)}
    >
        {@html iconMarkup("panel", 16)}
        <span>Map tools</span>
    </button>
{/if}

<aside
    id="sidebar"
    class:show={open}
    aria-label="Map controls"
>
    <header class="sidebar-header">
        <p class="sidebar-brand">MapSquared</p>
        <div class="sidebar-actions">
            <button
                class="sidebar-icon-button"
                id="sidebar-info"
                type="button"
                aria-label="About MapSquared"
                aria-haspopup="dialog"
                onclick={openInfo}
            >
                {@html iconMarkup("info", 16)}
            </button>
            {#if api.showPin}
                <button
                    class="sidebar-icon-button"
                    type="button"
                    aria-label={pinned ? "Unpin map tools" : "Keep map tools open"}
                    aria-pressed={pinned}
                    onclick={togglePin}
                >
                    {@html iconMarkup(pinned ? "pin" : "pinOff", 16)}
                </button>
            {/if}
            <button
                class="sidebar-icon-button sidebar-close"
                id="sidebar-close"
                type="button"
                aria-label="Close map tools"
                onclick={() => setOpen(false)}
            >
                {@html iconMarkup("close", 16)}
            </button>
        </div>
    </header>

    <div class="sidebar-tabs" role="tablist" aria-label="Map lists">
        <button
            id="worlds-tab"
            class:active={activeTab === "worlds"}
            type="button"
            role="tab"
            aria-controls="worlds"
            aria-selected={activeTab === "worlds"}
            tabindex={activeTab === "worlds" ? 0 : -1}
            onclick={() => (activeTab = "worlds")}
            onkeydown={(event) => handleTabKey(event, 0)}
        >
            <span class="tab-icon">{@html iconMarkup("globe", 16)}</span>
            <span>Worlds</span>
        </button>
        <button
            id="players-tab"
            class:active={activeTab === "players"}
            type="button"
            role="tab"
            aria-controls="players"
            aria-selected={activeTab === "players"}
            tabindex={activeTab === "players" ? 0 : -1}
            onclick={() => (activeTab = "players")}
            onkeydown={(event) => handleTabKey(event, 1)}
        >
            <span class="tab-icon">{@html iconMarkup("players", 16)}</span>
            <span>Players</span>
            <span class="tab-count">{players.length}</span>
        </button>
    </div>

    <div id="worlds" class="sidebar-list" role="tabpanel" aria-labelledby="worlds-tab" hidden={activeTab !== "worlds"}>
        <h2 class="sidebar-section-title">{api.worldListLabel}</h2>
        {#each worlds as world (world.name)}
            <button
                id={world.name}
                type="button"
                aria-current={world.name === currentWorld?.name ? "true" : "false"}
                onclick={() => api.selectWorld(world.name)}
            >
                <span class="world-icon">
                    <img src={`images/icon/${world.icon || (world.type === "nether" ? "nether" : world.type === "the_end" ? "end" : "overworld")}.png`} alt="" />
                </span>
                <span>{world.display_name}</span>
            </button>
        {/each}
    </div>

    <div id="players" class="sidebar-list" role="tabpanel" aria-labelledby="players-tab" hidden={activeTab !== "players"}>
        <h2 class="sidebar-section-title">{playerLabel}</h2>
        <label class="player-search-field">
            {@html iconMarkup("search", 15)}
            <input id="player-search" type="search" placeholder="Filter players" aria-label="Filter players" bind:value={playerQuery} />
        </label>
        {#each filteredPlayers as player (player.uuid)}
            <button
                id={player.uuid}
                class:following={selectedPlayer === player.uuid}
                type="button"
                aria-label={`Show ${player.displayName} on map`}
                aria-pressed={selectedPlayer === player.uuid}
                onclick={() => api.selectPlayer(player.uuid)}
            >
                <img class="head" src={player.getHeadUrl()} alt="" />
                <span>{player.displayName}</span>
                {#if selectedPlayer === player.uuid}
                    <span class="player-selected-indicator" aria-hidden="true">Selected</span>
                {/if}
            </button>
        {:else}
            <p class="players-empty" role="status">{playerQuery.trim() ? "No players match" : "No players online"}</p>
        {/each}
    </div>
</aside>
{#if infoOpen}
    <div
        class="about-backdrop"
        role="presentation"
        onclick={(event) => {
            event.stopPropagation();
            if (event.target === event.currentTarget) {
                closeInfo();
            }
        }}
    >
        <dialog
            open
            class="about-dialog"
            aria-modal="true"
            aria-labelledby="about-title"
            aria-describedby="about-description"
        >
            <header class="about-header">
                <h2 id="about-title">About MapSquared</h2>
                <button
                    class="sidebar-icon-button"
                    id="about-close"
                    type="button"
                    aria-label="Close about dialog"
                    onclick={(event) => {
                        event.stopPropagation();
                        closeInfo();
                    }}
                >
                    {@html iconMarkup("close", 16)}
                </button>
            </header>
            <p id="about-description">
                MapSquared is a live world map for Minecraft servers, showing worlds, player locations, and optional region and claim overlays.
            </p>
            <h3>Credits</h3>
            <p>
                Created and maintained by
                <a href="https://github.com/cosmic-fi" target="_blank" rel="noreferrer">cosmic-fi</a>,
                forked from
                <a href="https://github.com/jpenilla/squaremap" target="_blank" rel="noreferrer">Squaremap</a>
                by Jason Penilla and its contributors. The map uses
                <a href="https://github.com/Leaflet/Leaflet" target="_blank" rel="noreferrer">Leaflet</a>.
            </p>
            <p class="about-license">MapSquared is distributed under the MIT license.</p>
            <a class="about-source-link" href="https://github.com/cosmic-fi/mapsquared" target="_blank" rel="noreferrer">
                {@html iconMarkup("link", 15)}
                <span>View source on GitHub</span>
            </a>
        </dialog>
    </div>
{/if}
{#if toastMessage}
    <div class="map-toast" role="status" aria-live="polite">
        {@html iconMarkup("link", 16)}
        <span>{toastMessage}</span>
    </div>
{/if}
</div>

<style>
    .map-ui {
        --sidebar-width: min(20rem, calc(100vw - 1.5rem));
    }

    .map-toolbar {
        position: fixed;
        z-index: 999;
        display: flex;
        gap: 0.25rem;
    }

    .map-toolbar-layers {
        top: 0.75rem;
        left: 0.75rem;
        flex-direction: column;
    }

    .map-layer-menu {
        position: absolute;
        top: 0;
        left: calc(100% + 0.5rem);
    }

    .map-ui.sidebar-open .map-toolbar-zoom {
        right: calc(var(--sidebar-width) + 1.25rem);
    }

    .map-toolbar-zoom {
        top: auto;
        bottom: 0.75rem;
        right: 0.75rem;
        flex-direction: column;
    }

    .map-control-button {
        display: grid;
        width: 38px;
        height: 38px;
        place-items: center;
        padding: 0;
        border: 2px solid var(--color-border);
        border-radius: var(--radius);
        background: var(--color-surface);
        box-shadow: var(--pixel-edge);
        color: var(--color-text);
        cursor: pointer;
    }

    .map-control-button:hover,
    .map-control-button:focus-visible {
        border-color: var(--color-accent);
        background: var(--color-surface-hover);
    }

    .map-toolbar-layers .map-layer-menu {
        display: grid;
        min-width: 12rem;
        max-height: min(60vh, 24rem);
        gap: 0.25rem;
        padding: 0.5rem;
        overflow: auto;
        border: 2px solid var(--color-border);
        border-radius: var(--radius);
        background: var(--color-surface);
        box-shadow: var(--pixel-edge);
    }

    .map-layer-menu label {
        display: flex;
        min-height: 2rem;
        align-items: center;
        gap: 0.5rem;
        padding: 0.25rem;
        color: var(--color-text);
        font-size: 0.8125rem;
    }

    .map-layer-menu input {
        display: grid;
        width: 18px;
        height: 18px;
        flex: 0 0 auto;
        place-content: center;
        margin: 0;
        appearance: none;
        border: 2px solid var(--color-border);
        border-radius: 0;
        background: var(--color-canvas);
        box-shadow: inset 1px 1px 0 rgba(255, 255, 255, 0.06);
        cursor: pointer;
    }

    .map-layer-menu input::before {
        width: 9px;
        height: 5px;
        border-bottom: 2px solid #fff;
        border-left: 2px solid #fff;
        content: "";
        opacity: 0;
        transform: translateY(-1px) rotate(-45deg);
    }

    .map-layer-menu input:checked {
        border-color: var(--color-accent);
        background: var(--color-accent);
    }

    .map-layer-menu input:checked::before {
        opacity: 1;
    }

    .map-layer-menu input:focus-visible {
        outline: 2px solid var(--color-accent);
        outline-offset: 2px;
    }

    .map-layer-empty {
        margin: 0.25rem;
        color: var(--color-muted);
        font-size: 0.8125rem;
    }

    #sidebar .sidebar-list button:disabled {
        cursor: default;
        opacity: 1;
    }

    #sidebar .sidebar-list button:disabled:hover {
        border-color: transparent;
        background: transparent;
    }

    #map-toolbar-bottom {
        position: fixed;
        z-index: 999;
        right: 0.75rem;
        bottom: 0.75rem;
        left: 0.75rem;
        display: flex;
        align-items: center;
        gap: 0.375rem;
        pointer-events: none;
    }

    .map-coordinate-control,
    .map-link-button {
        pointer-events: auto;
    }

    .map-toast {
        position: fixed;
        z-index: 11000;
        bottom: 1.25rem;
        left: 50%;
        display: flex;
        min-height: 42px;
        align-items: center;
        gap: 0.5rem;
        padding: 0.5rem 0.875rem;
        border: 2px solid var(--color-accent);
        background: var(--color-surface);
        box-shadow: var(--pixel-edge);
        color: var(--color-text);
        font-size: 0.8125rem;
        font-weight: 600;
        transform: translateX(-50%);
    }

    .map-coordinate-control {
        min-height: 38px;
        padding: 0.625rem;
        border: 2px solid var(--color-border);
        border-radius: var(--radius);
        background: var(--color-surface);
        box-shadow: var(--pixel-edge);
        color: var(--color-text);
        font-size: 0.8125rem;
        line-height: 1;
        white-space: nowrap;
    }

    @media (max-width: 600px) {
        .map-ui {
            --sidebar-width: min(20rem, calc(100vw - 4rem));
        }

        .map-toolbar-layers {
            top: 0.5rem;
            left: 0.5rem;
        }

        .map-toolbar-zoom {
            top: auto;
            bottom: 0.5rem;
            right: 0.5rem;
        }

        .map-ui.sidebar-open .map-toolbar-zoom {
            right: calc(var(--sidebar-width) + 1.25rem);
        }

        #map-toolbar-bottom {
            right: 0.5rem;
            bottom: 0.5rem;
            left: 0.5rem;
            flex-wrap: wrap;
        }
    }
</style>
