# Compte rendu — Correctif P0 : Dashboard findAll → agrégats SQL

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Dashboard `findAll` — Haute / P0 (Perf / mémoire) |
| **Statut** | **Corrigé** |

---

## 1. Problème

Le dashboard chargeait des **collections entières** en mémoire pour calculer des KPI et des séries graphiques :

- `findAll()` sur rendez-vous, factures, médicaments, ordonnances, utilisateurs…
- agrégations en Java (boucles, filtres stream) au lieu de SQL
- risque **OOM / latence O(n)** dès que le volume clinique croît
- graphiques mensuels recalculés à chaque appel sur le jeu complet

---

## 2. Solution

### Principe

```
Avant : SELECT * FROM appointments → stream Java → count/sum
Après : SELECT COUNT(*) / SUM(...) / GROUP BY mois  → Map KPI
```

`DashboardService` ne charge **plus aucune liste d’entités**.  
Il n’utilise que `count`, `sum`, et des `GROUP BY` natifs / JPQL.

### Repositories — méthodes d’agrégation

| Repository | Méthodes clés |
|------------|---------------|
| `UserRepository` | `countByRole`, `countStaffByDepartment` (native LEFT JOIN) |
| `AppointmentRepository` | `count`, `countByDoctorId`, `countByRequestedById`, `countByMonthSince`, scoped mois |
| `BillRepository` | `sumTotalAmount`, `sumAmountPaid`, `countPendingBills`, `sumTotalByMonthSince` (+ patient / pharmacien) |
| `MedicineRepository` | `countByStockLessThanEqual`, `countByStockGreaterThan`, `sumStockUnits` |
| `PrescriptionRepository` | `countByDoctor_Id`, `countByPatient_Id`, séries mensuelles |
| `ReportRepository` | `countByPatientId` |

Exemple facturation globale :

```java
@Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b")
long sumTotalAmount();
```

Exemple série mensuelle (MySQL) :

```sql
SELECT DATE_FORMAT(COALESCE(b.invoice_date, DATE(b.created_at)), '%Y-%m') AS ym,
       COALESCE(SUM(b.total_amount), 0)
FROM bills b
WHERE COALESCE(b.invoice_date, DATE(b.created_at)) >= :fromDate
GROUP BY ym
ORDER BY ym
```

### `DashboardService`

- KPI rôles : `countByRole(Role.*)`
- Stock bas : seuil `LOW_STOCK_THRESHOLD = 10` via COUNT SQL
- CA / encaissé : `SUM` SQL (MAD)
- Graphiques 6 mois : `fillMonthSeries` complète les mois manquants à 0
- Scope rôle (médecin / patient / pharmacien) : **counts filtrés**, pas de `findAll` filtré en mémoire
- Marqueur réponse : `charts.source = "database-sql-aggregates"`

### Ce qui n’a pas changé (volontairement)

- Contrat API KPI / charts pour le frontend Angular
- RBAC d’accès au dashboard
- Devise `currency: MAD`

---

## 3. Tests

```bash
mvn "-Dtest=DashboardServiceAggregateTest,PageResponsesTest" test
```

| Classe | Résultat |
|--------|----------|
| `DashboardServiceAggregateTest` | **1/1 OK** |
| `PageResponsesTest` | **4/4 OK** |
| **Total** | **5/5 — BUILD SUCCESS** |

Vérifications du test d’agrégats :

- `never().findAll()` sur appointments, bills, medicines, prescriptions, users
- usage de `count()`, `sumTotalAmount()`, `countByStockLessThanEqual`, `countByRole`
- KPI cohérents + `source = database-sql-aggregates`

---

## 4. Fichiers principaux

| Zone | Fichiers |
|------|----------|
| Service | `DashboardService.java` (réécrit agrégats only) |
| Repos | `User`, `Appointment`, `Bill`, `Medicine`, `Prescription`, `Report` |
| Test | `DashboardServiceAggregateTest.java` |
| Docs | ce CR + `RAPPORT-AUDIT-PFE-PRODUCTION.md` |

---

## 5. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Dashboard mémoire | `findAll` massifs | **COUNT/SUM/GROUP BY** |
| Note performance | 5,5 | **6,5 / 10** |
| Global | 71 | **73 / 100** |
| Problème #9 Dashboard | Ouvert | **Corrigé** |

---

## 6. Phrase soutenance (20 s)

> « Le dashboard chargeait toutes les tables en mémoire pour afficher des compteurs. Nous avons remplacé les `findAll` par des requêtes SQL d’agrégation — COUNT, SUM, GROUP BY par mois — avec des tests qui prouvent qu’aucun repository ne charge plus la liste complète. »

---

## 7. Suite

- Cache court (TTL 30–60 s) sur KPI admin si charge multi-utilisateurs
- Indexes sur `invoice_date`, `appointment_date`, FK doctor/patient (item audit #15)
- Projections DTO pour listes encore EAGER (item #14)
- CI obligatoire pour ne plus skipper les tests (item #10–11)

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
