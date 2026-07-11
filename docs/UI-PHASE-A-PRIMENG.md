# Phase A — Tokens SCSS + PrimeNG Aura

**Statut :** livrée  
**Objectif :** fondations design system + config PrimeNG, **sans** refonte shell/CRUD encore.

---

## Packages installés

```bash
npm install primeng@18 primeicons chart.js @primeng/themes
```

| Package | Rôle |
|---------|------|
| `primeng@18` | Composants UI |
| `@primeng/themes` (+ `@primeuix/themes`) | Preset **Aura** |
| `primeicons` | Icônes PrimeNG |
| `chart.js` | Prêt pour Phase C (Dashboard charts) |

---

## Fichiers créés / modifiés

| Fichier | Description |
|---------|-------------|
| `src/styles/tokens/_variables.scss` | Design tokens SCSS + CSS variables light/dark |
| `src/styles/_atlas-base.scss` | Layout shell existant (compat) |
| `src/styles/_prime-overrides.scss` | Pont léger PrimeNG ↔ Atlas |
| `src/styles.scss` | Entry styles (remplace `styles.css` dans angular.json) |
| `src/app/core/primeng.config.ts` | Preset **AtlasAura** + `providePrimeNG` |
| `src/app/app.module.ts` | `providePrimeNG(atlasPrimeNGConfig)` |
| `angular.json` | `primeicons.css` + `styles.scss` |
| `src/index.html` | Police **Inter** ; jQuery CDN retiré |

> `src/styles.css` reste en place (non référencé) — peut être supprimé plus tard.

---

## Config PrimeNG (résumé)

```ts
// app/core/primeng.config.ts
export const AtlasAura = definePreset(Aura, {
  semantic: { primary: { /* teal 50–950, 600 = #0d9488 */ } }
});

export const atlasPrimeNGConfig = {
  ripple: true,
  inputVariant: 'outlined',
  theme: {
    preset: AtlasAura,
    options: {
      darkModeSelector: '[data-theme="dark"]', // = ThemeService existant
      cssLayer: false
    }
  }
};
```

Dark mode : déjà piloté par `ThemeService` → `data-theme="dark"` sur `<html>`.

---

## Comment vérifier (smoke test)

1. Rebuild :
```powershell
cd angularProject
npm run build -- --configuration=production
```
ou
```powershell
docker compose up --build -d
```

2. L’app doit démarrer **comme avant** (shell, login, dashboard KPI).  
3. Aucun composant PrimeNG n’est encore utilisé dans les templates métier (Phase B+).

### Smoke optionnel (composant test)

Si tu veux confirmer que Aura charge, on pourra ajouter en Phase B un simple `p-button` sur le dashboard.

---

## Prochaine phase (après ton OK)

**Phase B — AppShell**  
Header + sidebar responsive (PrimeNG Drawer mobile si besoin), sans encore refaire tous les CRUD.

---

## Notes

- Bootstrap 5 **conservé** temporairement pour la landing / pages non migrées.  
- NgModule **conservé** (pas de standalone).  
- `@primeng/themes@21` tire `@primeuix/themes` (chemin moderne) ; compatible via `providePrimeNG` de primeng@18.
