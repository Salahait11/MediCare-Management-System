# Dashboards KPI + animations + routerLink

## KPI par rôle

| Rôle | Indicateurs principaux |
|------|------------------------|
| **Admin** | Users, médecins, patients, RDV, CA MAD, stock bas, départements, rapports |
| **Médecin** | Mes RDV, mes ordonnances, patients, médicaments, rapports, tests |
| **Pharmacien** | Médicaments, stock bas, unités, factures, CA, factures en attente |
| **Labo** | Tests, rapports, patients, médecins |
| **Réception** | RDV, RDV ouverts, médecins, patients, départements |
| **Infirmier** | RDV, patients, médecins, départements |
| **Patient** | Mes RDV, ordonnances, rapports, factures |

- API : `GET /api/dashboard/kpis` (JWT requis) — payload `kpis` + `charts` (Phase C, données DB)
- UI : route **`/dashboard`** (après login)
- Cartes cliquables + liens rapides + 2–3 graphiques Chart.js (PrimeNG) selon le rôle  
  Détails : `docs/UI-PHASE-C-DASHBOARD-CHARTS.md`

## Animations

Transitions fade + slide entre pages (`routeAnimations` + `BrowserAnimationsModule`).

## Navigation SPA

Derniers `href` internes convertis en `routerLink` (profils, etc.).

## Rebuild

```powershell
docker compose up --build -d
```

Login → `/dashboard` avec KPI selon le rôle.
