# Menus par rôle ↔ routes (RBAC)

Source : `app-nav-menu` + `app-routing` RoleGuard.  
Rôle normalisé via `AuthService.normalizeRole`.

| Rôle | Liens métier (hors dashboard / settings) | Guards principaux |
|------|------------------------------------------|-------------------|
| **ADMIN** | Users, RDV, Départements, Fabricants, Médicaments, Factures, Ordonnances, Rapports, Tests, Profil | selon route (souvent + ADMIN) |
| **DOCTOR** | RDV, Ordonnances (+ create), Médicaments (lecture), Rapports, Tests, Départements (R) | MEDICAL / DOCTOR / listes |
| **NURSE** | RDV, Ordonnances (liste), Départements (R), Profil | MEDICAL, prescriptions |
| **RECEPTIONIST** | RDV, Départements (R), Profil | MEDICAL |
| **PHARMACIST** | Médicaments, Factures (liste + create page), Fabricants, Ordonnances | PHARMA / listes |
| **LAB** | Tests, Rapports (liste + create) | LAB |
| **PATIENT** | RDV public `/doappointment`, Ordonnances, Rapports, Profil | PATIENT |

**Settings** (tous) : Langue, Apparence, Mot de passe.

**Public** : `/doappointment` reste accessible sans login (landing).
