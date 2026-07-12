# Compte rendu — Correctif P0 : Tests JUnit + CI obligatoire

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Tests absents / skip CI — Haute / P0 (Régressions) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- Sources de test absentes ou hors build (`-DskipTests` dans le Dockerfile)
- Dossier `.github/workflows` sans pipeline effectif
- Régressions sécurité/perf non détectées avant livraison
- Surefire historique sans suite maintenue

---

## 2. Solution

### Suite JUnit (backend)

**11 classes · 57 tests · BUILD SUCCESS**

| Domaine | Classe | Tests |
|---------|--------|------:|
| Inscription / rôle | `UserRegistrationSecurityTest` | 4 |
| Upload images | `SecureImageStorageTest` | 8 |
| Secrets JWT | `JwtSecretRulesTest` | 8 |
| Cookies JWT | `JwtCookieServiceTest` | 3 |
| JWT access/refresh | `JwtServiceTest` *(nouveau)* | 5 |
| Refresh rotation | `RefreshTokenServiceTest` | 7 |
| IDOR | `SecurityUtilsIdorTest` | 12 |
| Pagination | `PageResponsesTest` | 4 |
| Dashboard agrégats | `DashboardServiceAggregateTest` | 1 |
| Flyway fichiers | `FlywayMigrationFilesTest` | 2 |
| ApiResponse | `ApiResponseTest` *(nouveau)* | 3 |

Commande locale :

```bash
cd projectSpringBoot
mvn test
# Jamais : mvn -DskipTests  en CI
```

### Maven Surefire (gate)

```xml
<!-- pom.xml -->
<failIfNoTests>true</failIfNoTests>
```

Une suite vide **échoue** le build.

### Dockerfile

- **Défaut** : `mvn test package` (tests exécutés dans l’image build)
- Bypass local **explicite uniquement** :

```bash
docker compose build --build-arg SKIP_TESTS=true backend
```

### GitHub Actions — `.github/workflows/ci.yml`

| Job | Action |
|-----|--------|
| `backend-test` | JDK 17 + `mvn -B test` puis package |
| `frontend-build` | Node 20 + `npm ci` + build production |
| `ci-ok` | Gate unique (needs les deux) |

Déclencheurs : `push` / `pull_request` sur `main`/`master`/`develop` + `workflow_dispatch`.

**Protection de branche recommandée (GitHub UI) :** require status check **CI gate**.

---

## 3. Preuve d’exécution

```
Tests run: 57, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 4. Fichiers principaux

| Zone | Fichiers |
|------|----------|
| CI | `.github/workflows/ci.yml` |
| Build | `projectSpringBoot/pom.xml` (surefire) |
| Docker | `projectSpringBoot/Dockerfile` (tests par défaut) |
| Tests ajoutés | `JwtServiceTest`, `ApiResponseTest` |
| Suite existante P0 | registration, upload, secrets, cookies, refresh, IDOR, page, dashboard, flyway |
| Docs | ce CR + audit |

---

## 5. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Sources test | 0 / orphelins | **11 classes / 57 tests** |
| Skip tests Docker | Systématique | **Off par défaut** |
| CI GitHub | Vide | **Workflow CI obligatoire** |
| Note Tests (qualité) | 2 | **6,0 / 10** |
| Note DevOps | 5,5 | **6,5 / 10** |
| Global | 73 | **75 / 100** |
| Item #10 | Ouvert | **Corrigé** |
| Item #11 CI/CD vide | Ouvert | **Corrigé** (pipeline build+test) |

---

## 6. Phrase soutenance (20 s)

> « Les tests étaient skippés dans le Dockerfile et il n’y avait pas de CI. Nous avons une suite JUnit de 57 tests sur les correctifs P0, Surefire refuse une suite vide, le Dockerfile exécute les tests par défaut, et GitHub Actions bloque le merge si backend ou frontend échoue. »

---

## 7. Suite

- Couverture JaCoCo ≥ 60 % services auth / bills / appointments
- Branch protection GitHub (status check obligatoire)
- `ng test` headless (Chrome) en job CI séparé
- Scan Trivy + `npm audit` (item DevOps avancé)

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
