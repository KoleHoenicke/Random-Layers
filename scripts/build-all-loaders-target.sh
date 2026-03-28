#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 6 ]; then
  cat <<'USAGE'
Usage:
  scripts/build-all-loaders-target.sh <mc_version> <yarn_mappings> <fabric_loader_version> <fabric_api_version> <forge_version> <neoforge_version>

Example:
  scripts/build-all-loaders-target.sh 1.20.2 1.20.2+build.4 0.15.11 0.91.6+1.20.2 48.0.30 20.2.93
  scripts/build-all-loaders-target.sh 1.20.1 1.20.1+build.10 0.15.11 0.92.2+1.20.1 47.4.18 1.20.1-47.1.106
USAGE
  exit 1
fi

MC_VERSION="$1"
YARN_MAPPINGS="$2"
FABRIC_LOADER_VERSION="$3"
FABRIC_API_VERSION="$4"
FORGE_VERSION="$5"
NEOFORGE_VERSION="$6"

FORGE_LOADER_RANGE="${FORGE_LOADER_RANGE:-}"
NEOFORGE_LOADER_RANGE="${NEOFORGE_LOADER_RANGE:-}"
NEOFORGE_ARTIFACT="${NEOFORGE_ARTIFACT:-}"
NEOFORGE_LOADER_MOD_ID="${NEOFORGE_LOADER_MOD_ID:-}"
NEOFORGE_LOOM_PLATFORM="${NEOFORGE_LOOM_PLATFORM:-}"

if [ -z "${FORGE_LOADER_RANGE}" ]; then
  FORGE_MAJOR_VERSION="${FORGE_VERSION%%.*}"
  FORGE_LOADER_RANGE="[${FORGE_MAJOR_VERSION},$((FORGE_MAJOR_VERSION + 1)))"
fi

if [ -z "${NEOFORGE_ARTIFACT}" ] || [ -z "${NEOFORGE_LOADER_MOD_ID}" ] || [ -z "${NEOFORGE_LOADER_RANGE}" ]; then
  if [[ "${NEOFORGE_VERSION}" == *-* ]]; then
    LEGACY_LOADER_VERSION="${NEOFORGE_VERSION#*-}"
    LEGACY_LOADER_MAJOR="${LEGACY_LOADER_VERSION%%.*}"
    NEOFORGE_ARTIFACT="${NEOFORGE_ARTIFACT:-forge}"
    NEOFORGE_LOADER_MOD_ID="${NEOFORGE_LOADER_MOD_ID:-forge}"
    NEOFORGE_LOADER_RANGE="${NEOFORGE_LOADER_RANGE:-[${LEGACY_LOADER_MAJOR},$((LEGACY_LOADER_MAJOR + 1)))}"
    NEOFORGE_LOOM_PLATFORM="${NEOFORGE_LOOM_PLATFORM:-forge}"
  else
    NEOFORGE_MAJOR="${NEOFORGE_VERSION%%.*}"
    NEOFORGE_REST="${NEOFORGE_VERSION#*.}"
    NEOFORGE_MINOR="${NEOFORGE_REST%%.*}"
    NEOFORGE_ARTIFACT="${NEOFORGE_ARTIFACT:-neoforge}"
    NEOFORGE_LOADER_MOD_ID="${NEOFORGE_LOADER_MOD_ID:-neoforge}"
    NEOFORGE_LOADER_RANGE="${NEOFORGE_LOADER_RANGE:-[${NEOFORGE_MAJOR}.${NEOFORGE_MINOR},${NEOFORGE_MAJOR}.$((NEOFORGE_MINOR + 1)))}"
    NEOFORGE_LOOM_PLATFORM="${NEOFORGE_LOOM_PLATFORM:-neoforge}"
  fi
fi

if [ -z "${NEOFORGE_LOOM_PLATFORM}" ]; then
  if [ "${NEOFORGE_ARTIFACT}" = "forge" ]; then
    NEOFORGE_LOOM_PLATFORM="forge"
  else
    NEOFORGE_LOOM_PLATFORM="neoforge"
  fi
fi

COMMON_GRADLE_ARGS=(
  -Pminecraft_version="${MC_VERSION}"
  -Pyarn_mappings="${YARN_MAPPINGS}"
  -Ploader_version="${FABRIC_LOADER_VERSION}"
  -Pfabric_version="${FABRIC_API_VERSION}"
  -Pforge_version="${FORGE_VERSION}"
  -Pneoforge_version="${NEOFORGE_VERSION}"
  -Pforge_loader_range="${FORGE_LOADER_RANGE}"
  -Pneoforge_loader_range="${NEOFORGE_LOADER_RANGE}"
  -Pneoforge_artifact="${NEOFORGE_ARTIFACT}"
  -Pneoforge_loader_mod_id="${NEOFORGE_LOADER_MOD_ID}"
  -Pminecraft_dependency_range="~${MC_VERSION}"
  -Pfabric_loader_range=">=${FABRIC_LOADER_VERSION}"
  -Pfabric_api_range=">=${FABRIC_API_VERSION}"
)

./gradlew --configure-on-demand :fabric:clean :fabric:build "${COMMON_GRADLE_ARGS[@]}"
./gradlew --configure-on-demand :forge:clean :forge:build "${COMMON_GRADLE_ARGS[@]}"
./gradlew --configure-on-demand :neoforge:clean :neoforge:build "${COMMON_GRADLE_ARGS[@]}" -Ploom.platform="${NEOFORGE_LOOM_PLATFORM}"
