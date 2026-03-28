# Compatibility Matrix

This is the source of truth for what Random Layers supports now, and what we plan to support next.

## Current Anchor (Implemented)

| Minecraft band | Loader | Status | Notes |
| --- | --- | --- | --- |
| 1.20.1 | Fabric | Active | Secondary maintained lane |
| 1.20.1 | Forge | Active | Supports Forge `47.x` (`[47,48)`) |
| 1.20.1 | NeoForge | Active | Uses legacy `net.neoforged:forge` line (`47.x`) |
| 1.20.2 | Fabric | Active | Primary validated lane |
| 1.20.2 | Forge | Active | Supports Forge `48.x` (`[48,49)`) |
| 1.20.2 | NeoForge | Active | Uses `net.neoforged:neoforge` line (`20.2.x`) |

## Planned Modern Band (Not Implemented Yet)

| Minecraft band | Loader | Target Status | Notes |
| --- | --- | --- | --- |
| 1.21.x | Fabric | Planned | Add after 1.20.2 lane is stable |
| 1.21.x | Forge/NeoForge | Planned | Follow official loader availability split |

## Planned Mid + Legacy Bands (Not Implemented Yet)

| Minecraft band | Loader | Target Status | Notes |
| --- | --- | --- | --- |
| 1.18.2 | Forge | Planned | Mid-band anchor |
| 1.16.5 | Forge | Planned | Long-lived modpack anchor |
| 1.12.2 | Forge | Planned | Legacy anchor |
| 1.8.9 | Forge | Planned | Legacy-special lane, expected adapter work |

## Rules

- We support **bands** and **anchor versions**, not every patch release.
- Within a supported band, we target a loader major range (example: Forge `48.x`) and validate on latest patch before release.
- New versions/loaders are added only after matrix + CI rows are defined first.
