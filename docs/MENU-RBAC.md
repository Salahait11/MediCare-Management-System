# Menus par rôle ↔ routes (RBAC)

Source : `app-nav-menu` (shell actif) + `app-routing` RoleGuard.  
Rôle normalisé via `AuthService.normalizeRole`.

**Mise à jour post-Phase E (menu fix)** : `/departmentR` redirige vers `/departments` (PrimeNG, lecture seule si ≠ ADMIN). Medicine bills visible pour DOCTOR.

| Rôle | Liens métier (hors dashboard / settings) | Route list | UI |
|------|------------------------------------------|------------|-----|
| **ADMIN** | Accueil (`/welcome`), Users, Départements, Fabricants, RDV, Ordonnances, Rapports, Tests, Médicaments, Factures, Profil | voir ci-dessous | **PrimeNG** listes + profil |
| **DOCTOR** | RDV, Ordonnances, Médicaments (lecture), Factures (lecture), Rapports, Tests (lecture), Départements (lecture) | `/appointment-list`, `/prescriptions`, `/medicines`, `/medicine-bill-list`, `/reports`, `/tests`, `/departments` | PrimeNG |
| **NURSE** | RDV, Ordonnances, Départements (lecture), Profil | `/appointment-list`, `/prescriptions`, `/departments`, `/nurseprofile` | PrimeNG listes |
| **RECEPTIONIST** | RDV, Départements (lecture), Profil | `/appointment-list`, `/departments`, `/receptionist-profile` | PrimeNG listes |
| **PHARMACIST** | Médicaments, Factures, Fabricants (lecture), Ordonnances | `/medicines`, `/medicine-bill-list`, `/manufacturers`, `/prescriptions` | PrimeNG |
| **LAB** | Tests, Rapports | `/tests`, `/reports` | PrimeNG |
| **PATIENT** | RDV public, Ordonnances, Rapports, Profil | `/doappointment`, `/prescriptions`, `/reports`, `/patientprofile` | mixte |

## Détail menu → route (listes métier)

| Libellé | Route | Composant | Stack |
|---------|-------|-----------|-------|
| Users | `/user-list` | `UserListComponent` | PrimeNG |
| RDV (staff) | `/appointment-list` | `AppointmentListComponent` | PrimeNG |
| Départements | `/departments` | `DepartmentListComponent` | PrimeNG (write = ADMIN) |
| ~~Départements (legacy)~~ | `/departmentR` | **redirect** → `/departments` | — |
| Médicaments | `/medicines` | `MedicineListComponent` | PrimeNG |
| Factures | `/medicine-bill-list` | `MedicineBillListComponent` | PrimeNG |
| Ordonnances | `/prescriptions` | `PrescriptionListComponent` | PrimeNG |
| Rapports | `/reports` | `ReportListComponent` | PrimeNG |
| Tests | `/tests` | `TestListComponent` | PrimeNG (write ADMIN/LAB) |
| Fabricants | `/manufacturers` | `ManufacturerListComponent` | PrimeNG (write ADMIN) |
| RDV patient | `/doappointment` | `AppointmentCreateComponent` | public |

**Settings** (tous) : Langue, Apparence, Mot de passe.

**Public** : `/doappointment` reste accessible sans login (landing).
