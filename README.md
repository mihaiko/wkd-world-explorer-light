# WKD World Explorer Light

A client-side Minecraft mod that opens [WKD World Explorer](https://wkd.gg/minecraft/world-explorer/) in your browser at your current world, seed, dimension, coordinates, and facing direction.

![In-game confirmation dialog](https://cdn.modrinth.com/data/o3AUAQBp/images/0095b2d5010b528ceae4f182858e4bb5462fd4f3.png)

## Usage

Press `,` (Comma, rebindable in Controls) while in a world to open World Explorer. Hold `Shift` while pressing the keybind to copy the link to your clipboard instead.

By default, a confirmation dialog is shown before opening your browser. You can switch to direct open from the dialog checkbox or in the mod's settings screen (available via Mod Menu on Fabric, Mods -> Config on NeoForge/Forge, or `/wkd config`).

## Screenshots

Standing in-game, pressing `,`, and clicking **Open in Browser** opens the exact same spot in World Explorer's 3D view or 2D map:

![In-game Minecraft view](https://cdn.modrinth.com/data/o3AUAQBp/images/2425fa23ff27c28adf39c72b28f60a8ad035b4b4.jpeg)

![World Explorer 3D view in browser](https://cdn.modrinth.com/data/o3AUAQBp/images/04b6d9c8d51fcdea4f39c5510109bf4681f1a22b.jpeg)

![World Explorer 2D map in browser](https://cdn.modrinth.com/data/o3AUAQBp/images/b3ab0e01fb5547510b91285d59940d068bcf226d.png)

### Commands

Both `/wkd` and `/worldexplorer` work client-side:

| Command | Action |
| --- | --- |
| `/wkd` or `/wkd open` | Open World Explorer |
| `/wkd copy` | Copy the World Explorer URL to clipboard |
| `/wkd 2d` / `/wkd 3d` | Open in 2D or 3D mode for this launch |
| `/wkd seed <seed> [default\|large-biomes]` | Save a seed for the current server |
| `/wkd seed clear` | Remove the saved seed for the current server |
| `/wkd config` | Open the settings screen |

### Multiplayer Seeds & Optional Server Install

In singleplayer, the mod reads the world seed and Large Biomes setting directly.

On multiplayer servers, Minecraft clients don't receive the world seed from vanilla servers. The mod resolves it in order:

1. A seed you entered or saved for that world (`config/wkd-world-explorer-light.json`).
2. An optional server-side sync packet if the server also has the mod installed and enabled it.
3. Trying `/seed` automatically once per session (can be turned off in settings).
4. Prompting you to enter the seed manually, retry `/seed`, or open World Explorer without the server's seed.

Saved seeds are kept per world, so the worlds of a server network don't get mixed up. From Minecraft 26.4 on, servers no longer send what the mod needs to tell worlds apart, so on a network it shows you the saved seed and asks if it's the right one.

If you install this JAR on a dedicated server, seed sharing is **off by default**. To enable it, set `shareSeed` to `true` in `config/wkd-world-explorer-light-server.json`:

```json
{
  "shareSeed": true,
  "opOnly": false
}
```

## Supported Versions

Pick the file by its name (first column). The other columns show which Minecraft versions it runs on with each loader.

| File | Fabric | NeoForge | Forge |
| --- | --- | --- | --- |
| 1.16.1 | 1.16.1 | - | - |
| 1.16.5 | 1.16.2 - 1.16.5 | - | 1.16.5 |
| 1.17.1 | 1.17 - 1.17.1 | - | 1.17.1 |
| 1.18.2 | 1.18.2 | - | 1.18.2 |
| 1.19 | 1.19 | - | - |
| 1.19.2 | 1.19.1 - 1.19.2 | - | 1.19.2 |
| 1.19.3 | 1.19.3 | - | - |
| 1.19.4 | 1.19.4 | - | 1.19.4 |
| 1.20.1 | 1.20 - 1.20.1 | - | 1.20.1 |
| 1.20.4 | 1.20.3 - 1.20.4 | 1.20.4 | 1.20.4 |
| 1.20.6 | 1.20.5 - 1.20.6 | 1.20.6 | - |
| 1.21.1 | 1.21 - 1.21.1 | 1.21.1 | 1.21.1 |
| 1.21.4 | 1.21.4 | 1.21.4 | 1.21.4 |
| 1.21.5 | 1.21.5 | 1.21.5 | - |
| 1.21.8 | 1.21.6 - 1.21.8 | 1.21.6 - 1.21.8 | - |
| 1.21.10 | 1.21.9 - 1.21.10 | 1.21.9 - 1.21.10 | - |
| 1.21.11 | 1.21.11 | 1.21.11 | - |
| 26.1.2 | 26.1 - 26.1.2 | 26.1 - 26.1.2 | - |
| 26.2 | 26.2 | 26.2 | - |
| 26.3 | 26.3 | 26.3 | - |
| 26.4.1 | 26.4 - 26.4.1 | 26.4 - 26.4.1 | - |

The map can't match worlds made another way: Superflat, Amplified, Single Biome, and worlds shaped by mods or datapacks. The mod tells you when it notices one.

Fabric builds require [Fabric API](https://modrinth.com/mod/fabric-api). Mod Menu is optional. NeoForge and Forge builds have no required dependencies.

## Privacy

The mod sends nothing by itself. The link it opens holds the seed and your position, because World Explorer needs them, and a fixed tag (`utm_source=wkd-mod`) that lets wkd.gg count visits from the mod.

## Building

Requires JDK 25 to run Gradle (older JDK toolchains are provisioned automatically).

```bash
./gradlew :core:test
./gradlew chiseledBuild
```

Built JARs are collected in `build/libs/`.

## License

MIT. See [LICENSE](LICENSE).
