# Phase E.3 — Department list (pattern CRUD)

**Statut :** livrée  
**Guards :** `/departments` = **ADMIN only** (écriture aussi côté API POST/PUT/DELETE).  
**Lecture publique API** : `GET /api/departments/**` reste public (landing / departmentR).

---

## Pattern

| Élément | Implémentation |
|---------|----------------|
| Toolbar | Recherche + clear + refresh |
| Table | `p-table` tri, pagination |
| Tag | Effectif (`users.length` si présent) |
| Drawer | `app-department-add` create/edit |
| Delete | ConfirmDialog + Toast |
| Empty / skeleton | standard |

## Routes

| Path | Comportement |
|------|----------------|
| `/departments` | Liste + drawer |
| `/departments/add` | redirect list |
| `/departments/update/:id` | redirect list |
| `/departmentR` | vue MEDICAL inchangée (hors scope) |

## Suite

E.4 — report-list / prescription-list.
