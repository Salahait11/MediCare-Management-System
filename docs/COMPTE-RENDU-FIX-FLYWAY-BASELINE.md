# Compte rendu — Correctif P0 : `ddl-auto=update` → Flyway + baseline

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Problème #4 — Drift schéma production (Haute / P0) |
| **Statut** | **Corrigé** |

---

## 1. Problème

```properties
spring.jpa.hibernate.ddl-auto=update
```

**Risques :**

- Drift silencieux entre environnements (dev ≠ staging ≠ prod)
- Modifications de schéma non versionnées / non reviewables
- Impossible de rollback de schéma de façon fiable
- Interdit en production industrielle

---

## 2. Solution

### 2.1 Ownership du schéma = Flyway

| Avant | Après |
|-------|--------|
| Hibernate crée/modifie les tables | **Flyway** applique des scripts SQL versionnés |
| `ddl-auto=update` | `ddl-auto=validate` (ou `none`) |

### 2.2 Migrations

| Fichier | Rôle |
|---------|------|
| `db/migration/V1__baseline_hms_schema.sql` | Création complète du schéma (tables, FK, index) |
| `db/migration/V2__align_legacy_columns.sql` | Aligne les anciennes BDD (colonnes Maroc, audit, index) |

Tables couvertes : `departments`, `users`, `audit_logs`, `manufacturers`, `medicines`, `tests`, `prescriptions`, `appointments`, `bills`, `bills_medicine_list`, `reports`, `diagnostics`.

### 2.3 Configuration

**`application.properties` (tous environnements) :**

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
spring.flyway.baseline-version=0
```

**`application-prod.properties` :** même logique, `validate` forcé.

**`baseline-on-migrate=true` + `baseline-version=0` :**

- BDD **vide** → exécute V1 puis V2
- BDD **existante** sans historique Flyway → baseline v0 puis applique V1/V2 (CREATE IF NOT EXISTS + ADD COLUMN si manquant)

### 2.4 Docker

```yaml
SPRING_JPA_HIBERNATE_DDL_AUTO: validate
FLYWAY_ENABLED: true
```

Prod (`docker-compose.prod.yml`) : mêmes valeurs, pas d’`update`.

---

## 3. Comment ajouter une évolution de schéma

1. Créer `V3__description_courte.sql` dans `src/main/resources/db/migration/`
2. Ne **jamais** modifier V1/V2 déjà déployés
3. Tester en local : `docker compose up --build`
4. Commit + revue PR

Exemple :

```sql
-- V3__add_appointment_status.sql
ALTER TABLE appointments ADD COLUMN status VARCHAR(32) NULL DEFAULT 'PENDING';
```

---

## 4. Migration d’une BDD déjà peuplée

```bash
# 1. Backup
docker exec hms-mysql mysqldump -uhms -phms hms > backup_hms.sql

# 2. Rebuild app (Flyway migrate au démarrage)
docker compose up --build -d

# 3. Vérifier l’historique
docker exec -it hms-mysql mysql -uhms -phms hms -e "SELECT * FROM flyway_schema_history;"
```

Si un conflit de checksum apparaît (script V1 modifié après déploiement) :

```text
flyway repair  # ou correction manuelle — ne pas changer V1 en prod
```

---

## 5. Fichiers touchés

| Fichier | Action |
|---------|--------|
| `pom.xml` | `flyway-core` + `flyway-mysql` |
| `db/migration/V1__baseline_hms_schema.sql` | **Nouveau** |
| `db/migration/V2__align_legacy_columns.sql` | **Nouveau** |
| `application.properties` | `validate` + Flyway |
| `application-prod.properties` | Flyway forcé |
| `docker-compose.yml` / `.prod.yml` | env ddl-auto |
| `.env.example` | `FLYWAY_ENABLED`, `ddl-auto=validate` |
| `FlywayMigrationFilesTest.java` | **2 tests** |
| `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` | #4 → Corrigé |
| `docs/COMPTE-RENDU-FIX-FLYWAY-BASELINE.md` | Ce document |

---

## 6. Tests

```bash
cd projectSpringBoot
mvn "-Dtest=FlywayMigrationFilesTest,JwtSecretRulesTest,SecureImageStorageTest,UserRegistrationSecurityTest" test
```

**Résultat : 22 tests, BUILD SUCCESS** (dont 2 Flyway).

---

## 7. Impact scores audit

| Indicateur | Avant | Après (estim.) |
|------------|-------|----------------|
| Base de données | 4,5 | **6,0 / 10** |
| Production | 4,8 | **5,2 / 10** |
| Global | 60 | **62 / 100** |
| Problème #4 | Ouvert | **Corrigé** |

---

## 8. Phrase soutenance (25 s)

> « Le schéma était modifié automatiquement par Hibernate (`ddl-auto=update`), ce qui est risqué en production. Nous avons basculé sur Flyway : une baseline V1 versionnée, une V2 pour les bases legacy, et Hibernate en mode `validate` uniquement — tout changement de schéma passe désormais par un script SQL reviewable. »

---

## 9. Limites / suite

- Pas encore de `repair` automatisé en CI
- `ddl-auto=validate` peut faire échouer le démarrage si la BDD est très ancienne et non couverte par V2 → appliquer un dump propre ou étendre V3
- Recommandé ensuite : CI qui lance Flyway migrate sur MySQL de test

**Prochain P0/P1 :** headers sécurité Nginx (CSP/HSTS) ou SSL.

---

*Compte rendu technique — Clinique Atlas Santé / HMS — 2026-07-12*
