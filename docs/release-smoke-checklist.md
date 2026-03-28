# Release Smoke Checklist

Use this checklist before publishing any new version.

## Build

- Run:
  - `./gradlew :fabric:build`
  - `./gradlew :forge:build`
  - `./gradlew :neoforge:build`
- Or run one shot:
  - `scripts/build-all-loaders-target.sh <mc_version> <yarn_mappings> <fabric_loader_version> <fabric_api_version> <forge_version> <neoforge_version>`
- Or run all active supported targets:
  - `scripts/build-supported-targets.sh`

## Runtime Smoke Test (Each Loader)

- Launch clean profile with only Random Layers installed.
- Confirm no startup crash.
- Confirm no loader warning about missing metadata (`pack.mcmeta`, `mods.toml`, etc.).
- Create new world and verify Y-level deterministic replacement behavior is active.
- Verify `config/randomlayers.json` is created and can be changed.

## Optional Integration Check (Fabric)

- With Mod Menu + Cloth Config installed:
  - Open config screen.
  - Toggle one option.
  - Relaunch and verify persisted behavior.

## Release Decision

- Publish only if all three loader lanes pass smoke tests for the target anchor.
- If one loader fails, hold that loader release rather than shipping a broken universal release.
