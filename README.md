# Remove Snow Areas (by 90cracken)

A lightweight Fabric mod for **Minecraft 26.1.2** that lets you clear snow in selected areas and permanently prevent snow accumulation and natural mob spawns inside those zones.

## Features
- **Snow Ward Wand (`remove-snow-areas:snow_wand`):**
  - **Right-click** a block to set Position 1.
  - **Shift + Right-click** a block to set Position 2, immediately clear all snow layers in the area, and save the protected zone.
  - **Left-click** a block inside a zone to remove the protection there.
- **Commands (`/snowcontrol` — requires Moderator/OP permissions):**
  - `/snowcontrol pos1` & `/snowcontrol pos2 <name>` – Create a zone at your current position and clear snow.
  - `/snowcontrol add <name> <x1> <z1> <x2> <z2>` – Create a zone by coordinates.
  - `/snowcontrol remove <name>` – Delete a zone.
  - `/snowcontrol clear <name>` – Clear snow layers inside an existing zone again.
  - `/snowcontrol togglespawns <name>` – Toggle natural mob spawn blocking for a zone (enabled by default).
  - `/snowcontrol list` – List all active zones.
- **Persistent Storage:** All zones are saved per dimension in the world's `SavedData` and persist across restarts.

## Requirements
- Minecraft **26.1.2**
- **Fabric Loader** >= 0.20.1
- **Fabric API**
- **Java 25**

## License
MIT License — Copyright (c) 2026 90cracken
