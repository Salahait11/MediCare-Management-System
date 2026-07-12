# Compte rendu — Correctif P0 : Headers sécurité Nginx

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Headers sécu Nginx absents — Moyenne / P0 (XSS / clickjacking) |
| **Statut** | **Corrigé** |

---

## 1. Problème

`angularProject/nginx.conf` exposait la SPA **sans** headers de défense navigateur :

- pas de **CSP** → XSS plus impactant
- pas de **X-Frame-Options** / `frame-ancestors` → clickjacking
- pas de **nosniff**, **Referrer-Policy**, **Permissions-Policy**
- pas de **HSTS** (préparation HTTPS)
- `Server` version visible

---

## 2. Solution

Fichier : [`angularProject/nginx.conf`](../angularProject/nginx.conf)

| Header | Valeur | Rôle |
|--------|--------|------|
| `X-Frame-Options` | `DENY` | Clickjacking |
| `Content-Security-Policy` | voir ci-dessous | XSS / sources autorisées |
| `X-Content-Type-Options` | `nosniff` | MIME sniffing |
| `Referrer-Policy` | `strict-origin-when-cross-origin` | Fuite d’URL |
| `Permissions-Policy` | camera/mic/geo… désactivés | Surface API navigateur |
| `Cross-Origin-Opener-Policy` | `same-origin` | Isolation fenêtres |
| `Cross-Origin-Resource-Policy` | `same-site` | Isolation ressources |
| `Strict-Transport-Security` | `max-age=31536000; includeSubDomains` | HSTS (effectif en HTTPS) |
| `server_tokens` | `off` | Masque version Nginx |
| `X-XSS-Protection` | `0` | Désactive filtre legacy (CSP prioritaire) |

### CSP (SPA) — résumée

```
default-src 'self'
script-src 'self'
style-src 'self' 'unsafe-inline' https://fonts.googleapis.com
font-src 'self' data: https://fonts.gstatic.com
img-src 'self' data: blob: https://images.unsplash.com
connect-src 'self'
frame-ancestors 'none'
object-src 'none'
base-uri 'self'
form-action 'self'
```

**Pourquoi ces exceptions :**

- `unsafe-inline` styles → Angular / PrimeNG
- Google Fonts → `index.html` (Inter)
- Unsplash → pages publiques home / départements
- `connect-src 'self'` → API same-origin via proxy `/api` (cookies HttpOnly)

### API `/api/`

CSP stricte `default-src 'none'` + `Cache-Control: no-store` (réponses JSON).

### Héritage Nginx

Les `location` qui définissent déjà `add_header` (cache i18n, index.html, proxy) **répètent** les headers sécu — comportement Nginx standard.

---

## 3. Vérifications

### Script

```bash
cd angularProject
sh scripts/check-nginx-security-headers.sh nginx.conf
# ou: npm run check:nginx
```

### CI

Job `frontend-build` dans `.github/workflows/ci.yml` exécute le check avant le build Angular.

### Test JUnit

`NginxSecurityHeadersConfigTest` lit `angularProject/nginx.conf` et assert les directives.

```bash
mvn "-Dtest=NginxSecurityHeadersConfigTest" test
```

### Manuel (après rebuild frontend)

```bash
docker compose up --build -d frontend
curl -sI http://localhost:4200/ | findstr /I "X-Frame Content-Security X-Content Strict-Transport"
```

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Headers sécu Nginx | Absents | **Présents** |
| CSP | Non | **Oui** (SPA + API) |
| Clickjacking | Ouvert | **DENY / frame-ancestors none** |
| Item #16 | Ouvert | **Corrigé** |
| Sécurité (note) | 7,5 | **8,0 / 10** |
| Global | 81 | **82 / 100** |

---

## 5. Phrase soutenance (20 s)

> « Nginx ne renvoyait aucun header de sécurité. Nous avons ajouté CSP, X-Frame-Options DENY, nosniff, Referrer-Policy, Permissions-Policy et HSTS, avec un contrôle automatique en CI pour ne pas les perdre. »

---

## 6. Suite

- Terminer **SSL/TLS** (#17) pour que HSTS soit réellement appliqué par les navigateurs
- Restreindre CSP `img-src` quand les images Unsplash seront en assets locaux
- Retirer `unsafe-inline` styles si migration vers nonces Angular stricte

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
