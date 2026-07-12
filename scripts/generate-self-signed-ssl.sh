#!/usr/bin/env bash
# Generate a self-signed certificate for local HTTPS testing (not for public prod).
# Usage: DOMAIN=localhost ./scripts/generate-self-signed-ssl.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DOMAIN="${DOMAIN:-localhost}"
DIR="$ROOT/docker/certbot/conf/live/$DOMAIN"

mkdir -p "$DIR"
openssl req -x509 -nodes -newkey rsa:2048 -days 365 \
  -keyout "$DIR/privkey.pem" \
  -out "$DIR/fullchain.pem" \
  -subj "/CN=$DOMAIN/O=Clinique Atlas Sante DEV/C=MA"

# chain.pem optional for some tools
cp "$DIR/fullchain.pem" "$DIR/chain.pem" 2>/dev/null || true

echo "Self-signed cert written to: $DIR"
echo "  fullchain.pem + privkey.pem"
echo "Start prod compose with DOMAIN=$DOMAIN (browser will warn — expected)."
