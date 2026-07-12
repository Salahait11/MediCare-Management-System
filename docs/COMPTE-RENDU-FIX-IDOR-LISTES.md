# Compte rendu — Correctif P0 : IDOR / listes non filtrées (RDV…)

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Problème #5 — Fuite de données (Haute / P0) |
| **Statut** | **Corrigé et testé** |

---

## 1. Problème

Les endpoints de listes renvoyaient **toutes** les lignes pour tout rôle autorisé au niveau URL :

| Service | Avant |
|---------|--------|
| `AppointmentService.getAllAppointments()` | `findAll()` sans filtre |
| `getAppointmentById` | pas de contrôle d’ownership |
| `getAppointmentsByUserId / ByDoctorId / ByName` | ID client non vérifié |
| Bills / Prescriptions / Reports | partiel ; diagnostics non filtré |

**Risque :** un patient (ou un médecin) pouvait lire les RDV / factures / ordonnances d’**autres** patients (IDOR).

---

## 2. Solution

### 2.1 `SecurityUtils` enrichi

Règles d’accès par ressource :

| Méthode | Règle |
|---------|--------|
| `canAccessAppointment` | Admin/Réception/Infirmier = tout ; Médecin = ses RDV ; Patient = ses RDV (+ email public) |
| `canAccessBill` | Admin/Pharma/Réception = tout ; Médecin = ses factures ; Patient = les siennes |
| `canAccessPrescription` | Admin/Nurse/Pharma = tout ; Médecin = siennes ; Patient = siennes |
| `canAccessReport` | Admin/Lab/Doctor/Nurse = tout ; Patient = siennes |
| `canAccessDiagnostics` | Admin/Lab/Nurse = tout ; Médecin = siennes ; Patient = siennes |
| `canQueryAsPatientId` | Patient ne peut interroger **que** son propre `id` |
| `canQueryAsDoctorId` | Médecin ne peut interroger **que** son propre `id` (sauf staff élevé) |

### 2.2 Services mis à jour

| Service | Changements |
|---------|-------------|
| **AppointmentService** | Listes filtrées ; getById/update/delete protégés ; patient force `requestedBy=self` à la création ; patient ne peut pas delete |
| **BillService** | Listes + getById + getByPatient/Doctor/Pharmacist IDOR-safe |
| **PrescriptionService** | Listes filtrées médecin/patient ; query by date filtrée |
| **ReportService** | Listes + CRUD protégé |
| **DiagnosticsService** | Listes + getById + filtres patient/médecin |

### 2.3 Matrice d’accès RDV (résumé)

| Rôle | `GET /api/appointments/` | `GET …/{id}` autre patient | `GET …?userId=` autre |
|------|--------------------------|----------------------------|-------------------------|
| PATIENT | Uniquement les siens | **Refusé** | **Refusé** |
| DOCTOR | Uniquement assignés | **Refusé** (si autre médecin) | **Refusé** (si non staff) |
| RECEPTIONIST / ADMIN / NURSE | Tous | OK | OK |

---

## 3. Tests

`SecurityUtilsIdorTest` — **12 tests** :

- Patient ne voit pas le RDV / bill / report d’un autre
- Médecin ne voit pas le planning d’un confrère
- Réception voit tout
- RDV public lié par email accessible au bon patient
- `canQueryAsPatientId` / `canQueryAsDoctorId`

```bash
cd projectSpringBoot
mvn "-Dtest=SecurityUtilsIdorTest" test
```

**Suite complète sécu : 34 tests, BUILD SUCCESS.**

---

## 4. Fichiers touchés

| Fichier | Action |
|---------|--------|
| `SecurityUtils.java` | Règles IDOR complètes |
| `AppointmentService.java` | Filtrage + ownership |
| `BillService.java` | Filtrage + ownership |
| `PrescriptionService.java` | Filtrage + ownership |
| `ReportService.java` | Filtrage + ownership |
| `DiagnosticsService.java` | Filtrage + ownership |
| `AppointmentRepository.java` | `findByEmailIgnoreCase` |
| `SecurityUtilsIdorTest.java` | **Nouveau** |
| `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` | #5 → Corrigé |
| `docs/COMPTE-RENDU-FIX-IDOR-LISTES.md` | Ce document |

---

## 5. Impact scores audit

| Indicateur | Avant | Après (estim.) |
|------------|-------|----------------|
| Sécurité | 6,0 | **6,8 / 10** |
| Production | 5,2 | **5,5 / 10** |
| Global | 62 | **65 / 100** |
| Problème #5 | Ouvert | **Corrigé** |

---

## 6. Phrase soutenance (30 s)

> « Les listes de rendez-vous renvoyaient toutes les données à n’importe quel rôle authentifié. Nous avons centralisé le contrôle d’accès dans SecurityUtils : un patient ne voit que ses RDV, un médecin que ses créneaux, la réception voit tout. Les mêmes règles s’appliquent aux factures, ordonnances, rapports et diagnostics, avec des tests unitaires qui prouvent le refus d’accès croisé. »

---

## 7. Limites / suite

- Dashboard KPI charge encore des agrégats globaux pour le staff (volontaire) ; patients déjà filtrés côté `DashboardService`
- `findUsersByRole` public (médecins) reste volontaire pour le site public
- Pas encore de tests d’intégration MockMvc bout-en-bout JWT (recommandé P1)

**Prochain P1 :** ~~JWT localStorage~~ **Fait** — voir `docs/COMPTE-RENDU-FIX-JWT-HTTPONLY.md`. Suite : CSP Nginx.

---

*Compte rendu technique — Clinique Atlas Santé / HMS — 2026-07-12*
