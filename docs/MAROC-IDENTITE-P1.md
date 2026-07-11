# P1 — Identité Maroc & langues FR/EN

Date : 2026-07-11

## Identité unifiée

| Élément | Valeur |
|---------|--------|
| Nom | **Clinique Atlas Santé** |
| Domaine | `www.clinique-atlas.ma` |
| Email | `contact@clinique-atlas.ma` |
| Téléphone | `+212 522 000 000` |
| Adresse | Boulevard Zerktouni, Casablanca 20000, Maroc |
| Devise | **MAD** (dirham) |
| Fuseau | Africa/Casablanca |

Constantes frontend : `angularProject/src/app/core/branding.ts`

---

## Langues (FR + EN)

- Fichiers : `assets/i18n/fr.json`, `assets/i18n/en.json`
- Service : `LanguageService` (préférence `localStorage` clé `appLang`)
- Pipe : `{{ 'KEY' | t }}`
- **Défaut : Français (`fr`)**
- Changement :
  - Navbar publique (boutons **FR / EN**)
  - Page login
  - **Paramètres → Language** : route `/settings/language` (utilisateur connecté)
- Champ user `preferredLanguage` : appliqué après login

---

## Données patient Maroc

| Champ | Type | Exemple |
|-------|------|---------|
| `cell` | String | `+212 661-100-200` |
| `cin` | String | `BE220002` |
| `amoNumber` | String (optionnel) | `AMO-2026-001` |
| `preferredLanguage` | `fr` \| `en` | `fr` |

---

## Seed (base vide)

Mot de passe : `Demo@2026`

| Email | Rôle | Nom |
|-------|------|-----|
| admin@clinique-atlas.ma | ADMIN | Youssef El Amrani |
| dr.benali@clinique-atlas.ma | DOCTOR | Dr. Amina Benali |
| dr.alaoui@clinique-atlas.ma | DOCTOR | Dr. Karim Alaoui |
| pharma@clinique-atlas.ma | PHARMACIST | Sara Idrissi |
| labo@clinique-atlas.ma | LAB | Hassan Tazi |
| reception@clinique-atlas.ma | RECEPTIONIST | Nadia Bennani |
| infirmiere@clinique-atlas.ma | NURSE | Fatima Zahra |
| patient@clinique-atlas.ma | PATIENT | Omar Chraibi |

Départements seedés : Cardiologie, Pédiatrie, Chirurgie générale, Neurologie, Orthopédie, Urgences, Maternité, Laboratoire, Pharmacie.

Alias `@gmail.com` conservés pour compatibilité docs/screenshots.

---

## MAD

- Pipe Angular : `{{ amount | mad }}` → `1 250,00 MAD`
- Champ `Bill.currency` défaut `MAD`
- Landing : tarifs exemple 850 / 250 / 300 MAD

---

## Reset base (recommandé après P1)

```powershell
docker compose down -v
docker compose up --build -d
```

Nécessaire si la colonne `cell` était encore en `int` ou si d’anciens users existent.
