# Compte rendu — Correctif P1 : refresh token révocable + rotation

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Refresh non révocable — Haute / P1 |
| **Statut** | **Corrigé et testé** |

---

## 1. Problème

Les refresh tokens étaient des **JWT purs** (signature seule) :

- impossibles à **révoquer** avant expiration (7 jours) ;
- rejouables indéfiniment tant qu’ils sont valides ;
- un vol de cookie refresh = session longue non tuable côté serveur.

---

## 2. Solution

### Store serveur

Table Flyway **`V3__refresh_tokens.sql`** :

| Colonne | Rôle |
|---------|------|
| `token_hash` | SHA-256 du JWT (jamais le token brut) |
| `user_id` | propriétaire |
| `expires_at` | expiration |
| `revoked_at` | révocation |
| `replaced_by_hash` | chaîne de rotation |

### Flux

```
LOGIN
  → génère access + refresh JWT
  → INSERT hash(refresh) actif
  → cookies HttpOnly

REFRESH
  → valide signature JWT
  → charge hash en base
  → si révoqué → REUSE DETECTION → revoke ALL sessions user
  → sinon → revoke ancien + INSERT nouveau hash (rotation)
  → nouveaux cookies

LOGOUT
  → revoke hash du cookie refresh
  → clear cookies

LOGOUT-ALL (authentifié)
  → revoke tous les refresh actifs de l’utilisateur
```

### Composants

| Classe | Rôle |
|--------|------|
| `RefreshToken` | Entité JPA |
| `RefreshTokenRepository` | persist / revokeAll |
| `RefreshTokenService` | hash, store, rotate, reuse detect |
| `AuthService` | intégration login/refresh/logout |
| `AuthRestController` | `/logout` révoque ; `/logout-all` nouveau |

---

## 3. Détection de réutilisation (theft)

Si un refresh **déjà révoqué** est présenté à nouveau :

1. On considère un possible vol / race malveillante
2. **Toutes** les sessions actives de l’utilisateur sont révoquées
3. Le client doit se reconnecter

---

## 4. Tests

```bash
cd projectSpringBoot
mvn "-Dtest=RefreshTokenServiceTest" test
```

**7/7 BUILD SUCCESS**

| Test | Vérifie |
|------|---------|
| hash stable 64 hex | pas de stockage brut |
| store | hash + userId + expires |
| rotation | ancien révoqué + nouveau |
| reuse | revokeAll |
| unknown / expired | refus |

---

## 5. Migration BDD

Au démarrage, Flyway applique :

```text
V3__refresh_tokens.sql
```

Vérifier :

```sql
SELECT * FROM flyway_schema_history;
DESCRIBE refresh_tokens;
```

**Note :** les refresh émis **avant** ce déploiement ne sont pas en base → le prochain `/refresh` échouera → **re-login** requis (comportement attendu).

---

## 6. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Refresh révocable | Non | **Oui** |
| Rotation | Non | **Oui** |
| Reuse detection | Non | **Oui** |
| Sécurité (note) | 7,2 | **7,5 / 10** |
| Global | 67 | **69 / 100** |

---

## 7. Phrase soutenance (25 s)

> « Les refresh tokens n’étaient que des JWT non révocables pendant 7 jours. Nous les stockons désormais sous forme de hash SHA-256, avec rotation à chaque refresh et révocation au logout. En cas de réutilisation d’un token déjà tourné, toutes les sessions de l’utilisateur sont invalidées. »

---

## 8. Suite recommandée

- Job de purge périodique (`deleteExpiredOrRevokedBefore`)
- Limite du nombre de sessions actives par user
- Headers CSP Nginx (anti-XSS complémentaire)

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
