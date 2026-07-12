# Compte rendu — Correctif P1 : Pas de backup → mysqldump + cron + offsite

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Pas de backup — Haute (prod) / P1 (perte données) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- Volume MySQL Docker **sans job de sauvegarde**
- Perte possible : crash disque, `docker compose down -v`, erreur humaine
- Pas de rétention ni copie **offsite** documentée

---

## 2. Solution

### Service `db-backup`

| Élément | Détail |
|---------|--------|
| Image | `docker/backup/Dockerfile` (MySQL 8 client + rsync) |
| Dump | `mysqldump --single-transaction` + **gzip** |
| Stockage local | `./backups/` (gitignored) |
| Rétention | `BACKUP_RETENTION_DAYS` (14 local / 30 prod) |
| Planification | boucle `BACKUP_INTERVAL_SECONDS` (défaut **86400** = 1 j) |
| Manifeste | `.manifest.txt` (taille, horodatage UTC) |
| Latest | symlink/copie `*_latest.sql.gz` |

### Commandes

```bash
# Activer le service (dev)
docker compose --profile backup up -d --build db-backup

# Dump immédiat
./scripts/backup-now.sh
# Windows: .\scripts\backup-now.ps1

# Restore (ATTENTION : écrase la base)
RESTORE_CONFIRM=yes ./scripts/restore-backup.sh backups/hms_hms_XXXX.sql.gz
```

Production (toujours actif avec compose prod) :

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
# inclut db-backup + images volume
```

### Offsite (au choix)

Configurer dans `.env` **un** des hooks :

| Variable | Exemple |
|----------|---------|
| `BACKUP_S3_URI` | `s3://bucket/hms-backups` (nécessite `aws` CLI dans l’image ou sidecar) |
| `BACKUP_RCLONE_REMOTE` | `b2:hms-backups` |
| `BACKUP_RSYNC_TARGET` | `backup@offsite:/var/backups/hms` |

**Cron hôte** (recommandé si outils cloud hors conteneur) :

```cron
# Tous les jours 03:15 — pousser ./backups vers offsite
15 3 * * * rsync -az /opt/hms/backups/ backup@offsite:/var/backups/hms/
```

Ou AWS :

```cron
15 3 * * * aws s3 sync /opt/hms/backups/ s3://my-bucket/hms-backups/ --storage-class STANDARD_IA
```

### Contenu du dump

- Base `${MYSQL_DATABASE}` (tables métier + Flyway + refresh_tokens + audit)
- Option prod : archive tar des **images uploadées** (`backend_images`)

### Sécurité

- Dumps **gitignored** (`backups/`, `*.sql.gz`) — données patients
- Accès MySQL via réseau Docker interne (`MYSQL_HOST=mysql`)
- Root password uniquement via env / secrets

---

## 3. Tests

```bash
mvn "-Dtest=BackupScriptsTest" test
```

Vérifie présence de `backup.sh` / `restore.sh` / `mysqldump` / hooks offsite / service compose.

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Backup automatisé | Non | **Oui** (mysqldump + schedule) |
| Rétention | Non | **14–30 j** |
| Offsite | Non | **Hooks S3/rclone/rsync + cron hôte** |
| Item #18 | Ouvert | **Corrigé** |
| DevOps | 7,5 | **8,0 / 10** |
| Production | 7,0 | **7,5 / 10** |
| Global | 84 | **85 / 100** |

---

## 5. Phrase soutenance (20 s)

> « Il n’y avait aucun backup. Nous avons un conteneur qui fait un mysqldump compressé chaque jour, avec rétention configurable et des hooks pour pousser les dumps hors site via rsync, S3 ou rclone. »

---

## 6. Suite

- Tester restore sur un environnement staging chaque trimestre
- Chiffrer les dumps at-rest (`gpg -c`) avant offsite
- PITR / binlogs MySQL si RPO &lt; 24 h requis
- Backup MinIO/S3 versioning + Object Lock (conformité)

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
