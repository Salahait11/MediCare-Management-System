# Compte rendu — Correctif P0 : pagination API + frontend

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Pas de pagination — Haute / P0 (Perf / DoS) |
| **Statut** | **Corrigé** |

---

## 1. Problème

Les listes métier appelaient `findAll()` sans limite :

- risque **DoS** (requêtes énormes en mémoire)
- latence croissante avec le volume de données
- pagination uniquement côté UI sur le jeu complet déjà chargé

---

## 2. Solution

### Backend — `PageResponses`

```java
// util/PageResponses.java
DEFAULT_SIZE = 20
MAX_SIZE = 100   // plafonne size=?99999
```

Réponse standardisée :

```json
{
  "successful": true,
  "data": {
    "users": [ ... ],
    "page": 0,
    "size": 20,
    "totalElements": 142,
    "totalPages": 8,
    "first": true,
    "last": false,
    "numberOfElements": 20
  }
}
```

### Endpoints paginés

| API | Params |
|-----|--------|
| `GET /api/user/findAllUsers` | `page`, `size` |
| `GET /api/user/findUsersByRole` | `role`, `page`, `size` |
| `GET /api/appointments/` | `page`, `size` |
| `GET /api/medicines/` | `page`, `size` |
| `GET /api/bills/` | `page`, `size` |
| `GET /api/prescriptions` | `page`, `size` |
| `GET /api/reports` | `page`, `size` |

IDOR conservé : le scope (patient/médecin/staff) s’applique **avant** la page SQL.

Exemple patient RDV :

```sql
WHERE requested_by = :me OR LOWER(email) = LOWER(:email)
-- + LIMIT/OFFSET via Pageable
```

### Frontend

| Fichier | Changement |
|---------|------------|
| `user.service.ts` / `appointment.service.ts` | `page` + `size` |
| `medicine` / `bill` / `prescription` / `report` services | idem |
| `user-list` | `lazy` paginator + `totalRecords` |
| `appointment-list` | `lazy` paginator + `totalRecords` |

### Config Spring

```properties
spring.data.web.pageable.default-page-size=20
spring.data.web.pageable.max-page-size=100
```

---

## 3. Tests

```bash
mvn "-Dtest=PageResponsesTest" test
```

**4/4 OK** — plafonnement size, defaults, metadata `putPage`.

Compile backend OK (69 sources).

---

## 4. Fichiers principaux

| Zone | Fichiers |
|------|----------|
| Util | `PageResponses.java` |
| Services | User, Appointment, Medicine, Bill, Prescription, Report |
| Controllers | params `page`/`size` |
| Repos | méthodes `Page<…>(…, Pageable)` |
| FE listes | user-list, appointment-list + services |
| Docs | ce CR + audit |

---

## 5. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Perf / DoS listes | Haute | **Atténué** |
| Note performance | 4,0 | **5,5 / 10** |
| Global | 69 | **71 / 100** |
| Problème pagination | Ouvert | **Corrigé** |

---

## 6. Phrase soutenance (20 s)

> « Les listes chargeaient toute la base. Nous avons introduit Spring Data Pageable avec un plafond à 100 éléments, des métadonnées de page dans l’API, et des tables Angular en mode lazy branchées sur page/size. »

---

## 7. Suite

- Recherche serveur (`q=`) sur les listes (aujourd’hui filtre client sur la page courante)
- ~~Pagination dashboard KPIs~~ **Fait** (voir `COMPTE-RENDU-FIX-DASHBOARD-AGGREGATES.md`)
- Lazy loading des autres écrans list (manufacturers, departments)

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
