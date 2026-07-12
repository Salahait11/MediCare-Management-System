#!/usr/bin/env bash
# Long-running backup scheduler (interval-based cron substitute).
# BACKUP_INTERVAL_SECONDS default = 86400 (daily)
# BACKUP_ON_START=true runs a dump immediately at container start.
set -euo pipefail

INTERVAL="${BACKUP_INTERVAL_SECONDS:-86400}"
ON_START="${BACKUP_ON_START:-true}"

echo "[db-backup] scheduler started (interval=${INTERVAL}s, on_start=${ON_START})"

if [[ "$ON_START" == "true" || "$ON_START" == "1" ]]; then
  /backup/backup.sh || echo "[db-backup] WARN: initial backup failed (will retry later)"
fi

while true; do
  sleep "$INTERVAL"
  /backup/backup.sh || echo "[db-backup] WARN: scheduled backup failed"
done
