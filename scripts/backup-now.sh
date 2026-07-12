#!/usr/bin/env bash
# One-shot MySQL backup (local or prod compose).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

COMPOSE=(docker compose)
if [[ -f docker-compose.prod.yml ]] && [[ "${USE_PROD_COMPOSE:-0}" == "1" ]]; then
  COMPOSE=(docker compose -f docker-compose.yml -f docker-compose.prod.yml)
fi

echo "==> Running one-shot db-backup…"
"${COMPOSE[@]}" run --rm --no-deps db-backup /backup/backup.sh
echo "==> Done. Files in ./backups (or named volume)."
