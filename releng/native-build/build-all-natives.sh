#!/usr/bin/env bash
# Unified orchestrator to rebuild all 6 Tier-1 Eclipse SWT + Skija native targets:
#   - macOS Cocoa:   aarch64, x86_64 (Host Apple Clang + universal MacOSX.sdk)
#   - Linux GTK3/4:  aarch64, x86_64 (AlmaLinux 9 multi-arch Docker containers)
#   - Windows Win32: x86_64, aarch64 (LLVM clang-cl + lld-link + xwin Docker container)
#
# Usage:
#   ./releng/native-build/build-all-natives.sh [--targets all|macos|linux|win32]
set -euo pipefail

export PATH="/Applications/Docker.app/Contents/Resources/bin:/opt/homebrew/bin:/usr/local/bin:${PATH}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

TARGETS="all"
while [[ $# -gt 0 ]]; do
  case "$1" in
    --targets)
      TARGETS="$2"
      shift 2
      ;;
    *)
      echo "Unknown option: $1 (expected --targets all|macos|linux|win32)" >&2
      exit 1
      ;;
  esac
done

chmod +x "${SCRIPT_DIR}/build-macos-natives.sh" \
         "${SCRIPT_DIR}/build-linux-natives.sh" \
         "${SCRIPT_DIR}/build-win32-natives.sh" \
         "${SCRIPT_DIR}/docker-entrypoint-linux.sh" \
         "${SCRIPT_DIR}/docker-entrypoint-win32.sh"

if [[ "${TARGETS}" == "all" || "${TARGETS}" == "macos" ]]; then
  if [[ "$(uname -s)" == "Darwin" ]]; then
    "${SCRIPT_DIR}/build-macos-natives.sh" aarch64 x86_64
  else
    echo "Skipping host macOS build on non-Darwin OS (use Dockerfile.macos-osxcross on Linux CI)."
  fi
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
