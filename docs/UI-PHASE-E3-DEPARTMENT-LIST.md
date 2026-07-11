# Phase E.3 — Department list (pattern CRUD)

**Statut :** livrée (+ unifié MEDICAL en lecture seule)  
**Guards UI :** `/departments` = **R.MEDICAL** (`ADMIN`, `DOCTOR`, `NURSE`, `RECEPTIONIST`).  
**Écriture UI + API** : **ADMIN only** (`canWrite` côté FE ; POST/PUT/DELETE côté API).  
**Lecture API** : `GET /api/departments/**` reste public (landing).

---

## Pattern

| Élément | Implémentation |
|---------|----------------|
| Toolbar | Recherche + clear + refresh |
| Table | `p-table` tri, pagination |
| Tag | Effectif (`users.length` si présent) |
| Drawer | `app-department-add` create/edit (**ADMIN only**) |
| Delete | ConfirmDialog + Toast (**ADMIN only**) |
| Empty / skeleton | standard ; hint read-only pour MEDICAL |

## Routes

| Path | Comportement |
|------|----------------|
| `/departments` | Liste PrimeNG ; write si ADMIN |
| `/departments/add` | redirect list |
| `/departments/update/:id` | redirect list |
| `/departmentR` | **redirect** → `/departments` (ancien Bootstrap supprimé) |

## Nettoyage

- `DepartmentComponent` (Bootstrap `/departmentR`) **supprimé** — plus de double vue.
- `DepartmentUpdateComponent` orphelin retiré du module (édition via drawer `DepartmentAddComponent`).

## Suite

E.4 — report-list / prescription-list (clôturé). Menu fix post-E documenté dans `MENU-RBAC.md`.
