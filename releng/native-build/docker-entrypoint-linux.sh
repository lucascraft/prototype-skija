#!/usr/bin/env bash
set -euo pipefail

SWT_ARCH="${1:-$(uname -m)}"
case "${SWT_ARCH}" in
  aarch64|arm64) SWT_ARCH="aarch64" ;;
  x86_64|amd64)  SWT_ARCH="x86_64" ;;
esac

export CC=gcc
JAVAC_BIN="$(readlink -f "$(command -v javac)")"
export JAVA_HOME="$(dirname "$(dirname "${JAVAC_BIN}")")"
export SWT_JAVA_HOME="${JAVA_HOME}"
export MODEL="${SWT_ARCH}"

REPO_ROOT="/workspace"
SWT_BUNDLE_DIR="${REPO_ROOT}/bundles/org.eclipse.swt"
OUTPUT_DIR="${REPO_ROOT}/binaries/org.eclipse.swt.gtk.linux.${SWT_ARCH}"
BUILD_TMP="/tmp/swt-gtk-${SWT_ARCH}"

rm -rf "${BUILD_TMP}"
mkdir -p "${BUILD_TMP}"

echo "=== [Linux GTK ${SWT_ARCH}] JAVA_HOME=${JAVA_HOME} ==="
(
  cd "${SWT_BUNDLE_DIR}"
  "${JAVA_HOME}/bin/java" -Dws=gtk -Darch="${SWT_ARCH}" \
    build-scripts/CollectSources.java -nativeSources "${BUILD_TMP}"
)

echo "=== [Linux GTK ${SWT_ARCH}] Building GTK4 + GTK3 JNI libraries ==="
(
  cd "${BUILD_TMP}"
  chmod +x build.sh check_dependencies.sh
  OUTPUT_DIR="${OUTPUT_DIR}" ./build.sh clean -gtk-all install
  if [[ "${SWT_ARCH}" == "x86_64" ]]; then
    echo "=== [Linux GTK x86_64] Running checklibs (glibc <= 2.34 & NEEDED verification) ==="
    GTK_VERSION=3.0 make -f make_linux.mak PERMITTED_GLIBC_VERSION=2.34 checklibs
  fi
)

echo "=== [Linux GTK ${SWT_ARCH}] Verifying built ELF shared objects ==="
for so in "${OUTPUT_DIR}"/libswt-*-gtk-*.so; do
  file "${so}"
  readelf -d "${so}" | grep "(NEEDED)" || true
done
