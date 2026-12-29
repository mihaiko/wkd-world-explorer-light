# Changelog

## 1.0.1

Fixes:

- Fabric 1.19.3 no longer crashes when you press the key, and Fabric 1.19 no longer crashes on servers. Both have their own file now.
- Large Biomes worlds on 1.16.1 to 1.17.1 open the right map.
- 1.17, 1.19, 1.20 and 1.21 open their own map instead of a newer version's.
- `/wkd`, `/wkd 2d`, `/wkd 3d` and `/wkd config` work on versions before 1.21.11.
- The settings screen fits on small screens and at large GUI scales.
- A seed you type on a server is remembered with its world type, and a new `/seed` answer replaces an old saved seed.
- Chat messages that mention seeds are no longer taken for the server's seed.
- Worlds of the same server network keep separate seeds. On 26.4 and later, where the mod can't tell them apart, it asks.
- The seed a server shares works on Fabric 1.19.4 to 1.20.4, and `/wkd seed clear` no longer forgets it.
- Very long number seeds are read the way Minecraft reads them.
- A damaged settings file is kept as a copy instead of being overwritten, and no longer stops the game from starting.
- Forge and NeoForge files are listed only for the versions they run on.

New:

- The mod says so when the map may not match your world (Superflat, Amplified, modded generation).
- Links carry a fixed tag so wkd.gg can count visits from the mod.

## 1.0.0

Initial release of WKD World Explorer Light for Minecraft Java Edition 1.16.1 through 26.4.1 (Fabric, NeoForge, and Forge).

- Added keybind (default `,`) to open [WKD World Explorer](https://wkd.gg/minecraft/world-explorer/) at your current world, seed, dimension, coordinates, and facing direction.
- Added `Shift + keybind` shortcut to copy the link to your clipboard.
- Added 3D (default) and 2D view modes with configurable 2D zoom, 3D camera distance (default 60 blocks), and confirmation dialog or direct open behavior.
- Added automatic singleplayer seed and Large Biomes detection, per-server saved seed storage, optional `/seed` probing, and an in-game prompt when a server's seed is unknown.
- Added client commands `/wkd` and `/worldexplorer` (`open`, `copy`, `2d`, `3d`, `config`, `seed <value> [default|large-biomes]`, `seed clear`).
- Added built-in configuration screen accessible via Mod Menu (Fabric), Mods -> Config (NeoForge/Forge), and `/wkd config`.
- Added optional opt-in server seed sync (`shareSeed` defaults to `false` in `config/wkd-world-explorer-light-server.json`).
