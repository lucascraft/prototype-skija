#!/usr/bin/env bash
# Cross-compiles SWT Win32 JNI libraries (.dll) for win32.x86_64 and win32.aarch64
# inside a native linux/arm64 (or host-arch) Docker container using LLVM clang-cl + xwin.
set -euo pipefail

export PATH="/Applications/Docker.app/Contents/Resources/bin:/opt/homebrew/bin:/usr/local/bin:${PATH}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

ARCH_LIST=("$@")
if [[ ${#ARCH_LIST[@]} -eq 0 ]]; then
  ARCH_LIST=(x86_64 aarch64)
fi

IMAGE_TAG="swt-skija-win32-cross:latest"
echo "=== Building Docker image ${IMAGE_TAG} ==="
docker build \
  -t "${IMAGE_TAG}" \
  -f "${SCRIPT_DIR}/Dockerfile.win32-msvc" \
  "${SCRIPT_DIR}"

echo "=== Running SWT Win32 cross-build (${ARCH_LIST[*]}) inside ${IMAGE_TAG} ==="
docker run --rm \
  -v "${REPO_ROOT}:/workspace" \
  "${IMAGE_TAG}" "${ARCH_LIST[@]}"
