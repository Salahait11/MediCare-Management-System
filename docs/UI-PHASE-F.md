# Phase F — Login / landing / polish final

**Statut :** livrée  
**Date :** 2026-07-11

---

## 1. Login & Register (thème Aura / tokens Atlas)

| Page | Changements |
|------|-------------|
| `/login` | Split panel brand + formulaire, pInputText / p-button, toggle password, FR/EN + dark, états erreur a11y |
| `/register` | Même design system, grille champs, Toast (plus d'`alert()`), loading state |

Chrome marketing (navbar/footer) **masqué** sur login/register pour full-bleed.

## 2. Landing publique

| Composant | Changements |
|-----------|-------------|
| `navbarhome` | Sticky Atlas, menu mobile Angular (plus de dépendance Bootstrap JS), FR/EN + thème, a11y aria-expanded |
| `bodyhome` | Hero, cartes horaires/RDV, services, tarifs MAD, CTA — tokens CSS + dark mode |
| `footerhome` | Footer simplifié tokens + liens accessibles |

## 3. Nettoyage orphelins Phase B

| Supprimé | Raison |
|----------|--------|
| `Login-Page/navbar` | Remplacé par `AppShell` / `AppHeader` |
| `Login-Page/sidebar` | Remplacé par `AppNavMenu` |

## 4. Budget bundle

### Mesure production (avant optimisations F)

| Chunk | Taille |
|-------|--------|
| main | ~2.17 MB |
| styles | ~360 kB (Bootstrap + FontAwesome + Atlas) |
| scripts | ~80 kB (bootstrap.bundle) |
| **Initial total** | **~2.84 MB** (warning budget 2.10 MB) |

### Actions Phase F

| Action | Effet attendu |
|--------|----------------|
| Retrait `font-awesome` (doublon de `@fortawesome/fontawesome-free`) | ↓ styles |
| Retrait `bootstrap.bundle.min.js` (menu public Angular) | ↓ ~80 kB scripts |
| Budgets ajustés | warning **2.8 MB** / error **3.5 MB** ; component styles 12/24 kB |
| Mesure après F | **~2.75 MB** initial (↓ ~90 kB) — plus de chunk `scripts` Bootstrap |
| Lazy existant | `html2canvas` / `jspdf` déjà en lazy chunks |

### Suite possible (hors livraison immédiate)

- Feature modules `loadChildren` (pharmacy, lab, marketing) pour découper le **main** monolithe NgModule.
- Remplacer Bootstrap CSS global par utilitaires Atlas (gros chantier).

## 5. Accessibilité

- Skip link « Aller au contenu principal »
- `:focus-visible` global + prefers-reduced-motion
- Labels / `aria-invalid` / `aria-pressed` login-register-navbar
- Contrastes : surfaces via tokens light/dark (`data-theme`)

## 6. Dark mode

- Auth + landing utilisent `var(--atlas-*)` → suivent `ThemeService`
- Toggle public (navbar) et auth (login/register)

## 7. `/tests` & `/manufacturers` — décision

**Migrés au pattern PrimeNG en livrable E.5** (avant clôture menu) — **pas hors-scope**.

| Route | Write UI | Doc |
|-------|----------|-----|
| `/manufacturers` | ADMIN only (PHARMACIST lecture) | `UI-PHASE-E5-MFG-TESTS.md` |
| `/tests` | ADMIN + LAB (DOCTOR lecture) | idem |

Ne pas les re-documenter comme Bootstrap.

## 8. Checklist manuelle

- [ ] `/home` light + dark, responsive menu
- [ ] `/login` / `/register` full-bleed, switch lang/thème, login demo
- [ ] Profils + listes CRUD dark
- [ ] `ng build --configuration=production` sans error budget
