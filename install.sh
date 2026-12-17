#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -P "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
INSTALL_BIN="${HOME}/.local/bin"
INSTALL_SHARE="${HOME}/.local/share/pixel"
JAR_NAME="pixel-0.1.0.jar"

if [[ "${1:-}" == "--uninstall" ]]; then
    rm -f "${INSTALL_BIN}/pixel"
    rm -rf "${INSTALL_SHARE}"
    echo "PIXEL uninstalled from ${INSTALL_BIN} and ${INSTALL_SHARE}."
    echo "User data in ${HOME}/.pixel was preserved. Remove it manually if desired."
    exit 0
fi

if [[ ! -f "${SCRIPT_DIR}/target/${JAR_NAME}" ]]; then
    echo "Building ${JAR_NAME}..."
    (cd "${SCRIPT_DIR}" && ./mvnw clean package -DskipTests)
fi

mkdir -p "${INSTALL_BIN}" "${INSTALL_SHARE}"
cp "${SCRIPT_DIR}/target/${JAR_NAME}" "${INSTALL_SHARE}/${JAR_NAME}"
cp "${SCRIPT_DIR}/pixel" "${INSTALL_BIN}/pixel"
chmod +x "${INSTALL_BIN}/pixel"

echo "PIXEL installed!"
echo "  Binary : ${INSTALL_BIN}/pixel"
echo "  JAR    : ${INSTALL_SHARE}/${JAR_NAME}"
echo "  Data   : ${HOME}/.pixel/pixel.db"
echo "Ensure ${INSTALL_BIN} is in your PATH, then run: pixel"
