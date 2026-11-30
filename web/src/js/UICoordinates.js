import { S } from "./MapSquared.js";

class UICoordinates {
    /**
     * @param {Settings_UI_Coordinates} json
     * @param {boolean} show
     */
    constructor(json, show) {
        this.showCoordinates = show;
        this.enabled = json.enabled;
        this.coords = { x: "---", z: "---" };
        this.html = json.html == null ? "undefined" : json.html;
        this.text = this.html.replace(/{x}/g, "---").replace(/{z}/g, "---");
        S.map.addEventListener("mousemove", (event) => {
            if (S.worldList.curWorld != null) {
                this.update(this.html, S.toPoint(event.latlng));
            }
        });
    }

    /**
     * @param {string} html
     * @param {{x: number, y: number} | null} point
     */
    update(html, point = null) {
        const x = point == null ? "---" : Math.floor(point.x);
        const z = point == null ? "---" : Math.floor(point.y);
        this.coords = { x, z };
        this.text = html.replace(/{x}/g, x).replace(/{z}/g, z);
        S.sidebar?.updateCoordinates(this.text);
    }
}

export { UICoordinates };
