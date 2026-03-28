# Multi-Target Release Workflow

This repo is set up with a module split so most logic stays loader-neutral:

- `common`: shared source tree (worldgen, config, mixin, platform bridge).
- `fabric`: active Fabric build module for all active targets.
- `forge`: active Forge build module for all active targets.
- `neoforge`: active NeoForge build module for all active targets.

For NeoForge targets, the build picks artifact wiring by target:
- `1.20.1` uses legacy `net.neoforged:forge`.
- `1.20.2+` uses `net.neoforged:neoforge`.

That means bug fixes in worldgen/config code can stay in shared classes, then be released across multiple targets.

## Fabric multi-version releases

Build any Fabric target by overriding Gradle properties:

```bash
scripts/build-fabric-target.sh <mc_version> <yarn_mappings> <loader_version> <fabric_api_version>
```

Example:

```bash
scripts/build-fabric-target.sh 1.20.2 1.20.2+build.4 0.15.11 0.91.6+1.20.2
```

`fabric.mod.json` compatibility ranges are also parameterized from those properties.
The script builds `:fabric` specifically, so the active release artifact is in `fabric/build/libs`.

## Multi-loader build for one target

Build all loaders for a single Minecraft target:

```bash
scripts/build-all-loaders-target.sh <mc_version> <yarn_mappings> <fabric_loader_version> <fabric_api_version> <forge_version> <neoforge_version>
```

Build all currently supported active targets in one command:

```bash
scripts/build-supported-targets.sh
```

The active target list is defined in `docs/build-targets.toml`.

## CI matrix

`.github/workflows/build.yml` uses a loader+version matrix. Add rows to `matrix.target` for new versions and loaders.

## Policy Docs

- Compatibility planning: `docs/compatibility-matrix.md`
- Machine-readable lanes: `docs/compatibility-matrix.toml`
- Branch/cherry-pick strategy: `docs/branch-and-version-policy.md`
- Pre-publish testing: `docs/release-smoke-checklist.md`
