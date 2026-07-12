# Compte rendu — Correctif P1 : Bundle FE 5,7 Mo → lazy routes + tree-shaking

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Bundle FE 5,7 Mo — Haute / P1 (UX mobile) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- Tous les écrans déclarés dans `AppModule` (eager)
- Un seul `main.js` ~**5,5–5,7 Mo**
- Chart.js, jspdf/html2canvas, listes PrimeNG chargés dès l’accueil
- TTI mobile / 3G catastrophique

---

## 2. Solution

### Lazy-loaded feature modules

| Module | Contenu | Chunk (raw) |
|--------|---------|-------------|
| `PublicModule` | home, contact, doctors, depts marketing | ~106 kB |
| `AuthModule` | login, register, welcome | ~38 kB |
| `HubModule` | dashboard (+ Chart.js), profil, settings | ~253 kB |
| `AdminModule` | users, departments, manufacturers | ~73 kB |
| `AppointmentsModule` | RDV list/create | ~37 kB |
| `PharmacyModule` | medicines, bills, PDF (jspdf) | ~479 kB |
| `LabModule` | reports, tests | ~50 kB |
| `PrescriptionsModule` | ordonnances | ~22 kB |

Shell root (`AppModule`) : navbar, footer, app-shell, toast, guards/providers only.

### Tree-shaking / exclusions

- Composants legacy **non déclarés** (profils anciens, payroll, salary, leave, medicine-update, report-update) → hors bundle
- `ChartModule` **uniquement** dans `HubModule` (pas le shell)
- jspdf / html2canvas **uniquement** dans le chunk pharmacy
- CSS Font Awesome : `fontawesome` + `solid` + `v4-shims` au lieu de `all.min.css`
- Optimization prod : minify scripts/styles + `inlineCritical`
- `SharedModule` pour pipes / PrimeNG commun (chunk partagé)

### Budgets Angular (`angular.json`)

| Type | Warning | Error |
|------|---------|-------|
| initial | 2,2 Mo | 3,0 Mo |
| anyScript | 1,5 Mo | 2,5 Mo |

### Prefetch

`PreloadAllModules` : après le premier paint, les chunks lazy sont préchargés en idle (navigation suivante instantanée).

---

## 3. Preuve build production

```
Initial chunk files          Raw size    Transfer (est.)
chunk-*.js (shared)          989 kB      198 kB
styles-*.css                 335 kB       44 kB
main-*.js                    223 kB       38 kB
polyfills                    35 kB        11 kB
────────────────────────────────────────────────
Initial total                1.59 MB     294 kB

Lazy: pharmacy 479 kB | hub 253 kB | public 106 kB | …
```

| Métrique | Avant | Après |
|----------|-------|-------|
| `main.js` monolithe | **~5,5 Mo** | **~223 kB** |
| Total initial | ~5,7 Mo+ | **~1,59 Mo** |
| Transfert compressé (est.) | ~1 Mo+ | **~294 kB** |
| Code-split features | Non | **8 modules lazy** |

```bash
cd angularProject
npm run build
```

---

## 4. Fichiers principaux

| Zone | Fichiers |
|------|----------|
| Root slim | `app.module.ts`, `app-routing.module.ts` |
| Shared | `shared/shared.module.ts` |
| Features | `features/{public,auth,hub,admin,appointments,pharmacy,lab,prescriptions}/` |
| Roles | `security/route-roles.ts` |
| Build | `angular.json` (budgets, FA CSS, optimization) |
| Scripts | `package.json` → `build:stats`, `analyze` |

---

## 5. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Bundle initial | 5,7 Mo | **~1,6 Mo** |
| Lazy routes | Non | **Oui** |
| Note perf FE | Faible | Améliorée |
| Item #12 Bundle FE | Ouvert | **Corrigé** |
| Global estimé | 75 | **77 / 100** |

---

## 6. Phrase soutenance (20 s)

> « Le frontend chargeait 5,7 Mo d’un coup. Nous avons découpé l’app en modules lazy — pharmacie, labo, dashboard, admin — avec tree-shaking des écrans legacy. Le bundle initial est passé à environ 1,6 Mo, et jspdf/Chart.js ne se téléchargent que quand on ouvre l’écran concerné. »

---

## 7. Suite

- Lazy routes Angular **standalone** + `loadComponent` (fin des NgModules)
- Remplacer Bootstrap global par utilitaires SCSS Atlas (encore ~230 kB CSS)
- Icônes : migrer dashboard `fa-*` → PrimeIcons (retirer FA)
- `NgOptimizedImage` + compression assets marketing
- Source-map explorer en CI (`npm run build:stats`)

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
