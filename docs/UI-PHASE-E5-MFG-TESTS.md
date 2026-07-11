# Phase E.5 — Manufacturers + Lab tests (PrimeNG)

**Statut :** livrée  
Complète les listes Bootstrap restantes accessibles depuis le menu métier.

---

## Manufacturers `/manufacturers`

| Élément | Détail |
|---------|--------|
| Guards UI | ADMIN + PHARMACIST (liste) |
| Write UI + API | **ADMIN only** (`canWrite` ; mutateurs API `hasRole(ADMIN)`) |
| Pattern | toolbar, p-table, Drawer (`app-manufacturer-add`), ConfirmDialog, Toast, skeleton, empty |
| Redirects | `/manufacturers/add`, `/manufacturers/update/:id` → list |
| Orphelin retiré | `ManufacturerUpdateComponent` |

## Lab tests `/tests`

| Élément | Détail |
|---------|--------|
| Guards UI | ADMIN + LAB + DOCTOR (liste) |
| Write UI | **ADMIN + LAB** (DOCTOR lecture seule) |
| Pattern | toolbar, p-table, Tag résultat, Drawer (`app-test-create`), ConfirmDialog, Toast |
| Redirects | `/tests/create`, `/tests/update/:id` → list |
| Orphelin retiré | `TestUpdateComponent` ; import erroné `node:test` nettoyé |

## Hors scope restant

- `/prescriptions/create` (formulaire complexe)
- `/reports/:id` (vue détail)
- Bundle budget / lazy loading
