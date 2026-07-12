#!/usr/bin/env bash
# =============================================================================
# Issue a Let's Encrypt certificate for Clinique Atlas Santé (Docker).
#
# Prerequisites:
#   - Public DNS A/AAAA record for DOMAIN → this server
#   - Ports 80 (and later 443) open on the firewall
#   - .env with DOMAIN, CERTBOT_EMAIL, JWT_SECRET, MySQL passwords, CORS…
#
# Usage (from repo root):
#   chmod +x scripts/init-letsencrypt.sh
#   ./scripts/init-letsencrypt.sh
#
# Staging (test, no rate limits):
#   CERTBOT_STAGING=1 ./scripts/init-letsencrypt.sh
# =============================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if [[ -f .env ]]; then
  # shellcheck disable=SC1091
  set -a; source .env; set +a
fi

DOMAIN="${DOMAIN:-}"
EMAIL="${CERTBOT_EMAIL:-}"
STAGING="${CERTBOT_STAGING:-0}"
COMPOSE="docker compose -f docker-compose.yml -f docker-compose.prod.yml"

if [[ -z "$DOMAIN" || -z "$EMAIL" ]]; then
  echo "ERROR: Set DOMAIN and CERTBOT_EMAIL in .env (see .env.example)."
  exit 1
fi

echo "==> Domain: $DOMAIN"
echo "==> Email:  $EMAIL"
echo "==> Staging: $STAGING"

mkdir -p docker/certbot/conf docker/certbot/www

# 1) Bootstrap HTTP-only so ACME challenge works before certs exist
echo "==> Starting stack with HTTP bootstrap config…"
export NGINX_CONF_OVERRIDE=bootstrap
$COMPOSE up -d mysql backend
$COMPOSE up -d --no-deps frontend

echo "==> Waiting for frontend HTTP…"
for i in $(seq 1 30); do
  if curl -fsS "http://127.0.0.1/.well-known/acme-challenge/" >/dev/null 2>&1 \
     || curl -fsS -o /dev/null -w "%{http_code}" "http://127.0.0.1/" | grep -qE '200|301|302|404'; then
    break
  fi
  sleep 2
done

# 2) Request certificate
STAGING_ARG=()
if [[ "$STAGING" == "1" || "$STAGING" == "true" ]]; then
  STAGING_ARG=(--staging)
  echo "==> Using Let's Encrypt STAGING (not trusted by browsers)"
fi

echo "==> Requesting certificate via webroot…"
$COMPOSE run --rm --entrypoint certbot certbot certonly \
  --webroot -w /var/www/certbot \
  "${STAGING_ARG[@]}" \
  --email "$EMAIL" \
  --agree-tos \
  --no-eff-email \
  --force-renewal \
  -d "$DOMAIN"

# 3) Switch to full TLS nginx config and reload
echo "==> Enabling TLS nginx config and restarting frontend…"
unset NGINX_CONF_OVERRIDE
export NGINX_CONF_OVERRIDE=tls
$COMPOSE up -d --force-recreate --no-deps frontend

echo "==> Done."
echo "    Open: https://$DOMAIN"
echo "    Renew: docker compose -f docker-compose.yml -f docker-compose.prod.yml run --rm certbot renew"
echo "    Then:  docker compose -f docker-compose.yml -f docker-compose.prod.yml exec frontend nginx -s reload"
