#!/usr/bin/env bash
set -euo pipefail

JAVAC_BIN="$(readlink -f "$(command -v javac)")"
export JAVA_HOME="$(dirname "$(dirname "${JAVAC_BIN}")")"

REPO_ROOT="/workspace"
SWT_BUNDLE_DIR="${REPO_ROOT}/bundles/org.eclipse.swt"

ARCH_LIST=("$@")
if [[ ${#ARCH_LIST[@]} -eq 0 ]]; then
  ARCH_LIST=(x86_64 aarch64)
fi

for ARCH in "${ARCH_LIST[@]}"; do
  case "${ARCH}" in
    x86_64|x64|amd64) SWT_ARCH="x86_64" ;;
    aarch64|arm64)    SWT_ARCH="aarch64" ;;
    *) echo "ERROR: Unsupported Win32 arch '${ARCH}'" >&2; exit 1 ;;
  esac

  OUTPUT_DIR="${REPO_ROOT}/binaries/org.eclipse.swt.win32.win32.${SWT_ARCH}"
  BUILD_TMP="/tmp/swt-win32-${SWT_ARCH}"
  rm -rf "${BUILD_TMP}"
  mkdir -p "${BUILD_TMP}"

  echo "=== [Win32 ${SWT_ARCH}] Collecting native C/C++/RC sources ==="
  (
    cd "${SWT_BUNDLE_DIR}"
    "${JAVA_HOME}/bin/java" -Dws=win32 -Darch="${SWT_ARCH}" \
      build-scripts/CollectSources.java -nativeSources "${BUILD_TMP}"
  )

  cp /opt/swt-win32/make_win32_llvm.mak "${BUILD_TMP}/make_win32_llvm.mak"

  # Create case-matching header symlinks for any mixed-case Windows SDK #include in SWT sources
  python3 - "${BUILD_TMP}" <<'PY'
import os, pathlib, re, sys

build_dir = pathlib.Path(sys.argv[1])
shim_dir = build_dir / "win-case-shims"
shim_dir.mkdir(parents=True, exist_ok=True)

sdk_roots = [
    pathlib.Path("/opt/xwin/crt/include"),
    pathlib.Path("/opt/xwin/sdk/include/ucrt"),
    pathlib.Path("/opt/xwin/sdk/include/um"),
    pathlib.Path("/opt/xwin/sdk/include/shared"),
    pathlib.Path("/opt/xwin/sdk/include/winrt"),
]
header_map = {}
for root in sdk_roots:
    if root.is_dir():
        for p in root.rglob("*"):
            if p.is_file() or p.is_symlink():
                rel = p.relative_to(root).as_posix()
                header_map.setdefault(rel.lower(), p)

inc_re = re.compile(r'#\s*include\s*[<"]([^>"]+)[>"]')
for src in build_dir.glob("*"):
    if src.suffix.lower() in {".c", ".cpp", ".h", ".rc"}:
        txt = src.read_text(encoding="utf-8", errors="ignore")
        for inc in inc_re.findall(txt):
            norm = inc.replace("\\", "/")
            target = header_map.get(norm.lower())
            if target is not None:
                dest = shim_dir / norm
                dest.parent.mkdir(parents=True, exist_ok=True)
                if not dest.exists():
                    os.symlink(target, dest)
PY

  echo "=== [Win32 ${SWT_ARCH}] Cross-compiling 5 SWT Win32 DLLs via clang-cl + lld-link + xwin ==="
  (
    cd "${BUILD_TMP}"
    make -j"$(nproc)" -f make_win32_llvm.mak TARGET_ARCH="${SWT_ARCH}" OUTPUT_DIR="${OUTPUT_DIR}" clean install
  )

  echo "=== [Win32 ${SWT_ARCH}] Verifying PE32+ DLL headers & JNI exports ==="
  for dll in "${OUTPUT_DIR}"/swt-*win32-*.dll; do
    file "${dll}"
    EXPORT_COUNT="$(llvm-readobj --coff-exports "${dll}" | grep -c "Name:" || true)"
    echo "  -> $(basename "${dll}"): ${EXPORT_COUNT} exported symbols"
  done
done
