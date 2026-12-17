#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -P "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
INSTALL_BIN="${HOME}/.local/bin"
IMAGE_REF="${PIXEL_IMAGE:-ghcr.io/ankursaini200/pixel:0.1.0-beta}"
VOLUME_NAME="pixel_data"

if [[ "${1:-}" == "--uninstall" ]]; then
    rm -f "${INSTALL_BIN}/pixel"
    echo "PIXEL launcher removed from ${INSTALL_BIN}/pixel."
    echo "Docker volume '${VOLUME_NAME}' and image '${IMAGE_REF}' were preserved."
    echo "To remove them too: docker volume rm ${VOLUME_NAME} && docker rmi ${IMAGE_REF}"
    exit 0
fi

if ! command -v docker >/dev/null 2>&1; then
    echo "Error: Docker is required but was not found in PATH." >&2
    exit 1
fi

if ! docker info >/dev/null 2>&1; then
    echo "Error: Docker daemon is not running or current user lacks permission." >&2
    echo "Start Docker (e.g. sudo systemctl start docker) and try again." >&2
    exit 1
fi

echo "Pulling PIXEL Docker image (${IMAGE_REF})..."
if ! docker pull "${IMAGE_REF}"; then
    echo "Warning: Could not pull ${IMAGE_REF} (offline or registry unavailable)." >&2
    echo "Falling back to local build from ${SCRIPT_DIR}; image may differ from the published release." >&2
    docker build -t "${IMAGE_REF}" "${SCRIPT_DIR}"
fi

echo "Ensuring persistent volume (${VOLUME_NAME}) exists..."
docker volume create "${VOLUME_NAME}" >/dev/null

mkdir -p "${INSTALL_BIN}"
cat > "${INSTALL_BIN}/pixel" <<EOF
#!/usr/bin/env bash
set -euo pipefail

if ! command -v docker >/dev/null 2>&1; then
    echo "Error: Docker is not installed or not in PATH." >&2
    exit 1
fi

exec docker run --rm -it \\
    -v ${VOLUME_NAME}:/data \\
    -e TERM="\${TERM:-xterm-256color}" \\
    -e COLORTERM="\${COLORTERM:-truecolor}" \\
    "${IMAGE_REF}" "\$@"
EOF
chmod +x "${INSTALL_BIN}/pixel"

echo ""
echo "PIXEL installed (Docker-backed, no host Java required)!"
echo "  Command : ${INSTALL_BIN}/pixel"
echo "  Image   : ${IMAGE_REF}"
echo "  Volume  : ${VOLUME_NAME} -> /data/pixel.db"
echo "Ensure ${INSTALL_BIN} is in your PATH, then run: pixel"
