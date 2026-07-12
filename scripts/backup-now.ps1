# One-shot MySQL backup (Windows PowerShell)
param(
    [switch]$Prod
)
$Root = Split-Path -Parent $PSScriptRoot
Set-Location $Root

if ($Prod) {
    docker compose -f docker-compose.yml -f docker-compose.prod.yml run --rm --no-deps db-backup /backup/backup.sh
} else {
    docker compose run --rm --no-deps db-backup /backup/backup.sh
}
Write-Host "Done. Check ./backups"
