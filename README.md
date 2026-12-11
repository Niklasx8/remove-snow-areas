# Remove Snow Areas (by 90cracken)

A lightweight Fabric mod for **Minecraft 26.1.2** that lets you clear snow in selected **3D areas** and permanently prevent snow accumulation and natural mob spawns inside those zones.

## Features
- **3D Protected Zones:** Zones apply strictly between your selected `minY` and `maxY` coordinates (so underground mob farms below your base keep working).
- **Craftable Snow Ward Wand (`remove-snow-areas:snow_wand`):**
  - **Crafting Recipe (vertical):** Campfire (top) + Gold Ingot (middle) + Stick (bottom).
  - **Right-click** a block to set Position 1.
  - **Shift + Right-click** a block to set Position 2, immediately clear all snow layers in the 3D area (`maxY + 1` included for snow sitting on top of the floor), and save the protected zone.
  - **Left-click** a block inside a zone to remove the protection there.
- **Commands (`/snowcontrol` — requires Moderator/OP permissions):**
  - `/snowcontrol pos1` & `/snowcontrol pos2 <name>` – Create a 3D zone at your current position and clear snow.
  - `/snowcontrol add <name> <x1> <y1> <z1> <x2> <y2> <z2>` – Create a 3D zone by exact coordinates.
  - `/snowcontrol remove <name>` – Delete a zone.
  - `/snowcontrol clear <name>` – Clear snow layers inside an existing zone again.
  - `/snowcontrol togglespawns <name>` – Toggle natural mob spawn blocking for a zone (enabled by default).
  - `/snowcontrol list` – List all active 3D zones.
- **Persistent Storage:** All zones are saved per dimension in the world's `SavedData` and persist across restarts (backward-compatible with v1.0.0 worlds).

## Requirements
- Minecraft **26.1.2**
- **Fabric Loader** >= 0.20.1
- **Fabric API**
- **Java 25**

## License
MIT License — Copyright (c) 2026 90cracken
