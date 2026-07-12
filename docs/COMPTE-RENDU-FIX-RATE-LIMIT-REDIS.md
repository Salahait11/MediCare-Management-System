# Compte rendu — Correctif P2 : Rate-limit mémoire → Redis

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Rate-limit mémoire — Moyenne / P2 (bypass multi-node) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- `LoginRateLimitFilter` stockait les tentatives dans un **`ConcurrentHashMap` local**
- Multi-instances (scale-out) → chaque nœud a son compteur → **bypass** du plafond
- `X-Forwarded-For` toujours lu → spoof IP possible si le backend est joignable directement

---

## 2. Solution

### Abstraction

```
LoginRateLimiter (interface)
├── InMemoryLoginRateLimiter   # dev / mono-JVM
└── RedisLoginRateLimiter      # prod / multi-node
```

### Redis (fenêtre fixe)

```
INCR hms:login:rl:{ip}
EXPIRE key windowMs   # au premier hit
si count > maxAttempts → HTTP 429
```

Clés partagées entre **toutes** les réplicas backend.

### Configuration

| Propriété | Dev | Prod |
|-----------|-----|------|
| `security.rate-limit.backend` | `memory` | `redis` |
| `security.rate-limit.trust-forwarded-headers` | `false` | `true` (derrière Nginx) |
| max / fenêtre | 5 / 60s | idem (env) |

```properties
RATE_LIMIT_BACKEND=redis
RATE_LIMIT_TRUST_FORWARDED=true
REDIS_HOST=redis
```

### Docker

```bash
# Local avec Redis
docker compose --profile redis up -d
# + RATE_LIMIT_BACKEND=redis dans .env
```

`docker-compose.prod.yml` : Redis **toujours** démarré, backend `depends_on` healthy, ports Redis **non exposés**.

### X-Forwarded-For

- **Dev** : IP = `RemoteAddr` uniquement (pas de spoof header)
- **Prod** : trust `X-Forwarded-For` / `X-Real-IP` car seul Nginx atteint le backend

---

## 3. Tests

```bash
mvn "-Dtest=InMemoryLoginRateLimiterTest,RedisLoginRateLimiterTest,LoginRateLimitFilterTest" test
```

| Classe | Couverture |
|--------|------------|
| `InMemoryLoginRateLimiterTest` | plafond + isolation IP |
| `RedisLoginRateLimiterTest` | INCR/EXPIRE mock, blocage, clé |
| `LoginRateLimitFilterTest` | 429, trust forwarded on/off |

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Rate-limit multi-node | Contournable | **Redis partagé** |
| Spoof XFF | Facile | **Trust proxy optionnel** |
| Item #20 | Ouvert | **Corrigé** |
| Item #29 (XFF) | Ouvert | **Partiellement** (trust flag) |
| Sécurité | 8,0 | **8,3 / 10** |
| Global | 86 | **87 / 100** |

---

## 5. Phrase soutenance (20 s)

> « Le rate-limit login était en mémoire, donc inefficace en multi-nœuds. Nous l’avons basculé sur Redis avec un compteur partagé, tout en gardant le mode mémoire pour le dev local. »

---

## 6. Suite

- Sliding window Redis (ZSET) pour lissage plus fin
- Captcha après N échecs
- Lockout compte (email) en plus de l’IP
- Item #29 : liste explicite de trusted proxies

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
