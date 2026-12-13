#!/usr/bin/env bash
# Builds SWT Linux GTK3 + GTK4 JNI libraries (.so) inside multi-arch AlmaLinux 9 Docker containers.
set -euo pipefail

export PATH="/Applications/Docker.app/Contents/Resources/bin:/opt/homebrew/bin:/usr/local/bin:${PATH}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

ARCH_LIST=("$@")
if [[ ${#ARCH_LIST[@]} -eq 0 ]]; then
  ARCH_LIST=(aarch64 x86_64)
fi

for ARCH in "${ARCH_LIST[@]}"; do
  case "${ARCH}" in
    aarch64|arm64)
      SWT_ARCH="aarch64"
      DOCKER_PLATFORM="linux/arm64"
      ;;
    x86_64|amd64)
      SWT_ARCH="x86_64"
      DOCKER_PLATFORM="linux/amd64"
      ;;
    ppc64le)
      SWT_ARCH="ppc64le"
      DOCKER_PLATFORM="linux/ppc64le"
      ;;
    *)
      echo "ERROR: Unsupported Linux arch '${ARCH}'" >&2
      exit 1
      ;;
  esac

  IMAGE_TAG="swt-skija-linux-gtk:${SWT_ARCH}"
  echo "=== Building Docker image ${IMAGE_TAG} (${DOCKER_PLATFORM}) ==="
  docker buildx build \
    --platform "${DOCKER_PLATFORM}" \
    --load \
    -t "${IMAGE_TAG}" \
    -f "${SCRIPT_DIR}/Dockerfile.linux-gtk" \
    "${SCRIPT_DIR}"

  echo "=== Running SWT GTK3+GTK4 native build inside ${IMAGE_TAG} ==="
  docker run --rm \
    --platform "${DOCKER_PLATFORM}" \
    -v "${REPO_ROOT}:/workspace" \
    "${IMAGE_TAG}" "${SWT_ARCH}"
done
