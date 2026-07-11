# Phase C — Dashboard + charts (Chart.js / PrimeNG)

**Statut :** livrée  
**Contrainte :** séries **uniquement** depuis la base via `GET /api/dashboard/kpis` (pas de mock).  
KPI existants **conservés** ; 2–3 graphiques ajoutés selon le rôle.

---

## API

Même endpoint :

```http
GET /api/dashboard/kpis
Authorization: Bearer …
```

Réponse :

```json
{
  "successful": true,
  "data": {
    "kpis": { "...": "inchangé" },
    "charts": {
      "appointmentsByMonth": { "labels": ["2026-02", "..."], "values": [2, 0, ...] },
      "usersByRole": { "labels": ["ADMIN", "DOCTOR", ...], "values": [...] },
      "staffByDepartment": { "labels": ["..."], "values": [...] },
      "revenueByMonth": { "labels": ["..."], "values": [...] },
      "prescriptionsByMonth": { "labels": ["..."], "values": [...] },
      "stockHealth": { "labels": ["OK", "LOW"], "values": [...] },
      "activitySnapshot": { "labels": ["APPOINTMENTS", ...], "values": [...] },
      "monthsWindow": 6,
      "source": "database"
    }
  }
}
```

### Origine des séries

| Série | Source DB |
|-------|-----------|
| `appointmentsByMonth` | `appointments.date` (filtré médecin/patient si rôle concerné) |
| `prescriptionsByMonth` | `prescriptions.prescriptionDate` (idem scope) |
| `revenueByMonth` | `bills.invoiceDate` ou `createdAt` + `totalAmount` |
| `usersByRole` | `users.role` counts |
| `staffByDepartment` | users non-patient liés à `departments` |
| `stockHealth` | `medicines.stock` vs seuil 10 |
| `activitySnapshot` | compteurs réels selon le rôle |

Fenêtre : **6 derniers mois** (mois sans événement → 0, pas de fausse donnée).

---

## Frontend

- `primeng/chart` (`ChartModule`) + `chart.js` (déjà en deps Phase A)
- `dashboard.component` : KPI cards inchangés + grille `p-chart`
- i18n : clés `CHART.*` (FR/EN)

### Graphiques affichés par rôle (max 3)

| Rôle | Charts |
|------|--------|
| ADMIN | RDV (line), rôles (doughnut), CA MAD (bar) |
| DOCTOR | Mes RDV, ordonnances, activité |
| PHARMACIST | CA, stock OK/bas, activité |
| LAB | Activité, staff/service, rôles |
| RECEPTIONIST / NURSE | RDV, staff/service, rôles |
| PATIENT | Mes RDV, mon activité, ordonnances |

---

## Fichiers

```text
projectSpringBoot/.../service/DashboardService.java   # + buildCharts()
angularProject/src/app/shared/dashboard/*
angularProject/src/app/app.module.ts                  # ChartModule
angularProject/src/assets/i18n/{fr,en}.json           # CHART.*
```

---

## Vérification

```powershell
docker compose up --build -d
# ou rebuild backend + ng serve
```

1. Login admin → 3 charts sous les KPI  
2. Valeurs cohérentes avec les listes (RDV, users, factures)  
3. Dark mode : axes lisibles  
4. Autre rôle → charts adaptés, pas de régression KPI  

---

## Suite (Phase D)

Users CRUD pilot : Dialog list + Drawer form (PrimeNG), hors shell.
