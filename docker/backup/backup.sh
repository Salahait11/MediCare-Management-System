#!/usr/bin/env bash
# =============================================================================
# Clinique Atlas Santé — MySQL logical backup (mysqldump)
# Runs inside the db-backup container or via: docker compose run --rm db-backup
# =============================================================================
set -euo pipefail

MYSQL_HOST="${MYSQL_HOST:-mysql}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-${MYSQL_ROOT_PASSWORD:-}}"
MYSQL_DATABASE="${MYSQL_DATABASE:-hms}"

BACKUP_DIR="${BACKUP_DIR:-/backups}"
RETENTION_DAYS="${BACKUP_RETENTION_DAYS:-14}"
TIMESTAMP="$(date -u +%Y%m%dT%H%M%SZ)"
PREFIX="${BACKUP_PREFIX:-hms}"
FILENAME="${PREFIX}_${MYSQL_DATABASE}_${TIMESTAMP}.sql.gz"
FILEPATH="${BACKUP_DIR}/${FILENAME}"
MANIFEST="${BACKUP_DIR}/${PREFIX}_${MYSQL_DATABASE}_${TIMESTAMP}.manifest.txt"

# Optional offsite (set in .env — none required for local retention)
BACKUP_S3_URI="${BACKUP_S3_URI:-}"           # e.g. s3://my-bucket/hms-backups
BACKUP_RCLONE_REMOTE="${BACKUP_RCLONE_REMOTE:-}" # e.g. remote:hms-backups
BACKUP_RSYNC_TARGET="${BACKUP_RSYNC_TARGET:-}"   # e.g. backup@offsite:/data/hms
BACKUP_HOOK="${BACKUP_HOOK:-}"                   # custom script path

log() { echo "[backup $(date -u +%Y-%m-%dT%H:%M:%SZ)] $*"; }

if [[ -z "$MYSQL_PASSWORD" ]]; then
  log "ERROR: MYSQL_PASSWORD or MYSQL_ROOT_PASSWORD is required"
  exit 1
fi

mkdir -p "$BACKUP_DIR"

log "Dumping database '${MYSQL_DATABASE}' from ${MYSQL_HOST}:${MYSQL_PORT}…"

# Logical dump: single-transaction for InnoDB consistency, routines/triggers, gzip
# shellcheck disable=SC2086
mysqldump \
  --host="$MYSQL_HOST" \
  --port="$MYSQL_PORT" \
  --user="$MYSQL_USER" \
  --password="$MYSQL_PASSWORD" \
  --single-transaction \
  --quick \
  --routines \
  --triggers \
  --events \
  --hex-blob \
  --default-character-set=utf8mb4 \
  --set-gtid-purged=OFF \
  "$MYSQL_DATABASE" \
  | gzip -c > "$FILEPATH"

SIZE="$(wc -c < "$FILEPATH" | tr -d ' ')"
if [[ "$SIZE" -lt 100 ]]; then
  log "ERROR: dump file too small (${SIZE} bytes) — abort"
  rm -f "$FILEPATH"
  exit 1
fi

{
  echo "database=${MYSQL_DATABASE}"
  echo "host=${MYSQL_HOST}"
  echo "created_utc=${TIMESTAMP}"
  echo "file=${FILENAME}"
  echo "bytes=${SIZE}"
  echo "tool=mysqldump+gzip"
  echo "app=clinique-atlas-sante-hms"
} > "$MANIFEST"

log "OK local: ${FILEPATH} (${SIZE} bytes)"

# ---- Optional: backup uploaded images (avatars) if volume mounted ----
IMAGES_DIR="${IMAGES_DIR:-}"
if [[ -n "$IMAGES_DIR" && -d "$IMAGES_DIR" ]]; then
  IMG_FILE="${BACKUP_DIR}/${PREFIX}_images_${TIMESTAMP}.tar.gz"
  tar -czf "$IMG_FILE" -C "$IMAGES_DIR" . 2>/dev/null || log "WARN: images archive skipped"
  if [[ -f "$IMG_FILE" ]]; then
    log "OK images: ${IMG_FILE}"
  fi
fi

# ---- Retention (local) ----
if [[ "$RETENTION_DAYS" =~ ^[0-9]+$ ]] && [[ "$RETENTION_DAYS" -gt 0 ]]; then
  log "Pruning dumps older than ${RETENTION_DAYS} days in ${BACKUP_DIR}…"
  find "$BACKUP_DIR" -type f \( -name "${PREFIX}_*.sql.gz" -o -name "${PREFIX}_*.manifest.txt" -o -name "${PREFIX}_images_*.tar.gz" \) \
    -mtime "+${RETENTION_DAYS}" -print -delete 2>/dev/null || true
fi

# ---- Offsite hooks (best-effort; failures logged, do not fail local backup) ----
offsite_ok=0

if [[ -n "$BACKUP_S3_URI" ]] && command -v aws >/dev/null 2>&1; then
  log "Uploading to S3: ${BACKUP_S3_URI}/"
  if aws s3 cp "$FILEPATH" "${BACKUP_S3_URI%/}/" && aws s3 cp "$MANIFEST" "${BACKUP_S3_URI%/}/"; then
    offsite_ok=1
    log "OK S3 upload"
  else
    log "WARN: S3 upload failed"
  fi
fi

if [[ -n "$BACKUP_RCLONE_REMOTE" ]] && command -v rclone >/dev/null 2>&1; then
  log "Uploading via rclone → ${BACKUP_RCLONE_REMOTE}"
  if rclone copy "$FILEPATH" "$BACKUP_RCLONE_REMOTE" && rclone copy "$MANIFEST" "$BACKUP_RCLONE_REMOTE"; then
    offsite_ok=1
    log "OK rclone upload"
  else
    log "WARN: rclone upload failed"
  fi
fi

if [[ -n "$BACKUP_RSYNC_TARGET" ]] && command -v rsync >/dev/null 2>&1; then
  log "rsync → ${BACKUP_RSYNC_TARGET}"
  if rsync -az "$FILEPATH" "$MANIFEST" "$BACKUP_RSYNC_TARGET/"; then
    offsite_ok=1
    log "OK rsync"
  else
    log "WARN: rsync failed"
  fi
fi

if [[ -n "$BACKUP_HOOK" && -x "$BACKUP_HOOK" ]]; then
  log "Running custom hook: $BACKUP_HOOK"
  if "$BACKUP_HOOK" "$FILEPATH" "$MANIFEST"; then
    offsite_ok=1
    log "OK hook"
  else
    log "WARN: hook failed"
  fi
fi

if [[ "$offsite_ok" -eq 0 ]]; then
  log "INFO: no offsite target configured or tools missing — local retention only"
  log "      Set BACKUP_S3_URI / BACKUP_RCLONE_REMOTE / BACKUP_RSYNC_TARGET for offsite"
fi

# Write "latest" pointer for ops
ln -sfn "$FILENAME" "${BACKUP_DIR}/${PREFIX}_${MYSQL_DATABASE}_latest.sql.gz" 2>/dev/null || \
  cp -f "$FILEPATH" "${BACKUP_DIR}/${PREFIX}_${MYSQL_DATABASE}_latest.sql.gz"

log "Backup finished successfully"
echo "$FILEPATH"
