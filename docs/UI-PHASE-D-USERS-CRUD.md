# Phase D — CRUD Users pilote (PrimeNG)

**Statut :** livrée  
**Guards :** inchangés — `user-list` / `user-add` / `user-update/:id` restent `AuthGuard` + `RoleGuard` **ADMIN only**.

---

## Pattern à répliquer (autres CRUD)

| Élément | Implémentation |
|---------|----------------|
| Toolbar | Recherche texte + filtre rôle + refresh + clear |
| Table | `p-table` tri, pagination, actions ligne |
| Formulaire | **`p-drawer`** (ajout / édition) |
| Confirm delete | **`p-confirmDialog`** |
| Rôle / statut | `p-tag` |
| Loading | `app-skeleton` |
| Empty | template `emptymessage` + CTA Ajouter |
| Feedback | `ToastService` (plus d’`alert`) |

---

## UX

1. **`/user-list`** — liste moderne ; **Ajouter** / **Modifier** ouvre le **Drawer** avec `app-user-form` embarqué.
2. Plus de page/menu « Nouvel utilisateur » : `/user-add`, `/user-update/:id`, `/userForm` **redirigent** vers `user-list`.
3. **Statut** : pas de colonne DB → dérivé UI  
   - `Actif` si nom + email + rôle présents  
   - `Incomplet` sinon  
   (documenté, pas de mock métier).

---

## Fichiers

```text
angularProject/src/app/user/user-list/*
angularProject/src/app/user/user-form/*
angularProject/src/app/app.module.ts   # Table, Tag, Select, InputText, ConfirmDialog…
assets/i18n/{fr,en}.json              # USER.* étendus
```

---

## Vérification

```powershell
docker compose up --build -d
# ou ng serve après rebuild frontend
```

1. Login **ADMIN** → menu Users → liste  
2. Recherche + filtre rôle  
3. Ajouter → Drawer → validation champs requis  
4. Éditer → Drawer prérempli  
5. Supprimer → ConfirmDialog  
6. Non-ADMIN → route bloquée (RoleGuard)  

---

## Suite (Phase E)

Appliquer le même pattern aux autres listes (départements, médicaments, RDV…).
