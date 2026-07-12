# Compte rendu — Correctif P0 : secrets JWT / demo & seed production

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Problème #3 — Secrets/default JWT & demo (Haute / P0) |
| **Statut** | **Corrigé et testé** |

---

## 1. Problème

- Secret JWT **hardcodé** dans le dépôt (`HmsPfeMarocDevSecretKeyChangeMeInProduction2026!!`).
- Mot de passe démo `Demo@2026` connu + **affiché en clair dans les logs**.
- `DataSeeder` actif **toujours**, y compris si déployé en prod.
- Healthcheck MySQL avec mot de passe root **en dur** (`-proot`).
- Pas de `.gitignore` pour `.env`.

---

## 2. Solution

### 2.1 JWT — `JwtSecretRules` + `JwtService`

| Mode | `JWT_ALLOW_INSECURE` | Comportement |
|------|----------------------|--------------|
| **Local / demo** | `true` | Secret vide → fallback DEV (warning) ; secrets faibles → warning |
| **Production** | `false` | **Fail-fast** si secret vide, &lt; 32 car., ou valeur bannie (legacy, `changeme`, etc.) |

Génération recommandée :

```bash
openssl rand -base64 48
```

### 2.2 Seed — `DataSeeder`

```java
@ConditionalOnProperty(name = "security.seed.enabled", havingValue = "true")
```

| Propriété | Local | Prod |
|-----------|-------|------|
| `security.seed.enabled` / `SECURITY_SEED_ENABLED` | `true` | **`false`** |
| `security.demo-password` / `DEMO_PASSWORD` | requis si seed | ignoré |
| Log du mot de passe en clair | **Supprimé** | — |

Profil Spring `prod` (`application-prod.properties`) :

- `security.jwt.allow-insecure-defaults=false`
- `security.seed.enabled=false`
- `show-sql=false`
- `ddl-auto=validate` (par défaut)

### 2.3 Docker

| Fichier | Rôle |
|---------|------|
| `docker-compose.yml` | Plus de JWT legacy hardcodé ; seed/JWT via env |
| `docker-compose.prod.yml` | **Override prod** : profile `prod`, seed off, secrets obligatoires |
| `.env.example` | Template documenté |
| `.gitignore` | Ignore `.env` |

Prod :

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

### 2.4 Mot de passe démo local

Ancien : `Demo@2026`  
Nouveau (local only) : **`Demo@2026LocalOnly!`**  
(surchargeable via `DEMO_PASSWORD` dans `.env`)

---

## 3. Fichiers touchés

| Fichier | Action |
|---------|--------|
| `JwtSecretRules.java` | **Nouveau** |
| `JwtService.java` | Validation secret au démarrage |
| `DataSeeder.java` | Conditional + plus de log password |
| `application.properties` | Flags seed / JWT |
| `application-prod.properties` | **Nouveau** |
| `docker-compose.yml` | Env sécurisées |
| `docker-compose.prod.yml` | **Nouveau** |
| `.env.example` | Mis à jour |
| `.gitignore` | **Nouveau** (`.env`) |
| `ScreenShot/Login Information.txt` | Comptes + notes sécu |
| `JwtSecretRulesTest.java` | **8 tests** |
| `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` | #3 → Corrigé |
| `docs/COMPTE-RENDU-FIX-SECRETS-SEED.md` | Ce document |

---

## 4. Tests

```bash
cd projectSpringBoot
mvn "-Dtest=JwtSecretRulesTest,SecureImageStorageTest,UserRegistrationSecurityTest" test
```

| Suite | Résultat |
|-------|----------|
| `JwtSecretRulesTest` | **8/8** |
| `UserRegistrationSecurityTest` | **4/4** |
| `SecureImageStorageTest` | **8/8** |
| **Total** | **20/20 BUILD SUCCESS** |

---

## 5. Action requise sur votre machine

Si vous avez un ancien `.env` :

```powershell
# 1) Régénérer un secret fort
openssl rand -base64 48

# 2) Mettre à jour .env (exemple)
# JWT_SECRET=<sortie openssl>
# JWT_ALLOW_INSECURE=true          # local
# SECURITY_SEED_ENABLED=true       # local
# DEMO_PASSWORD=Demo@2026LocalOnly!

# 3) Rebuild
docker compose up --build -d
```

Pour **production** :

```env
SPRING_PROFILES_ACTIVE=prod
JWT_ALLOW_INSECURE=false
SECURITY_SEED_ENABLED=false
JWT_SECRET=<secret unique fort>
MYSQL_ROOT_PASSWORD=<fort>
MYSQL_PASSWORD=<fort>
```

---

## 6. Impact scores audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Sécurité | 5,5 | **6,0 / 10** |
| Global | 57 | **60 / 100** |
| Production | 4,3 | **4,8 / 10** |
| Problème #3 | Ouvert | **Corrigé** |

---

## 7. Phrase soutenance (25 s)

> « Les secrets JWT et le mot de passe démo étaient hardcodés. Nous bloquons désormais les secrets faibles au démarrage en production, désactivons le seeder hors environnement de démo, ne loguons plus le mot de passe, et fournissons un compose prod qui refuse de démarrer sans JWT_SECRET fort. »

---

## 8. Limites restantes

- Mots de passe MySQL locaux encore faibles par défaut dans `.env.example` (dev only)
- Pas de vault (HashiCorp / cloud KMS) — P2
- Rotation JWT non automatisée

**Prochain P0/P1 recommandé :** ~~Flyway~~ **Fait** — voir `docs/COMPTE-RENDU-FIX-FLYWAY-BASELINE.md`. Suite : headers CSP/HSTS Nginx.

---

*Compte rendu technique — Clinique Atlas Santé / HMS — 2026-07-12*
