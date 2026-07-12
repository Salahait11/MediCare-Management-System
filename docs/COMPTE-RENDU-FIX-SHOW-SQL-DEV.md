# Compte rendu — Correctif P1 : show-sql=true → profil dev only

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | show-sql=true — Basse / P1 (logs / perf) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- `spring.jpa.show-sql` par défaut à **`true`**
- Logs verbeux, I/O disque, risque de fuite de données dans les agrégateurs de logs
- Actif même hors debug volontaire

---

## 2. Solution

| Fichier | `show-sql` |
|---------|------------|
| `application.properties` | **`false`** (défaut sûr) |
| `application-dev.properties` | **`true`** + `format_sql` + bind TRACE |
| `application-prod.properties` | **`false`** (forcé) + hibernate SQL WARN |

```bash
# Debug SQL local uniquement
SPRING_PROFILES_ACTIVE=dev
# ou
SPRING_JPA_SHOW_SQL=true
```

Docker local : `SPRING_JPA_SHOW_SQL=false` par défaut dans `docker-compose.yml`.

---

## 3. Tests

```bash
mvn "-Dtest=JpaShowSqlProfileTest" test
```

Vérifie défaut `false`, prod `false`, dev `true`.

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| show-sql défaut | true | **false** |
| Profil dev | — | **SQL debug** |
| Item #22 | Ouvert | **Corrigé** |

---

## 5. Phrase soutenance (10 s)

> « Le SQL n’est plus loggé par défaut ; uniquement avec le profil dev pour le debug local. »

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
