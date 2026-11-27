#!/usr/bin/env bash
set -Eeuo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
ENV_FILE="${SCRIPT_DIR}/.env"

fail() {
  echo "Error: $*" >&2
  exit 1
}

command -v docker >/dev/null 2>&1 || fail "Docker debe estar instalado."
docker compose version >/dev/null 2>&1 || fail "Docker Compose v2 debe estar disponible."

if [[ -z "${GEMINI_API_KEY:-}" ]]; then
  [[ -f "${ENV_FILE}" ]] || fail "Cree ${ENV_FILE} y configure GEMINI_API_KEY."
  if grep -Eq '^GEMINI_API_KEY=(|REEMPLACE_CON_SU_CLAVE_DE_GOOGLE_AI_STUDIO)$' "${ENV_FILE}"; then
    fail "Configure una GEMINI_API_KEY válida en ${ENV_FILE}."
  fi
fi

echo "Compilando el proyecto..."
cd "${PROJECT_DIR}"
chmod +x mvnw
./mvnw clean package

echo "Construyendo la imagen Docker..."
cd "${SCRIPT_DIR}"
docker compose -f docker-compose.yml build

echo "Levantando el servicio..."
docker compose -f docker-compose.yml up -d --no-build --force-recreate

echo "Servicio disponible en http://localhost:8080"
docker compose -f docker-compose.yml ps
