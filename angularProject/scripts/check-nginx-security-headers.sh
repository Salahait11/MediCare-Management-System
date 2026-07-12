#!/usr/bin/env sh
# Validate that nginx.conf declares required security headers (CI / local).
set -eu
CONF="${1:-nginx.conf}"
if [ ! -f "$CONF" ]; then
  CONF="$(dirname "$0")/../nginx.conf"
fi

echo "Checking security headers in: $CONF"
missing=0
for needle in \
  "X-Frame-Options" \
  "X-Content-Type-Options" \
  "Content-Security-Policy" \
  "Referrer-Policy" \
  "Permissions-Policy" \
  "Strict-Transport-Security" \
  "Cross-Origin-Opener-Policy" \
  "server_tokens off"
do
  if grep -q "$needle" "$CONF"; then
    echo "  OK  $needle"
  else
    echo "  MISSING  $needle"
    missing=1
  fi
done

if [ "$missing" -ne 0 ]; then
  echo "FAIL: nginx security headers incomplete"
  exit 1
fi
echo "PASS: required security headers present"
