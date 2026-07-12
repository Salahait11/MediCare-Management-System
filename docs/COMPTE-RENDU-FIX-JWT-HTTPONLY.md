# Compte rendu — Correctif P1 : JWT hors localStorage (HttpOnly cookies)

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | JWT localStorage — Haute / P1 (vol token XSS) |
| **Statut** | **Corrigé** |

---

## 1. Problème

Les tokens JWT (access + refresh) étaient stockés dans **`localStorage`**.

Tout script XSS pouvait faire :

```js
localStorage.getItem('jwt') // vol de session
```

---

## 2. Solution

### Architecture

```
Login / Refresh
    → Backend Set-Cookie: HMS_ACCESS (HttpOnly)
    → Backend Set-Cookie: HMS_REFRESH (HttpOnly)
    → Body JSON: user only (plus de tokens)

SPA
    → withCredentials: true sur chaque requête
    → Cookie envoyé automatiquement
    → localStorage: sessionUser uniquement (profil UI)
```

### Backend

| Élément | Détail |
|---------|--------|
| `JwtCookieService` | Crée / lit / efface cookies `HMS_ACCESS`, `HMS_REFRESH` |
| Flags | `HttpOnly`, `Path=/`, `SameSite=Lax`, `Secure` si HTTPS |
| `JwtFilter` | Bearer header **ou** cookie access |
| `POST /api/auth/login` | Set-Cookie + strip tokens du body |
| `POST /api/auth/refresh` | Cookie refresh (body legacy optionnel) |
| `POST /api/auth/logout` | Expire les cookies |
| `GET /api/auth/me` | Restaure le profil après F5 |

### Frontend

| Élément | Détail |
|---------|--------|
| `AuthService` | Ne stocke plus `jwt` / `refreshToken` |
| `AuthInterceptor` | `withCredentials: true` (plus de header Authorization) |
| `UserService` | Idem cookies |
| `environment.ts` | `apiBaseUrl: ''` + **proxy** same-origin |
| `proxy.conf.json` | `/api` → `localhost:8080` |
| `app.component` | `restoreSession()` via `/me` |

### Same-origin (obligatoire pour SameSite=Lax)

| Mode | Comment |
|------|---------|
| Docker | Nginx proxy `/api` (déjà en place) |
| `ng serve` | `proxy.conf.json` + `npm start` |

---

## 3. Compatibilité

- **Header `Authorization: Bearer`** toujours accepté (clients API / Postman).
- Refresh body `{ refreshToken }` encore accepté en secours.
- Anciens `localStorage.jwt` sont **ignorés / nettoyés** au logout / clear.

---

## 4. Tests

```bash
cd projectSpringBoot
mvn "-Dtest=JwtCookieServiceTest" test
```

**3/3 BUILD SUCCESS** (HttpOnly, lecture cookie, clear Max-Age=0).

Angular : **build development OK**.

---

## 5. Fichiers touchés

| Fichier | Action |
|---------|--------|
| `JwtCookieService.java` | **Nouveau** |
| `JwtFilter.java` | Cookie + Bearer |
| `AuthRestController.java` | cookies + logout + me |
| `SecurityConfig.java` | routes auth |
| `application.properties` | cookie same-site / secure |
| `auth.service.ts` | session cookie |
| `auth.interceptor.ts` | withCredentials |
| `user.service.ts` | withCredentials |
| `environment.ts` | same-origin |
| `proxy.conf.json` | **Nouveau** |
| `angular.json` / `package.json` | proxy serve |
| `app.component.ts` | restoreSession |
| `JwtCookieServiceTest.java` | **Nouveau** |
| `docs/RAPPORT-AUDIT-…` | mis à jour |
| `docs/COMPTE-RENDU-FIX-JWT-HTTPONLY.md` | ce document |

---

## 6. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| XSS token theft | Critique via localStorage | **Mitigé** (HttpOnly) |
| Sécurité (note) | 6,8 | **7,2 / 10** |
| Global | 65 | **67 / 100** |

---

## 7. Phrase soutenance (25 s)

> « Les JWT étaient en localStorage, accessibles en cas de XSS. Nous les avons déplacés dans des cookies HttpOnly, inaccessibles à JavaScript. Le frontend envoie les cookies via withCredentials ; le corps de login ne contient plus les tokens. »

---

## 8. Limites / suite

- CSRF : `SameSite=Lax` protège la plupart des cas same-site ; tokens CSRF formels = P2 si cookies cross-site
- Production HTTPS : activer `JWT_COOKIE_SECURE=true`
- ~~Rotation / révocation refresh en base~~ **Fait** — `docs/COMPTE-RENDU-FIX-REFRESH-ROTATION.md`

**Prochain P1 :** headers CSP Nginx (renforce encore l’anti-XSS).

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
