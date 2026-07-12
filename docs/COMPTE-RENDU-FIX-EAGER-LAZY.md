# Compte rendu — Correctif P1 : EAGER JPA → LAZY + fetch plans

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | EAGER JPA — Moyenne / P1 (N+1 / perf) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- Quasi toutes les associations `@ManyToOne` / `@OneToMany` en **`FetchType.EAGER`**
- Chaque liste de RDV/factures chargeait utilisateurs + graphes complets
- `Department.users` EAGER : lister les départements chargeait **tous les staff**
- Combiné à `open-in-view=false` (déjà en place) : risque LIE si LAZY sans plan de fetch

---

## 2. Solution

### Entités → LAZY par défaut

| Entité | Associations passées en LAZY |
|---------|------------------------------|
| `User` | `department` |
| `Appointment` | `doctor`, `requestedBy` |
| `Bill` | `patient`, `doctor`, `pharmacist`, `medicineList` |
| `Department` | `users` |
| `Medicine` | `manufacturer` |
| `Prescription` | `doctor`, `patient`, collections |
| `Report` | `patient`, `testEntity` |
| `Diagnostics` | `doctor`, `patient` |

`@BatchSize(size = 25)` sur collections (medicines, users, etc.) pour atténuer N+1 si accès hors entity graph.

### Fetch plans (`@EntityGraph`)

| Repository | Plan |
|------------|------|
| `AppointmentRepository` | `doctor`, `requestedBy` sur listes + `findDetailedById` |
| `BillRepository` | acteurs sur listes ; détail + `medicineList.manufacturer` |
| `UserRepository` | `department` sur pages / email / `findDetailedById` |
| `PrescriptionRepository` | `doctor`, `patient` ; détail + tests |
| `ReportRepository` | `patient`, `testEntity` |
| `MedicineRepository` | `manufacturer` |
| `DiagnosticsRepository` | `doctor`, `patient` |

Services utilisent **`findDetailedById`** pour get-by-id / IDOR (plus de `findById` nu).

### Anti-pattern corrigé

Suppression département : **COUNT** au lieu de charger la collection users :

```java
long staffCount = userRepository.countByDepartment_Id(id);
```

### Config Hibernate

```properties
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.default_batch_fetch_size=25
```

---

## 3. Tests

```bash
mvn test
```

| Résultat |
|----------|
| **66 tests**, 0 fail, **BUILD SUCCESS** |
| Nouveau : `FetchTypePolicyTest` (6 tests — toutes associations critiques LAZY) |

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Fetch par défaut | EAGER généralisé | **LAZY** |
| Listes RDV/Bills | Jointures / graphes systématiques | **EntityGraph ciblé** |
| Dept list | Charge staff | **Sans users** |
| Item #14 | Ouvert | **Corrigé** |
| Perf (note) | 7,0 | **7,5 / 10** |
| Global | 79 | **80 / 100** |

---

## 5. Phrase soutenance (20 s)

> « Les associations JPA étaient toutes en EAGER, ce qui provoquait des N+1 et des jointures inutiles. Nous les avons passées en LAZY, avec des EntityGraph sur les listes et le détail, et un COUNT pour les départements. Les tests vérifient que le fetch type reste LAZY. »

---

## 6. Suite

- Indexes FK (item #15) pour accélérer les jointures des entity graphs
- `@Transactional(readOnly=true)` systématique sur services lecture
- Projections DTO natives (interface projections) pour listes ultra-légères

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
