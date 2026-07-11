# Phase E — Clôture CRUD modernisés

**Date :** 2026-07-11  
**Statut :** livrée (E.1 → E.4 + cohérence)

---

## 1. Confirmation checklists antérieures

### E.1 Appointments
| Point | Statut |
|-------|--------|
| MEDICAL only (`ADMIN/DOCTOR/NURSE/RECEPTIONIST`) | OK (RoleGuard + SecurityConfig) |
| Filtre affectés / non affectés | OK |
| Drawer + médecin | OK |
| Delete ConfirmDialog + Toast | OK |
| Non-MEDICAL bloqué | OK |
| `/doappointment` public séparé | OK |
| Import erroné `server` | **Confirmé absent** — aucun `import {app} from server` restant dans `src/app` (seul `main.server.ts` / `ServerModule` légitimes) |

### E.2a Medicines
| Point | Statut |
|-------|--------|
| Lecture ADMIN/PHARMACIST/DOCTOR | OK |
| Écriture UI + **API** stock/delete/update = ADMIN/PHARMACIST | OK (`SecurityConfig` GET all three ; mutateurs ADMIN+PHARMACIST) |
| Filtre stock ≤10 | OK |
| Dialog stock +/− | OK |
| Redirects `/medicines/add|update` | OK |

### E.2b Medicine bills
| Point | Statut |
|-------|--------|
| Liste ADMIN/PHARMACIST/DOCTOR | OK |
| Écriture ADMIN/PHARMACIST | OK (UI + API write rules) |
| **IDOR patient** sur `GET /api/bills/{id}` | **Corrigé** — `BillService` + `SecurityUtils.canAccessPatientResource` |
| Liste patient filtrée à ses factures | OK (`findByPatientId` si rôle PATIENT) |
| Print/PDF | OK |
| Redirect `/medicine-bill` | OK |

### E.3 Departments
| Point | Statut |
|-------|--------|
| ADMIN only UI+API write | OK |
| GET public inchangé | OK |
| Redirects add/update | OK |
| `/departmentR` → redirect `/departments` + MEDICAL read-only | **Corrigé** (menu fix post-E) |
| Bootstrap `DepartmentComponent` supprimé | **Corrigé** |
| **Delete avec personnel rattaché** | **Corrigé** — message clair sans 500 (`Cannot delete department with assigned staff…`) |

---

## 2. E.4a — Reports

| Élément | Détail |
|---------|--------|
| Route | `/reports` — ADMIN, LAB, DOCTOR, PATIENT |
| Write UI | ADMIN + LAB (drawer) |
| Pattern | toolbar, p-table, tags sample, drawer create/edit, confirm delete, skeleton, empty |
| View | `/reports/:id` préservé |
| Legacy | `/reports/create`, `/reports/update/:id` → redirect list |
| **IDOR patient** | `ReportService` filtre liste + getById |

## 3. E.4b — Prescriptions

| Élément | Détail |
|---------|--------|
| Route | `/prescriptions` — ADMIN, DOCTOR, PHARMACIST, PATIENT, NURSE |
| Create | bouton → `/prescriptions/create` (formulaire complexe DOCTOR) |
| Delete | ADMIN/DOCTOR |
| Pattern | toolbar, p-table, tags count meds, view/print/delete, skeleton, empty |
| Service FE | corrigé pour `ApiResponse.data.prescriptions` |
| **IDOR patient** | `PrescriptionService` filtre liste + getById |

---

## 4. Tableau de clôture Phase E

| Module | Routes list | Guards UI | Guards API write | IDOR patient | Legacy redirects | Toast/Confirm | Notes |
|--------|-------------|-----------|------------------|--------------|------------------|---------------|-------|
| **Users** | `/user-list` | ADMIN | ADMIN | n/a | add/update → list | OK | Pilot Phase D |
| **Appointments** | `/appointment-list` | MEDICAL | MEDICAL | n/a | — | OK | Public `/doappointment` séparé |
| **Medicines** | `/medicines` | A/P/D read | A/P write | n/a | add/update → list | OK | Stock dialog |
| **Medicine bills** | `/medicine-bill-list` | A/P/D read | A/P write | **Oui** getById + list | bill → list | OK | PDF + print |
| **Departments** | `/departments` | ADMIN | ADMIN write; GET public | n/a | add/update → list | OK | Block delete if staff |
| **Reports** | `/reports` | A/L/D/P | A/L write | **Oui** | create/update → list | OK | View route kept |
| **Prescriptions** | `/prescriptions` | multi-role | A/D delete; create DOCTOR | **Oui** | create page kept | OK | Complex create page |

A=ADMIN, P=PHARMACIST, D=DOCTOR, L=LAB

---

## 5. Cohérence transversale

| Check | Résultat |
|-------|----------|
| Style toolbar/table/drawer/tags/skeleton | Aligné (classes `crud-page`, `atlas-card`, etc.) |
| i18n FR/EN pour modules E | Clés LAB/RX/DEPT/BILL/MED/APPT/USER étendues |
| `alert()` dans modules E migrés | Retiré des listes ; create prescription → Toast |
| `prompt()` stock | Remplacé (E.2a) |
| Import `server` erroné | Absent |
| CORS `*` + credentials | Corrigé (Phase précédente) |

**Hors Phase E (volontairement)** : register `alert()`, test-update/medicine-update legacy (routes redirect), form create prescription encore page pleine (complexité).

---

## 6. Suite (Phase F)

- Login + landing publique  
- Polish a11y / dark mode  
- Nettoyage Bootstrap résiduel  
- Suppression composants morts `Login-Page/navbar` + `sidebar`  
