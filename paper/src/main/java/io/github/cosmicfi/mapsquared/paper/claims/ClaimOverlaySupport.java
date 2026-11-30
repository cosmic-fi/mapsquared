package io.github.cosmicfi.mapsquared.paper.claims;

import io.github.cosmicfi.mapsquared.api.marker.MarkerOptions;
import java.awt.Color;

final class ClaimOverlaySupport {
    private ClaimOverlaySupport() {
    }

    static MarkerOptions options(final Color color, final String tooltip) {
        return MarkerOptions.builder()
            .strokeColor(color)
            .strokeWeight(2)
            .fillColor(color)
            .fillOpacity(0.12)
            .clickTooltip(tooltip)
            .build();
    }

    static MarkerOptions options(final Color color, final String tooltip, final String clickTooltip) {
        return MarkerOptions.builder()
            .strokeColor(color)
            .strokeWeight(2)
            .fillColor(color)
            .fillOpacity(0.12)
            .clickTooltip(clickTooltip)
            .build();
    }

    static String escapeHtml(final String value) {
        return value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}
