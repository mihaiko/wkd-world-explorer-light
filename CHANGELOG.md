# Changelog

## 1.0.0

Initial release of WKD World Explorer Light for Minecraft Java Edition 1.16.1 through 26.4.1 (Fabric, NeoForge, and Forge).

- Added keybind (default `,`) to open [WKD World Explorer](https://wkd.gg/minecraft/world-explorer/) at your current world, seed, dimension, coordinates, and facing direction.
- Added `Shift + keybind` shortcut to copy the link to your clipboard.
- Added 3D (default) and 2D view modes with configurable 2D zoom, 3D camera distance (default 60 blocks), and confirmation dialog or direct open behavior.
- Added automatic singleplayer seed and Large Biomes detection, per-server saved seed storage, optional `/seed` probing, and an in-game prompt when a server's seed is unknown.
- Added client commands `/wkd` and `/worldexplorer` (`open`, `copy`, `2d`, `3d`, `config`, `seed <value> [default|large-biomes]`, `seed clear`).
- Added built-in configuration screen accessible via Mod Menu (Fabric), Mods -> Config (NeoForge/Forge), and `/wkd config`.
- Added optional opt-in server seed sync (`shareSeed` defaults to `false` in `config/wkd-world-explorer-light-server.json`).
