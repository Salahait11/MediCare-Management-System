#!/usr/bin/env bash
# Restore a dump into the running MySQL container.
# Usage: ./scripts/restore-backup.sh backups/hms_hms_XXXX.sql.gz
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

DUMP="${1:-}"
if [[ -z "$DUMP" ]]; then
  echo "Usage: $0 <path-to-dump.sql.gz>"
  ls -lah backups/*.sql.gz 2>/dev/null || true
  exit 1
fi

# Resolve host path → container path if under ./backups
if [[ "$DUMP" != /* ]]; then
  DUMP_ABS="$(cd "$(dirname "$DUMP")" && pwd)/$(basename "$DUMP")"
else
  DUMP_ABS="$DUMP"
fi

if [[ ! -f "$DUMP_ABS" ]]; then
  echo "File not found: $DUMP_ABS"
  exit 1
fi

BASENAME="$(basename "$DUMP_ABS")"
# Copy into the backups volume mount used by db-backup
mkdir -p backups
cp -f "$DUMP_ABS" "backups/$BASENAME"

echo "Restoring backups/$BASENAME (RESTORE_CONFIRM=yes)…"
docker compose run --rm --no-deps \
  -e RESTORE_CONFIRM=yes \
  db-backup /backup/restore.sh "/backups/$BASENAME"

echo "Restore finished. Restart backend if needed: docker compose restart backend"
