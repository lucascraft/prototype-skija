#!/usr/bin/env bash
# Builds SWT macOS Cocoa JNI libraries (.jnilib) for both aarch64 (arm64) and x86_64.
# Defaults to running inside a Linux Docker container (Dockerfile.macos-cocoa using LLVM Clang 19 + ld64.lld)
# so macOS, Linux, and Windows SWT natives all build through Docker; pass --host to use local Xcode clang directly.
#
# Usage:
#   ./releng/native-build/build-macos-natives.sh [--docker|--host] [aarch64] [x86_64]
set -euo pipefail

export PATH="/Applications/Docker.app/Contents/Resources/bin:/opt/homebrew/bin:/usr/local/bin:${PATH}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
SWT_BUNDLE_DIR="${REPO_ROOT}/bundles/org.eclipse.swt"

MODE="docker"
ARCH_LIST=()
while [[ $# -gt 0 ]]; do
  case "$1" in
    --docker)
      MODE="docker"
      shift
      ;;
    --host)
      MODE="host"
      shift
      ;;
    *)
      ARCH_LIST+=("$1")
      shift
      ;;
  esac
done

if [[ ${#ARCH_LIST[@]} -eq 0 ]]; then
  ARCH_LIST=(aarch64 x86_64)
fi

if [[ "${MODE}" == "docker" ]]; then
  chmod +x "${SCRIPT_DIR}/prepare-macos-sdk.sh" "${SCRIPT_DIR}/docker-entrypoint-macos.sh"
  "${SCRIPT_DIR}/prepare-macos-sdk.sh"
  STAGED_SDK="${SCRIPT_DIR}/.sdk/MacOSX.sdk"

  IMAGE_TAG="swt-skija-macos-cocoa:latest"
  echo "=== Building Docker image ${IMAGE_TAG} ==="
  docker build \
    -t "${IMAGE_TAG}" \
    -f "${SCRIPT_DIR}/Dockerfile.macos-cocoa" \
    "${SCRIPT_DIR}"

  echo "=== Running SWT macOS Cocoa cross-build (${ARCH_LIST[*]}) inside ${IMAGE_TAG} ==="
  docker run --rm \
    -v "${REPO_ROOT}:/workspace" \
    -v "${STAGED_SDK}:/opt/MacOSX.sdk:ro" \
    "${IMAGE_TAG}" "${ARCH_LIST[@]}"

  if [[ "$(uname -s)" == "Darwin" ]] && command -v codesign >/dev/null 2>&1; then
    echo "=== Verifying Docker-generated Mach-O ad-hoc signatures with macOS codesign ==="
    for arch in "${ARCH_LIST[@]}"; do
      [[ "${arch}" == "arm64" ]] && arch="aarch64"
      for lib in "${REPO_ROOT}/binaries/org.eclipse.swt.cocoa.macosx.${arch}"/*.jnilib; do
        codesign --verify -vvv "${lib}"
      done
    done
  fi
  exit 0
fi

# --host fallback mode (direct Apple Clang + local MacOSX.sdk)
if [[ -z "${JAVA_HOME:-}" && -x "/usr/libexec/java_home" ]]; then
  JAVA_HOME="$(/usr/libexec/java_home 2>/dev/null || true)"
fi
if [[ -z "${JAVA_HOME:-}" || ! -f "${JAVA_HOME}/include/jni.h" ]]; then
  echo "ERROR: JAVA_HOME with include/jni.h is required for --host mode" >&2
  exit 1
fi

SDKROOT="${SDKROOT:-$(xcrun --show-sdk-path)}"
export SDKROOT
export SWT_JAVA_HOME="${JAVA_HOME}"

for ARCH in "${ARCH_LIST[@]}"; do
  case "${ARCH}" in
    aarch64|arm64) SWT_ARCH="aarch64"; MODEL="arm64" ;;
    x86_64|x64)    SWT_ARCH="x86_64";  MODEL="x86_64" ;;
    *) echo "ERROR: Unsupported macOS arch '${ARCH}'" >&2; exit 1 ;;
  esac

  OUTPUT_DIR="${REPO_ROOT}/binaries/org.eclipse.swt.cocoa.macosx.${SWT_ARCH}"
  BUILD_TMP="$(mktemp -d "${TMPDIR:-/tmp}/swt-cocoa-${SWT_ARCH}.XXXXXX")"

  (
    cd "${SWT_BUNDLE_DIR}"
    "${JAVA_HOME}/bin/java" -Dws=cocoa -Darch="${SWT_ARCH}" \
      build-scripts/CollectSources.java -nativeSources "${BUILD_TMP}"
  )
  (
    cd "${BUILD_TMP}"
    MODEL="${MODEL}" OUTPUT_DIR="${OUTPUT_DIR}" sh build.sh clean install
  )
  for lib in "${OUTPUT_DIR}"/*.jnilib; do
    codesign --force --sign - "${lib}"
    file "${lib}"
  done
  rm -rf "${BUILD_TMP}"
done
