<img width="1932" height="628" alt="banner" src="https://github.com/user-attachments/assets/ec4a23b2-ec65-47cc-bc34-78d735af4cc6" />

[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)
[![Build](https://img.shields.io/github/actions/workflow/status/cosmic-fi/mapsquared/build.yml?branch=main)](https://github.com/cosmic-fi/mapsquared/actions)

MapSquared is a live, browser-based world map for Minecraft servers. It renders a clear top-down map and displays live player locations, making it easier for players and server staff to explore the world.

## Features

- Live maps for server worlds, including the Overworld, Nether, and End.
- Player markers show direction and player details.
- Optional WorldGuard region and GriefPrevention claim overlays.
- Claim popups can display the owner and permission, build, container, and access trust.
- Configurable web-map title and six built-in themes: `minecraft`, `ocean`, `ember`, `midnight`, `lavender`, and `cherry`.
- Paper and Folia support.

## Supported Minecraft versions

Release builds target Paper and Folia 26.1.2, 26.2, and 26.3. Each version is built against its matching Paper bundle and requires Java 25 or later.

## Install

1. Download the MapSquared plugin jar from the [GitHub Releases](https://github.com/cosmic-fi/mapsquared/releases) page.
2. Stop your server and place the jar in the server's `plugins` directory.
3. Start the server. MapSquared creates its data in `plugins/MapSquared`.
4. Open the map using the web address configured in `config.yml` (by default, `http://localhost:8080`).

WorldGuard and GriefPrevention are optional. When installed, their map layers are available in the map's layer controls and are hidden by default.

## Upgrade from Squaremap

Stop the server and remove the Squaremap plugin jar before installing MapSquared. On startup, MapSquared imports files from the legacy `plugins/squaremap` data folder into `plugins/MapSquared`. It also recognizes the lowercase `plugins/mapsquared` folder from earlier MapSquared builds on case-sensitive filesystems. Existing MapSquared files take precedence, and source folders are left in place as backups.

## Configuration

MapSquared writes its configuration to `plugins/MapSquared/config.yml`. For example, customize the map title and theme with:

```yaml
settings:
  ui:
    title: "My Server"
    theme: "cherry"
```

The title is shown in the map header and browser tab; the current world name is appended to the browser-tab title. Theme presets are `minecraft`, `ocean`, `ember`, `midnight`, `lavender`, and `cherry`.

## Commands

The default command is `/mapsquared`, with `/map` as an alias. The main label and aliases can be changed under `settings.commands` in `config.yml`.

| Command | Description | Permission |
| --- | --- | --- |
| `/mapsquared help [query]` | Show available commands or help for a command. | `mapsquared.command.help` |
| `/mapsquared reload` | Reload the plugin and its configuration. | `mapsquared.command.reload` |
| `/mapsquared link` | Get a link to the map; players get a link for their current location. | `mapsquared.command.link` |
| `/mapsquared fullrender [world]` | Start a full render for a map world. | `mapsquared.command.fullrender` |
| `/mapsquared radiusrender <world> <radius> [center]` | Render a radius around the given center (defaults to `0,0`). | `mapsquared.command.radiusrender` |
| `/mapsquared pauserender [world]` | Pause or resume rendering for a map world. | `mapsquared.command.pauserender` |
| `/mapsquared cancelrender [world]` | Cancel the current render for a map world. | `mapsquared.command.cancelrender` |
| `/mapsquared resetmap <world>` | Clear the map tiles for a world. Requires confirmation. | `mapsquared.command.resetmap` |
| `/mapsquared progresslogging [toggle\|rate <seconds>]` | Show or configure render progress logging. | `mapsquared.command.progresslogging` |
| `/mapsquared hide [player]` | Hide yourself or another player from the map. | `mapsquared.command.hide`; others: `mapsquared.command.hide.others` |
| `/mapsquared show [player]` | Show yourself or another player on the map. | `mapsquared.command.show`; others: `mapsquared.command.show.others` |
| `/mapsquared confirm` | Confirm a pending command, such as a map reset. | None |

When a command requires confirmation, run `/mapsquared confirm` within 15 seconds. Console users must specify a player for `hide` and `show`.
Grant the listed permission nodes to the appropriate users or groups with your permissions plugin.

## Build from source

Requirements:

- JDK 25 or later
- [Bun](https://bun.sh/)

Install the web UI dependencies and build the plugin from the repository root:

```sh
cd web
bun install
cd ..
./gradlew build
```

On Windows, run `gradlew.bat build` instead. The Gradle build compiles the web UI and packages it in the plugin jar.

For frontend development, run the Paper test server with Gradle's `:mapsquared-paper:runServer` task. The development server can use the local Vite frontend with hot reload.

## Credits and license

MapSquared is a fork of [Squaremap](https://github.com/jpenilla/squaremap). We are grateful to the upstream contributors, including copyright holders Jason Penilla and William Blake Galbreath; the original copyright and MIT license notices are retained in [LICENSE](LICENSE).

MapSquared is distributed under the MIT license. The web map uses [Leaflet](https://github.com/Leaflet/Leaflet), which is distributed under the 2-Clause BSD License.

## Links

- [Issues and bug reports](https://github.com/cosmic-fi/mapsquared/issues)
- [Releases](https://github.com/cosmic-fi/mapsquared/releases)
