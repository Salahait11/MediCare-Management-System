# Compte rendu — Correctif P1 : SSL absent → Let’s Encrypt / TLS

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | SSL absent — Haute (prod) / P1 (MITM) |
| **Statut** | **Corrigé** (stack TLS + procédure LE) |

---

## 1. Problème

- Nginx en **HTTP only** (`listen 80`)
- Cookies JWT / sessions exposés au MITM hors LAN
- HSTS ajouté précédemment **ineffectif** sans HTTPS
- Pas de procédure certbot / renouvellement

---

## 2. Solution

### Architecture prod

```
Internet
   │  :80  → redirect 301 → HTTPS
   │  :443 TLS (Let’s Encrypt)
   ▼
┌─────────────────────┐
│  frontend (Nginx)   │  SPA + headers sécu + HSTS
│  ACME webroot       │
└──────────┬──────────┘
           │ /api  X-Forwarded-Proto: https
           ▼
┌─────────────────────┐
│  backend Spring     │  profile prod, cookies Secure
└──────────┬──────────┘
           ▼
         MySQL (réseau interne only)
```

### Fichiers

| Fichier | Rôle |
|---------|------|
| `docker/nginx/default.conf.template` | HTTP→HTTPS + `listen 443 ssl` + ACME |
| `docker/nginx/ssl-params.conf` | TLS 1.2/1.3, ciphers, OCSP |
| `docker/nginx/nginx.bootstrap.conf` | HTTP seul (1ʳᵉ émission cert) |
| `docker-compose.prod.yml` | Ports 80/443, volumes certbot, cookies Secure |
| `scripts/init-letsencrypt.sh` | Émission LE automatisée |
| `scripts/generate-self-signed-ssl.sh` (+ `.ps1`) | HTTPS local de test |

### Compose prod

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

- Backend / MySQL : **pas de ports publics**
- Frontend : **80 + 443**
- `JWT_COOKIE_SECURE=true`
- `SERVER_FORWARD_HEADERS_STRATEGY=framework` (proxy trust)
- Certs montés : `./docker/certbot/conf` → `/etc/letsencrypt`

### Variables `.env`

```env
DOMAIN=clinique.example.ma
CERTBOT_EMAIL=admin@example.ma
CORS_ALLOWED_ORIGINS=https://clinique.example.ma
JWT_SECRET=...   # openssl rand -base64 48
MYSQL_ROOT_PASSWORD=...
MYSQL_PASSWORD=...
```

### Première émission Let’s Encrypt

```bash
# DNS A/AAAA doit pointer vers le serveur ; ports 80/443 ouverts
chmod +x scripts/init-letsencrypt.sh
./scripts/init-letsencrypt.sh

# Test sans rate-limit LE :
CERTBOT_STAGING=1 ./scripts/init-letsencrypt.sh
```

### Renouvellement

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml run --rm certbot
docker compose -f docker-compose.yml -f docker-compose.prod.yml exec frontend nginx -s reload
```

Cron exemple (serveur Linux) :

```cron
0 3 * * * cd /opt/hms && docker compose -f docker-compose.yml -f docker-compose.prod.yml run --rm certbot renew --quiet && docker compose -f docker-compose.yml -f docker-compose.prod.yml exec -T frontend nginx -s reload
```

### HTTPS local (self-signed)

```bash
DOMAIN=localhost ./scripts/generate-self-signed-ssl.sh
# .env : DOMAIN=localhost  CORS_ALLOWED_ORIGINS=https://localhost
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
# Navigateur : avertissement certificat (normal)
```

### Spring prod

`application-prod.properties` :

- `security.jwt.cookie.secure=true`
- `server.forward-headers-strategy=framework`

---

## 3. Tests

```bash
mvn "-Dtest=NginxSecurityHeadersConfigTest" test
```

| Test | Contenu |
|------|---------|
| Headers SPA | CSP / XFO… (existant) |
| **Prod TLS template** | `listen 443 ssl`, ACME, redirect, LE path |
| **ssl-params** | TLS 1.2 + 1.3 |

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| TLS | Absent | **Nginx 443 + LE** |
| MITM (prod) | Haute | **Atténué** (HTTPS + HSTS) |
| Cookies Secure | Optionnel | **Forcé en prod** |
| Item #17 | Ouvert | **Corrigé** |
| DevOps | 6,5 | **7,5 / 10** |
| Global | 82 | **84 / 100** |

---

## 5. Phrase soutenance (20 s)

> « L’appli tournait en HTTP. Nous avons branché Nginx en TLS avec Let’s Encrypt, redirection 80→443, HSTS, cookies Secure, et un script d’émission/renouvellement certbot dans Docker Compose. »

---

## 6. Suite

- Automatiser le cron renew dans un conteneur `ofelia` / systemd timer
- HTTP/3 (QUIC) si besoin
- Certificat wildcard multi-sous-domaines
- WAF / rate-limit au reverse proxy

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
