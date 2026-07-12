# Generate a self-signed certificate for local HTTPS testing (Windows).
# Usage: .\scripts\generate-self-signed-ssl.ps1 -Domain localhost
param(
    [string]$Domain = "localhost"
)

$Root = Split-Path -Parent $PSScriptRoot
$Dir = Join-Path $Root "docker\certbot\conf\live\$Domain"
New-Item -ItemType Directory -Force -Path $Dir | Out-Null

$Key = Join-Path $Dir "privkey.pem"
$Cert = Join-Path $Dir "fullchain.pem"

# Prefer OpenSSL if available
$openssl = Get-Command openssl -ErrorAction SilentlyContinue
if ($openssl) {
    & openssl req -x509 -nodes -newkey rsa:2048 -days 365 `
        -keyout $Key -out $Cert `
        -subj "/CN=$Domain/O=Clinique Atlas Sante DEV/C=MA"
    Write-Host "Self-signed cert (OpenSSL) → $Dir"
    exit 0
}

# Fallback: .NET self-signed (export PEM-like files for nginx may need OpenSSL)
Write-Host "OpenSSL not found. Install OpenSSL or Git Bash, then re-run."
Write-Host "Or: choco install openssl"
exit 1
