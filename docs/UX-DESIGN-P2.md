# P2 — UX / Design 2026

Date : 2026-07-11

## Problèmes 4.3 → solutions

| Problème | Solution |
|----------|----------|
| Template daté + jQuery lourd | Shell moderne + **plus de jQuery / slimscroll** |
| Bootstrap 4 + 5 mélangés | **Bootstrap 5 npm uniquement** (`angular.json`) |
| `href` SPA cassée | `routerLink` (menus, médecins, RDV) |
| Formulaire RDV landing décoratif | CTA → **`/doappointment`** (vrai formulaire) |
| Sidebar jQuery `display:none` | **Sidebar Angular** (sous-menus `openMenus`) |
| Pas de design system | CSS variables Atlas (`styles.css`) |
| Pas de dark mode | `ThemeService` + toggle lune/soleil |
| Pas de toasts / skeletons | `ToastService` + `app-skeleton` + empty states |
| Payroll / salary / leave vides | **Retirés** (redirect → Apparence) |

## Où trouver les réglages

- Header : **FR / EN** + **thème** + menu utilisateur  
- Route : `/settings/appearance`  
- Route : `/settings/language`

## Rebuild

```powershell
docker compose up --build -d
```

Bundle frontend allégé (~1.68 MB vs ~1.90 MB) grâce à la suppression de jQuery.

## Suite (optionnel)

- Dashboards KPI par rôle  
- Compléter les derniers `href` isolés  
- Animations page transitions
