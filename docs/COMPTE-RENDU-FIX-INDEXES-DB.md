# Compte rendu — Correctif P1 : Indexes DB manquants (FK / filtres)

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Indexes DB manquants — Moyenne / P1 (lenteur) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- Index métier incomplets (filtres dashboard, status, stock, dates)
- BDD legacy (`ddl-auto=update`) pouvaient manquer même les index FK de V1
- Requêtes fréquentes : `WHERE doctor_id AND date`, `status`, `stock <= n`, `email`, etc.

V1 avait déjà des index FK de base (users.role, appointments.user/doctor/date, bills.patient…).  
**Manquaient** les index de **filtres** et **composites** pour les dashboards et listes filtrées.

---

## 2. Solution

### Flyway `V4__indexes_fk_filters.sql`

Migration **idempotente** (`information_schema.statistics` + CREATE si absent).

| Table | Nouveaux index (principaux) | Usage |
|-------|----------------------------|--------|
| `appointments` | `email`, `name`, `(doctor_id, date)`, `(user_id, date)` | Accès patient, charts, search |
| `bills` | `status`, `invoice_date`, `created_at`, `(patient_id, invoice_date)`, `(pharmacist_id, invoice_date)` | Pending, CA mensuel |
| `medicines` | `stock`, `medicine_name` | Stock bas, recherche |
| `prescriptions` | `prescription_date`, `(doctor_id, date)`, `(patient_id, date)` | Listes + dashboard |
| `reports` | `test_date` | Filtres labo |
| `users` | `cin`, `(role, department_id)` | Identité MA, staff/dept |
| `departments` | `department_name` | Search |
| `manufacturers` | `manufacturer_name` | Search |
| `tests` | `test_name` | Search |
| `refresh_tokens` | `(user_id, revoked_at)` | Sessions actives |
| `audit_logs` | `action` | Filtre audit |

+ **ré-application** des index FK de base si absents (DB legacy).

### Entités JPA

`@Table(indexes = …)` documenté sur `User`, `Appointment`, `Bill`, `Medicine`, `Prescription` (aligné Flyway ; schéma géré par Flyway `validate`).

### Application

Au démarrage Flyway applique V4 → indexes créés sans downtime long (CREATE INDEX MySQL InnoDB online dans la plupart des cas).

```bash
# Local / Docker : restart backend suffit
docker compose up -d backend
# ou
cd projectSpringBoot && mvn spring-boot:run
```

---

## 3. Tests

```bash
mvn "-Dtest=FlywayMigrationFilesTest" test
```

| Test | Vérifie |
|------|---------|
| `migrationFolderContainsVersionedScripts` | V1…**V4** présents |
| `v4IndexesSqlDefinesFilterAndCompositeIndexes` | index clés + pattern idempotent |
| Suite complète | **67+** tests attendus |

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Index filtres métier | Partiels | **V4 complet** |
| Composites dashboard | Non | **Oui** |
| Item #15 | Ouvert | **Corrigé** |
| Base de données (note) | 6,0 | **7,0 / 10** |
| Global | 80 | **81 / 100** |

---

## 5. Phrase soutenance (20 s)

> « Les index s’arrêtaient aux FK. Nous avons ajouté une migration Flyway V4 avec les index de filtres et composites utilisés par les listes et le dashboard — stock, status, dates, email — de façon idempotente pour les bases déjà en prod. »

---

## 6. Suite

- `EXPLAIN` sur les requêtes dashboard en charge réelle
- Index fulltext optionnel sur `medicine_name` / `name` si LIKE `%…%` devient lent
- Partitioning dates si volume factures très élevé

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
