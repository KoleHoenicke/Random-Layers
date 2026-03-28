# Branch And Version Policy

This policy keeps multi-loader and multi-version maintenance predictable.

## Branch Model

- `main`: active development for the current primary anchor (`1.20.2` right now).
- `support/<anchor>`: stable release lane for an anchor once it has users.
- `maintenance/<legacy-anchor>`: low-change lanes for legacy versions.

Recommended future branch names:

- `support/1.20.2`
- `support/1.21.x`
- `maintenance/1.16.5`
- `maintenance/1.12.2`
- `maintenance/1.8.9`

## Release Versioning

- Keep one mod version across loaders for the same release.
- Publish loader-specific artifacts from that same version (Fabric/Forge/NeoForge jars).
- Use patch increments for bug fixes and cherry-pick those commits to maintained branches.

## Cherry-Pick Workflow

1. Fix in the highest active lane first (`main` or newest support branch).
2. Cherry-pick to older maintained lanes.
3. Resolve adapter differences only in loader/version-specific files.
4. Rebuild all loaders in that lane before publish.

## Guardrails

- Shared behavior belongs in `common`.
- Loader-specific code must stay in `fabric`, `forge`, `neoforge`.
- Avoid hard-coding patch-only loader versions unless required by a real API change.
