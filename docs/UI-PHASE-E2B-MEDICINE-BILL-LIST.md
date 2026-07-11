# Phase E.2b — Medicine bill list (pattern Users / Appointments / Medicines)

**Statut :** livrée  
**Guards :**  
- Liste `/medicine-bill-list` : ADMIN, PHARMACIST, DOCTOR  
- Écriture UI (drawer create/edit/delete) : **ADMIN + PHARMACIST**  
- PDF invoice : + PATIENT  

---

## Pattern

| Élément | Implémentation |
|---------|----------------|
| Toolbar | Recherche + filtre statut (tous / payé / en attente) |
| Table | `p-table` tri, pagination, montants MAD |
| Tags | Payé / En attente |
| Drawer | `app-medicine-bill-create` embarqué |
| Actions | Print, PDF, edit, delete |
| Empty / skeleton | comme les autres CRUD |

## Routes

| Path | Comportement |
|------|----------------|
| `/medicine-bill-list` | Liste + drawer |
| `/medicine-bill` | **redirect** → list |
| `/medicine-bill/invoice/:id` | PDF (inchangé) |

## Menu

Plus de « Créer facture » séparé — lien unique **Factures médicaments**.
