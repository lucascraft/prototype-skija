#!/usr/bin/env bash
set -euo pipefail

JAVAC_BIN="$(readlink -f "$(command -v javac)")"
export JAVA_HOME="$(dirname "$(dirname "${JAVAC_BIN}")")"

SDKROOT="${SDKROOT:-/opt/MacOSX.sdk}"
if [[ ! -f "${SDKROOT}/SDKSettings.json" ]]; then
  echo "ERROR: MacOSX.sdk not mounted at ${SDKROOT} (run prepare-macos-sdk.sh first)" >&2
  exit 1
fi

export SDKROOT
export SWT_JAVA_HOME="/opt/macos-jdk"
export CC="clang-19"
export EXTRA_CFLAGS="-Wno-unknown-warning-option -Wno-deprecated-non-prototype"
export EXTRA_LFLAGS="-fuse-ld=lld-19 -Wl,-adhoc_codesign -Wl,-platform_version,macos,12.0,14.0"

REPO_ROOT="/workspace"
SWT_BUNDLE_DIR="${REPO_ROOT}/bundles/org.eclipse.swt"

ARCH_LIST=("$@")
if [[ ${#ARCH_LIST[@]} -eq 0 ]]; then
  ARCH_LIST=(aarch64 x86_64)
fi

for ARCH in "${ARCH_LIST[@]}"; do
  case "${ARCH}" in
    aarch64|arm64)
      SWT_ARCH="aarch64"
      MODEL="arm64"
      TARGET_TRIPLE="arm64-apple-macos12.0"
      ;;
    x86_64|x64|amd64)
      SWT_ARCH="x86_64"
      MODEL="x86_64"
      TARGET_TRIPLE="x86_64-apple-macos12.0"
      ;;
    *)
      echo "ERROR: Unsupported macOS arch '${ARCH}'" >&2
      exit 1
      ;;
  esac

  OUTPUT_DIR="${REPO_ROOT}/binaries/org.eclipse.swt.cocoa.macosx.${SWT_ARCH}"
  BUILD_TMP="/tmp/swt-cocoa-${SWT_ARCH}"
  rm -rf "${BUILD_TMP}"
  mkdir -p "${BUILD_TMP}"

  echo "=== [macOS Cocoa Docker ${SWT_ARCH}] Collecting native C/Obj-C sources ==="
  (
    cd "${SWT_BUNDLE_DIR}"
    "${JAVA_HOME}/bin/java" -Dws=cocoa -Darch="${SWT_ARCH}" \
      build-scripts/CollectSources.java -nativeSources "${BUILD_TMP}"
  )

  echo "=== [macOS Cocoa Docker ${SWT_ARCH}] Cross-compiling .jnilib bundles with clang-19 + ld64.lld-19 ==="
  (
    cd "${BUILD_TMP}"
    ARCHS="--target=${TARGET_TRIPLE}" \
    MACOSX_DEPLOYMENT_TARGET="12.0" \
    MODEL="${MODEL}" \
    OUTPUT_DIR="${OUTPUT_DIR}" \
      sh build.sh clean install
  )

  echo "=== [macOS Cocoa Docker ${SWT_ARCH}] Verifying Mach-O headers, linked frameworks & JNI exports ==="
  for lib in "${OUTPUT_DIR}"/libswt-*-cocoa-*.jnilib "${OUTPUT_DIR}"/libswt-cocoa-*.jnilib; do
    [[ -f "${lib}" ]] || continue
    file "${lib}"
    EXPORT_COUNT="$(llvm-nm-19 -gU "${lib}" | wc -l | tr -d ' ')"
    HAS_CODESIG="$(llvm-objdump-19 --macho --private-headers "${lib}" | grep -c "LC_CODE_SIGNATURE" || true)"
    echo "  -> $(basename "${lib}"): ${EXPORT_COUNT} exported symbols, LC_CODE_SIGNATURE=${HAS_CODESIG}"
    if [[ "${HAS_CODESIG}" -lt 1 ]]; then
      echo "ERROR: Missing LC_CODE_SIGNATURE on ${lib}" >&2
      exit 1
    fi
  done
done
