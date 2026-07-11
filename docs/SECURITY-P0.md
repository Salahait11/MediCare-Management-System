# Sécurité P0 — Journal des changements

Date : 2026-07-11  
Objectif : corriger le bloc **4.1 Sécurité (P0 — bloquant)** du document PFE.

---

## Checklist 4.1

| Problème | Solution | Fichiers |
|----------|----------|----------|
| API ouverte (`permitAll` sur `/api/**`) | RBAC par rôle + endpoints publics limités | `SecurityConfig.java` |
| JWT secret volatile | Secret stable via `JWT_SECRET` / `security.jwt.secret` | `JwtService.java`, `application.properties`, `docker-compose.yml` |
| Mot de passe démo faible (`123`) | `Demo@2026` (configurable `DEMO_PASSWORD`) | `DataSeeder.java`, README |
| RoleGuard peu utilisé | `AuthGuard` + `RoleGuard` sur routes sensibles | `app-routing.module.ts`, `role.guard.ts` |
| AuthGuard incomplet | Welcome + dashboards + CRUD protégés | `app-routing.module.ts` |
| Pas de refresh token | Access 15 min + refresh 7 j + endpoint + interceptor | `JwtService`, `AuthService`, FE auth |
| Pas d’audit | Table `audit_logs` + service + API admin | `AuditLog*`, `AuditService` |
| Pas de rate limiting | 5 tentatives / IP / 60 s sur login | `LoginRateLimitFilter.java` |

---

## Endpoints publics (sans JWT)

| Méthode | Chemin | Usage |
|---------|--------|--------|
| POST | `/api/auth/login` | Connexion |
| POST | `/api/auth/refresh` | Renouvellement tokens |
| GET | `/api/health` | Healthcheck Docker |
| POST | `/api/user/saveUser` | Inscription |
| GET | `/api/departments/**` | Landing / liste publique |
| POST | `/api/appointments/save` | RDV depuis le site public |
| GET | `/images/**`, `/imagesDir/**` | Images |

Tout le reste sous `/api/**` exige un **access token** JWT + le **bon rôle**.

---

## Tokens

| Token | Durée par défaut | Usage |
|-------|------------------|--------|
| Access (`jwt` / `accessToken`) | 15 min | Header `Authorization: Bearer …` |
| Refresh (`refreshToken`) | 7 jours | Body `POST /api/auth/refresh` uniquement |

Le frontend stocke les deux et **rafraîchit automatiquement** en cas de 401.

---

## Comptes démo

Mot de passe : **`Demo@2026`**

| Rôle | Email |
|------|--------|
| ADMIN | admin@gmail.com |
| DOCTOR | raju@gmail.com |
| PHARMACIST | pha@gmail.com |
| LAB | rblannk@gmail.com |
| RECEPTIONIST | recep@gmail.com |
| PATIENT | child@gmail.com |

> Seed uniquement si la base est **vide**.  
> Ancien mot de passe `123` : `docker compose down -v` puis rebuild.

---

## Variables d’environnement

Voir `.env.example` :

- `JWT_SECRET`
- `JWT_ACCESS_EXPIRATION_MS`
- `JWT_REFRESH_EXPIRATION_MS`
- `DEMO_PASSWORD`
- `LOGIN_RATE_LIMIT_MAX`
- `LOGIN_RATE_LIMIT_WINDOW_MS`

---

## Vérifications manuelles rapides

```powershell
# 1. Health public
curl http://localhost:8080/api/health

# 2. API protégée sans token → 401/403
curl http://localhost:8080/api/user/findAllUsers

# 3. Login
curl -X POST "http://localhost:8080/api/auth/login?email=admin@gmail.com&password=Demo%402026"

# 4. Avec token (remplacer TOKEN)
curl -H "Authorization: Bearer TOKEN" http://localhost:8080/api/user/findAllUsers

# 5. Audit (admin)
curl -H "Authorization: Bearer TOKEN" http://localhost:8080/api/audit/recent
```

---

## Après redémarrage

Si la base existait déjà avec l’ancien seed :

```powershell
docker compose down -v
docker compose up --build -d
```

Cela recrée MySQL + users avec `Demo@2026`.
