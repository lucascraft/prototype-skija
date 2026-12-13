#!/usr/bin/env bash
# Builds SWT macOS Cocoa JNI libraries (.jnilib) for both aarch64 (arm64) and x86_64
# using the host Apple Clang + universal MacOSX.sdk (or osxcross when CC/SDKROOT are provided).
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
SWT_BUNDLE_DIR="${REPO_ROOT}/bundles/org.eclipse.swt"

if [[ -z "${JAVA_HOME:-}" ]]; then
  if [[ -x "/usr/libexec/java_home" ]]; then
    JAVA_HOME="$(/usr/libexec/java_home 2>/dev/null || true)"
  fi
fi
if [[ -z "${JAVA_HOME:-}" || ! -f "${JAVA_HOME}/include/jni.h" ]]; then
  echo "ERROR: JAVA_HOME with include/jni.h is required (got '${JAVA_HOME:-}')" >&2
  exit 1
fi

SDKROOT="${SDKROOT:-$(xcrun --show-sdk-path)}"
export SDKROOT
export SWT_JAVA_HOME="${JAVA_HOME}"

ARCH_LIST=("${@:-aarch64 x86_64}")
if [[ $# -eq 0 ]]; then
  ARCH_LIST=(aarch64 x86_64)
fi

for ARCH in "${ARCH_LIST[@]}"; do
  case "${ARCH}" in
    aarch64|arm64)
      SWT_ARCH="aarch64"
      MODEL="arm64"
      ;;
    x86_64|x64)
      SWT_ARCH="x86_64"
      MODEL="x86_64"
      ;;
    *)
      echo "ERROR: Unsupported macOS arch '${ARCH}'" >&2
      exit 1
      ;;
  esac

  OUTPUT_DIR="${REPO_ROOT}/binaries/org.eclipse.swt.cocoa.macosx.${SWT_ARCH}"
  BUILD_TMP="$(mktemp -d "${TMPDIR:-/tmp}/swt-cocoa-${SWT_ARCH}.XXXXXX")"
  trap 'rm -rf "${BUILD_TMP}"' EXIT

  echo "=== [macOS Cocoa ${SWT_ARCH}] Collecting native sources into ${BUILD_TMP} ==="
  (
    cd "${SWT_BUNDLE_DIR}"
    "${JAVA_HOME}/bin/java" -Dws=cocoa -Darch="${SWT_ARCH}" \
      build-scripts/CollectSources.java -nativeSources "${BUILD_TMP}"
  )

  echo "=== [macOS Cocoa ${SWT_ARCH}] Compiling .jnilib libraries (SDKROOT=${SDKROOT}) ==="
  (
    cd "${BUILD_TMP}"
    MODEL="${MODEL}" OUTPUT_DIR="${OUTPUT_DIR}" sh build.sh clean install
  )

  if command -v codesign >/dev/null 2>&1; then
    for lib in "${OUTPUT_DIR}"/*.jnilib; do
      codesign --force --sign - "${lib}"
    done
  fi

  echo "=== [macOS Cocoa ${SWT_ARCH}] Verifying Mach-O architectures ==="
  for lib in "${OUTPUT_DIR}"/*.jnilib; do
    file "${lib}"
  done

  rm -rf "${BUILD_TMP}"
  trap - EXIT
done
