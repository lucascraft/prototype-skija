#!/usr/bin/env bash
# Stages a Docker-accessible macOS SDK into releng/native-build/.sdk/MacOSX.sdk (gitignored)
# so Linux Docker containers can cross-compile & link SWT Cocoa arm64 and x86_64 .jnilib bundles.
#
# Sources supported (checked in order):
#   1. Already-staged releng/native-build/.sdk/MacOSX.sdk (no-op unless --force is passed)
#   2. MACOS_SDK_TARBALL=/path/to/MacOSX*.sdk.tar.{xz,gz,bz2} (useful on Linux CI runners)
#   3. MACOS_SDK_PATH=/path/to/MacOSX.sdk (or automatic `xcrun --show-sdk-path` on macOS hosts)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SDK_STAGE_ROOT="${SCRIPT_DIR}/.sdk"
DEST_SDK="${SDK_STAGE_ROOT}/MacOSX.sdk"

FORCE=0
if [[ "${1:-}" == "--force" ]]; then
  FORCE=1
fi

if [[ -f "${DEST_SDK}/SDKSettings.json" && "${FORCE}" -eq 0 ]]; then
  echo "Using staged macOS SDK at ${DEST_SDK}"
  exit 0
fi

rm -rf "${DEST_SDK}"
mkdir -p "${SDK_STAGE_ROOT}"

if [[ -n "${MACOS_SDK_TARBALL:-}" && -f "${MACOS_SDK_TARBALL}" ]]; then
  echo "Extracting macOS SDK tarball ${MACOS_SDK_TARBALL} into ${DEST_SDK}..."
  mkdir -p "${DEST_SDK}"
  tar -xf "${MACOS_SDK_TARBALL}" -C "${DEST_SDK}" --strip-components=1
else
  SRC_SDK="${MACOS_SDK_PATH:-}"
  if [[ -z "${SRC_SDK}" ]] && command -v xcrun >/dev/null 2>&1; then
    SRC_SDK="$(xcrun --show-sdk-path 2>/dev/null || true)"
  fi
  if [[ -z "${SRC_SDK}" || ! -d "${SRC_SDK}" ]]; then
    echo "ERROR: Could not locate MacOSX.sdk. On macOS install Xcode Command Line Tools; on Linux CI set MACOS_SDK_TARBALL=/path/to/MacOSX.sdk.tar.xz" >&2
    exit 1
  fi
  SRC_SDK_REAL="$(python3 -c 'import os,sys; print(os.path.realpath(sys.argv[1]))' "${SRC_SDK}")"
  echo "Staging macOS SDK from ${SRC_SDK_REAL} into ${DEST_SDK} (excluding System/iOSSupport Catalyst files)..."
  mkdir -p "${DEST_SDK}"
  rsync -a \
    --exclude="System/iOSSupport" \
    --exclude="System/Library/Perl" \
    --exclude="System/Library/Templates" \
    "${SRC_SDK_REAL}/" "${DEST_SDK}/"
fi

chmod -R u+w "${DEST_SDK}"

# Newer Apple TBD v4 stubs list `arm64e-macos` without explicit `arm64-macos` and include Apple-internal
# sub-architectures such as `arm64e.x1-*` that upstream LLVM TAPI does not recognize. Normalize both in-place.
echo "Normalizing .tbd v4 target triples for LLVM ld64.lld cross-linking..."
python3 - "${DEST_SDK}" <<'PY'
import pathlib, re, sys

sdk = pathlib.Path(sys.argv[1])
x1_re = re.compile(r',\s*arm64e\.x\d+-[A-Za-z0-9_.-]+|arm64e\.x\d+-[A-Za-z0-9_.-]+\s*,\s*')
patched = 0
for tbd in sdk.rglob("*.tbd"):
    if tbd.is_symlink() or not tbd.is_file():
        continue
    txt = tbd.read_text(encoding="utf-8", errors="ignore")
    new_txt = txt
    if "arm64e-macos" in new_txt and "arm64-macos" not in new_txt:
        new_txt = new_txt.replace("arm64e-macos", "arm64-macos, arm64e-macos")
    if "arm64e.x" in new_txt:
        new_txt = x1_re.sub("", new_txt)
    if new_txt != txt:
        tbd.write_text(new_txt, encoding="utf-8")
        patched += 1
print(f"Normalized {patched} .tbd stub files in {sdk}")
PY

du -sh "${DEST_SDK}"
