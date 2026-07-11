# Phase E.2a — Medicine list (pattern Users / Appointments)

**Statut :** livrée (à valider avant medicine-bill-list)  
**Guards :**  
- Liste `/medicines` : ADMIN, PHARMACIST, DOCTOR  
- Écriture UI (drawer, stock, delete) : **ADMIN + PHARMACIST** uniquement  

---

## Pattern

| Élément | Implémentation |
|---------|----------------|
| Toolbar | Recherche + filtre stock (tous / OK / bas ≤10) |
| Table | `p-table` tri, pagination, prix MAD |
| Tags | Stock OK / Bas |
| Drawer | `app-medicine-add` embarqué (add/edit) |
| Stock | `p-dialog` +/− (remplace `prompt`) |
| Delete | ConfirmDialog + Toast |
| Menu | plus de « Ajouter médicament » → liste seule |

## Routes legacy

`/medicines/add` et `/medicines/update/:id` → redirect `/medicines`.

---

## Suite

Après validation : **E.2b medicine-bill-list**.
