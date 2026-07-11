# Phase E.1 — Appointments CRUD (pattern Users)

**Statut :** livrée (module 1/4)  
**Guards :** `appointment-list` = `AuthGuard` + `RoleGuard` **MEDICAL** (ADMIN, DOCTOR, NURSE, RECEPTIONIST).  
**Public :** `/doappointment` reste pour la landing + patient (prise de RDV hors shell staff).  
**Staff :** plus de menu « Créer un rendez-vous » — uniquement **liste + Drawer** (comme Users).

---

## Pattern (identique Users)

| Élément | Implémentation |
|---------|----------------|
| Toolbar | Recherche + filtre statut (tous / affectés / non affectés) + clear + refresh |
| Table | `p-table` tri, pagination, actions |
| Formulaire | **`p-drawer`** add/edit (`app-appointment-create` embarqué) |
| Delete | `p-confirmDialog` + Toast |
| Tags | Statut Affecté / En attente ; tag médecin |
| Loading | `app-skeleton` |
| Empty | empty state + CTA |

---

## Notes

- Affectation médecin dans le **Drawer** (plus de select inline fragile).
- Import erroné `server` retiré de l’ancien list TS.
- `/doappointment` : formulaire public chips date/heure (non drawer).

---

## Suite

Après validation : **E.2 medicine-list / medicine-bill-list**.
