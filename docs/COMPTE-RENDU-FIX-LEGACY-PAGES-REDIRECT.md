# Compte rendu — Correctif P1 : Pages legacy Square Hospital → redirect

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Pages legacy Square Hospital — Moyenne / P1 (crédibilité) |
| **Statut** | **Corrigé** |

---

## 1. Problème

- Routes publiques `cardiac`, `childdepart`, `generaldepart`, `neurodepart`, `orthodepart`
- Composants copiés d’un template **Square Hospital** (images externes, anglais hardcodé)
- Dissonance avec le shell Atlas Santé (i18n fr/en, design system)
- Liens home (`bodyhome`) pointaient encore vers ces URLs

---

## 2. Solution

### Redirects Angular

| Ancienne route | Nouvelle |
|----------------|----------|
| `/cardiac` | **`/doctorshome`** |
| `/childdepart` | **`/doctorshome`** |
| `/generaldepart` | **`/doctorshome`** |
| `/neurodepart` | **`/doctorshome`** |
| `/orthodepart` | **`/doctorshome`** |

Fichier : `features/public/public-routing.module.ts`  
(`redirectTo: 'doctorshome', pathMatch: 'full'`)

### Module public allégé

- `PublicModule` ne déclare plus les 5 composants département legacy
- Seul `DoctorshomeComponent` reste pour la liste médecins unifiée
- Fichiers source legacy conservés sur disque (non bundlés) — pas de rupture si réutilisation future

### Liens home

`bodyhome.component.ts` : services cardio / pédiatrie / neuro → `/doctorshome`  
(lab reste `/departmenthome`)

---

## 3. Tests

```bash
# Routes compilent dans le module public
cd angularProject && npx ng build --configuration=production
```

Vérification manuelle : naviguer `/cardiac` → URL finale `/doctorshome`.

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Pages Square Hospital routées | 5 | **0** (redirect) |
| Bundle public | 5 composants dept | **1** doctorshome |
| Item #23 | Ouvert | **Corrigé** |

---

## 5. Phrase soutenance (10 s)

> « Les pages départements copiées du template Square Hospital redirigent vers notre liste médecins unifiée Atlas, sans contenu hardcodé externe. »

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
