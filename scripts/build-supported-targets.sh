#!/usr/bin/env bash
set -euo pipefail

TARGETS_FILE="${1:-docs/build-targets.toml}"

if [ ! -f "${TARGETS_FILE}" ]; then
  echo "Missing targets file: ${TARGETS_FILE}" >&2
  exit 1
fi

if ! command -v python3 >/dev/null 2>&1; then
  echo "python3 is required to parse ${TARGETS_FILE}" >&2
  exit 1
fi

ACTIVE_TARGETS_OUTPUT="$(
  python3 - "${TARGETS_FILE}" <<'PY'
import sys
from pathlib import Path
import tomllib

targets_file = Path(sys.argv[1])
data = tomllib.loads(targets_file.read_text(encoding="utf-8"))

required_keys = (
    "id",
    "minecraft_version",
    "yarn_mappings",
    "fabric_loader_version",
    "fabric_api_version",
    "forge_version",
    "neoforge_version",
)

active_targets = [target for target in data.get("target", []) if target.get("status") == "active"]
if not active_targets:
    print(f"No active targets found in {targets_file}", file=sys.stderr)
    raise SystemExit(1)

for target in active_targets:
    missing = [key for key in required_keys if key not in target]
    if missing:
        print(f"Target '{target.get('id', '<missing-id>')}' missing keys: {', '.join(missing)}", file=sys.stderr)
        raise SystemExit(1)
    print("\t".join(str(target[key]) for key in required_keys))
PY
)"

while IFS= read -r target; do
  [ -z "${target}" ] && continue
  IFS=$'\t' read -r TARGET_ID MC_VERSION YARN_MAPPINGS FABRIC_LOADER_VERSION FABRIC_API_VERSION FORGE_VERSION NEOFORGE_VERSION <<<"${target}"
  echo "=== Building supported target: ${TARGET_ID} ==="
  scripts/build-all-loaders-target.sh \
    "${MC_VERSION}" \
    "${YARN_MAPPINGS}" \
    "${FABRIC_LOADER_VERSION}" \
    "${FABRIC_API_VERSION}" \
    "${FORGE_VERSION}" \
    "${NEOFORGE_VERSION}" \
    < /dev/null
done <<< "${ACTIVE_TARGETS_OUTPUT}"
