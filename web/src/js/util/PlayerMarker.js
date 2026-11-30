import L from "leaflet";

function createPlayerMarkerIcon() {
    return L.divIcon({
        html: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 1 22 22 12 17 2 22Z"/></svg>',
        iconSize: [24, 24],
        iconAnchor: [12, 12],
        className: "mapsquared-player-marker",
    });
}

/**
 * @param {L.Marker} marker
 * @param {number | undefined} yaw
 */
function setPlayerMarkerRotation(marker, yaw) {
    /** @type {L.Marker & {setRotationAngle: (angle: number) => L.Marker}} */
    const rotatableMarker = marker;
    rotatableMarker.setRotationAngle((Number.isFinite(yaw) ? yaw : 0) + 180);
}

/**
 * @param {L.Marker} marker
 * @param {L.Tooltip | null} tooltip
 */
function addPlayerMarkerHoverStacking(marker, tooltip = null) {
    let leaveTimer = null;
    let tooltipElement = null;
    let markerElement = null;

    const isHovered = () => markerElement?.matches(":hover") === true ||
        tooltipElement?.matches(":hover") === true;

    const raise = () => {
        if (leaveTimer != null) {
            window.clearTimeout(leaveTimer);
            leaveTimer = null;
        }
        marker.setZIndexOffset(100000);
        marker.bringToFront();
        markerElement = marker.getElement();
        tooltipElement = tooltip?.getElement() ?? tooltipElement;
        if (markerElement != null) {
            markerElement.style.setProperty("z-index", "100001", "important");
            markerElement.style.pointerEvents = "auto";
        }
        if (tooltipElement != null) {
            tooltipElement.style.setProperty("z-index", "100002", "important");
            tooltipElement.style.setProperty("pointer-events", "auto", "important");
        }
    };

    const lower = () => {
        if (leaveTimer != null) {
            window.clearTimeout(leaveTimer);
        }
        leaveTimer = window.setTimeout(() => {
            if (isHovered()) {
                leaveTimer = null;
                return;
            }
            marker.setZIndexOffset(0);
            markerElement?.style.removeProperty("z-index");
            tooltipElement?.style.removeProperty("z-index");
            tooltipElement?.style.removeProperty("pointer-events");
            leaveTimer = null;
        }, 100);
    };

    const connectTooltip = () => {
        tooltipElement = tooltip?.getElement() ?? null;
        if (tooltipElement == null) {
            return;
        }
        tooltipElement.style.setProperty("pointer-events", "auto", "important");
        tooltipElement.addEventListener("mouseenter", raise);
        tooltipElement.addEventListener("mouseleave", lower);
    };

    marker.on("mouseover", raise);
    marker.on("mouseout", lower);

    marker.once("add", () => {
        markerElement = marker.getElement();
        markerElement?.addEventListener("mouseenter", raise);
        markerElement?.addEventListener("mouseleave", lower);
        connectTooltip();
    });

    if (tooltip != null) {
        marker.once("tooltipopen", () => {
            connectTooltip();
        });
        connectTooltip();
    }
}

export { addPlayerMarkerHoverStacking, createPlayerMarkerIcon, setPlayerMarkerRotation };
