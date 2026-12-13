#!/usr/bin/env bash
# Unified Docker orchestrator to rebuild all 6 Tier-1 Eclipse SWT + Skija native targets:
#   - macOS Cocoa:   aarch64, x86_64 (Docker container: LLVM Clang 19 + ld64.lld + staged MacOSX.sdk)
#   - Linux GTK3/4:  aarch64, x86_64 (Docker containers: AlmaLinux 9 multi-arch GCC + GTK3/GTK4)
#   - Windows Win32: x86_64, aarch64 (Docker container: LLVM clang-cl + lld-link + xwin)
#
# Usage:
#   ./releng/native-build/build-all-natives.sh [--targets all|macos|linux|win32] [--macos-host]
set -euo pipefail

export PATH="/Applications/Docker.app/Contents/Resources/bin:/opt/homebrew/bin:/usr/local/bin:${PATH}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

TARGETS="all"
MACOS_MODE="--docker"
while [[ $# -gt 0 ]]; do
  case "$1" in
    --targets)
      TARGETS="$2"
      shift 2
      ;;
    --macos-host)
      MACOS_MODE="--host"
      shift
      ;;
    *)
      echo "Unknown option: $1 (expected --targets all|macos|linux|win32 or --macos-host)" >&2
      exit 1
      ;;
  esac
done

chmod +x "${SCRIPT_DIR}/prepare-macos-sdk.sh" \
         "${SCRIPT_DIR}/build-macos-natives.sh" \
         "${SCRIPT_DIR}/build-linux-natives.sh" \
         "${SCRIPT_DIR}/build-win32-natives.sh" \
         "${SCRIPT_DIR}/docker-entrypoint-macos.sh" \
         "${SCRIPT_DIR}/docker-entrypoint-linux.sh" \
         "${SCRIPT_DIR}/docker-entrypoint-win32.sh"

if [[ "${TARGETS}" == "all" || "${TARGETS}" == "macos" ]]; then
  "${SCRIPT_DIR}/build-macos-natives.sh" "${MACOS_MODE}" aarch64 x86_64
fi

if [[ "${TARGETS}" == "all" || "${TARGETS}" == "linux" ]]; then
  "${SCRIPT_DIR}/build-linux-natives.sh" aarch64 x86_64
fi

if [[ "${TARGETS}" == "all" || "${TARGETS}" == "win32" ]]; then
  "${SCRIPT_DIR}/build-win32-natives.sh" x86_64 aarch64
fi

echo ""
echo "========================================================================"
echo " Verified Native SWT + Skija Artifacts Across All 6 Desktop Platforms"
echo "========================================================================"
for frag in \
  org.eclipse.swt.cocoa.macosx.aarch64 \
  org.eclipse.swt.cocoa.macosx.x86_64 \
  org.eclipse.swt.gtk.linux.aarch64 \
  org.eclipse.swt.gtk.linux.x86_64 \
  org.eclipse.swt.win32.win32.x86_64 \
  org.eclipse.swt.win32.win32.aarch64; do
  echo "--- ${frag} ---"
  find "${REPO_ROOT}/binaries/${frag}" -maxdepth 2 \( -name "*.jnilib" -o -name "*.so" -o -name "*.dll" -o -name "skija-*.jar" \) \
    -not -name "*-sources.jar" | sort | while read -r f; do
      echo "  $(basename "$f"): $(file -b "$f")"
    done
done
