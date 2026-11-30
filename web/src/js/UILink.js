class UILink {
    /**
     * @param {Settings_UI_Link} json
     * @param {boolean} show
     */
    constructor(json, show) {
        this.enabled = json.enabled;
        this.showLinkButton = show;
    }
}

export { UILink };
