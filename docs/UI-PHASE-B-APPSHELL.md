# Phase B — AppShell (header + sidebar + drawer mobile)

**Statut :** livrée — `ng build --configuration=production` OK  
**Ne casse pas :** services métier, guards, i18n (réutilise `t`, AuthService, LayoutService, ThemeService).

---

## Ce qui change

| Avant | Après |
|-------|--------|
| `app-navbar` + `app-sidebar` dans `app.component` | **`app-shell`** encapsule header + nav |
| Sidebar custom mobile (backdrop) | **PrimeNG `p-drawer`** mobile |
| Boutons header Bootstrap | **`p-button` / `p-avatar`** (Aura) |
| Icônes FA seulement | **PrimeIcons** dans le menu shell |

Anciens composants `Login-Page/navbar` et `Login-Page/sidebar` restent dans le module (non utilisés par le shell) pour éviter un gros delete — nettoyage possible en Phase E.

---

## Fichiers

```text
src/app/layout/
  app-shell/          # conteneur auth (header + desktop sidebar + drawer + content)
  app-header/         # logo, FR/EN, thème, profil
  app-nav-menu/       # menu par rôle (réutilisé desktop + mobile)

src/app/app.component.html   # utilise <app-shell>
src/app/app.module.ts        # déclarations + Button/Drawer/Avatar/Tooltip
src/app/core/layout.service.ts  # + setMobileOpen / openMobile (drawer)
src/app/shared/dashboard/dashboard.component.html  # smoke p-button refresh
```

---

## Smoke test Aura (dashboard)

Sur `/dashboard`, le bouton **Actualiser** est un **`p-button`** PrimeNG (icône `pi-refresh`, outlined, loading).

Si le bouton a le style teal Aura → thème OK.

---

## Comportement responsive

| Viewport | Sidebar |
|----------|---------|
| ≥ 992px | Aside fixe, collapsible (icône ☰) |
| < 992px | ☰ ouvre **p-drawer** gauche ; navigation ferme le drawer |

---

## Vérification

```powershell
docker compose up --build -d
```

1. Login → shell header + sidebar  
2. Réduire la fenêtre → ☰ ouvre le drawer PrimeNG  
3. Dashboard → bouton Actualiser style Aura  
4. FR/EN + dark mode toujours OK  

---

## Suite (Phase C)

Dashboard + charts Chart.js (PrimeNG Chart) — après validation visuelle Phase B.
