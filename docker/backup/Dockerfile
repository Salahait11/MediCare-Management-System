# Lightweight image: mysqldump client + optional offsite tools (rsync, rclone stub-friendly)
FROM mysql:8.0

USER root

# rsync for offsite; ca-certificates for HTTPS tools if aws/rclone mounted later
RUN microdnf install -y rsync ca-certificates findutils gzip tar \
    && microdnf clean all \
    || (apt-get update && apt-get install -y --no-install-recommends rsync ca-certificates findutils gzip tar \
        && rm -rf /var/lib/apt/lists/*)

COPY backup.sh restore.sh entrypoint.sh /backup/
RUN chmod +x /backup/backup.sh /backup/restore.sh /backup/entrypoint.sh \
    && mkdir -p /backups

ENV BACKUP_DIR=/backups \
    BACKUP_RETENTION_DAYS=14 \
    BACKUP_INTERVAL_SECONDS=86400 \
    BACKUP_ON_START=true \
    MYSQL_HOST=mysql \
    MYSQL_PORT=3306

VOLUME ["/backups"]

ENTRYPOINT ["/backup/entrypoint.sh"]
