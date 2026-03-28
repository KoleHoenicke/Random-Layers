#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 4 ]; then
  cat <<'USAGE'
Usage:
  scripts/build-fabric-target.sh <mc_version> <yarn_mappings> <loader_version> <fabric_api_version>

Example:
  scripts/build-fabric-target.sh 1.20.2 1.20.2+build.4 0.15.11 0.91.6+1.20.2
USAGE
  exit 1
fi

MC_VERSION="$1"
YARN_MAPPINGS="$2"
LOADER_VERSION="$3"
FABRIC_API_VERSION="$4"

./gradlew :fabric:clean :fabric:build \
  -Pminecraft_version="${MC_VERSION}" \
  -Pyarn_mappings="${YARN_MAPPINGS}" \
  -Ploader_version="${LOADER_VERSION}" \
  -Pfabric_version="${FABRIC_API_VERSION}" \
  -Pminecraft_dependency_range="~${MC_VERSION}" \
  -Pfabric_loader_range=">=${LOADER_VERSION}" \
  -Pfabric_api_range=">=${FABRIC_API_VERSION}"
