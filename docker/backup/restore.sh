#!/usr/bin/env bash
# =============================================================================
# Restore a gzipped mysqldump into HMS MySQL.
# Usage:
#   ./restore.sh /backups/hms_hms_20260101T020000Z.sql.gz
#   docker compose run --rm db-backup /backup/restore.sh /backups/file.sql.gz
# =============================================================================
set -euo pipefail

MYSQL_HOST="${MYSQL_HOST:-mysql}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-${MYSQL_ROOT_PASSWORD:-}}"
MYSQL_DATABASE="${MYSQL_DATABASE:-hms}"

DUMP="${1:-}"
if [[ -z "$DUMP" || ! -f "$DUMP" ]]; then
  echo "Usage: $0 <dump.sql.gz>"
  echo "Available dumps in /backups:"
  ls -lah /backups/*.sql.gz 2>/dev/null || true
  exit 1
fi

if [[ -z "$MYSQL_PASSWORD" ]]; then
  echo "ERROR: MYSQL_PASSWORD or MYSQL_ROOT_PASSWORD required"
  exit 1
fi

echo "WARNING: This will overwrite data in database '${MYSQL_DATABASE}' on ${MYSQL_HOST}."
echo "Dump: $DUMP"
if [[ "${RESTORE_CONFIRM:-}" != "yes" ]]; then
  echo "Set RESTORE_CONFIRM=yes to proceed (safety guard)."
  exit 2
fi

echo "Restoring…"
gunzip -c "$DUMP" | mysql \
  --host="$MYSQL_HOST" \
  --port="$MYSQL_PORT" \
  --user="$MYSQL_USER" \
  --password="$MYSQL_PASSWORD" \
  "$MYSQL_DATABASE"

echo "Restore complete."
