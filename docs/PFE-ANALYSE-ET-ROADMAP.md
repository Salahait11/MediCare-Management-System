# PFE — Analyse complète & Plan d'action

**Projet :** Hospital Management System (Angular + Spring Boot + MySQL)  
**Objectif :** Adapter, moderniser et professionnaliser pour un **PFE au Maroc**  
**Formation :** Licence **DevOps & Développement Full Stack**  
**Horizon tech / design :** 2026  
**Date du document :** 2026-07-11  
**Statut :** Document de référence — backlog à exécuter

---

## Table des matières

1. [Contexte et objectif](#1-contexte-et-objectif)
2. [État actuel du projet](#2-état-actuel-du-projet)
3. [Points forts à conserver](#3-points-forts-à-conserver)
4. [Problèmes critiques](#4-problèmes-critiques)
5. [Adaptation Maroc](#5-adaptation-maroc)
6. [Design & UX 2026](#6-design--ux-2026)
7. [Modernisation technique](#7-modernisation-technique)
8. [Améliorations fonctionnelles](#8-améliorations-fonctionnelles)
9. [Roadmap PFE (phases)](#9-roadmap-pfe-phases)
10. [Backlog priorisé (checklist)](#10-backlog-priorisé-checklist)
11. [Scénario de démo jury](#11-scénario-de-démo-jury)
12. [Structure cible du dépôt](#12-structure-cible-du-dépôt)
13. [Critères de notation PFE](#13-critères-de-notation-pfe)
14. [Décisions à prendre](#14-décisions-à-prendre)
15. [Prochaine action immédiate](#15-prochaine-action-immédiate)

---

## 1. Contexte et objectif

### 1.1 Situation

Le projet est un **système de gestion hospitalière** (HMS) full stack :

| Partie | Technologie | Rôle |
|--------|-------------|------|
| Frontend | Angular 18 | Interface web multi-rôles |
| Backend | Spring Boot 3.3 / Java 17 | API REST + sécurité JWT |
| Base de données | MySQL 8 | Persistance |
| Infra | Docker Compose + nginx | Exécution locale / démo |

### 1.2 Problème

Le projet ressemble encore à un **template générique** (contenu type Asie du Sud : Dhaka, noms type Raju, Lorem Ipsum, téléphone `+012…`), avec une **UI datée** et des **failles sécurité / DevOps** insuffisantes pour un PFE 2026 au Maroc.

### 1.3 Objectif PFE

Transformer le projet en solution crédible :

- **Contextualisée Maroc** (FR, MAD, CIN, +212, seed marocain, identité clinique)
- **Design & UX modernes** (2026)
- **Fonctionnelle** (parcours métier bout-en-bout)
- **Sécurisée** (JWT + RBAC réel)
- **DevOps** (CI/CD, Docker prod-ready, health, doc)

### 1.4 Hors scope (volontaire)

- Certification HDS / conformité légale complète santé
- Paiement en ligne réel (CMI, etc.)
- Application mobile native
- IA médicale diagnostic (sauf chatbot d’accueil optionnel)

---

## 2. État actuel du projet

### 2.1 Stack

| Couche | Techno actuelle | Niveau |
|--------|-----------------|--------|
| Frontend | Angular 18 (NgModules), Bootstrap 5, jQuery legacy, Font Awesome | Moyen |
| Backend | Spring Boot 3.3.3, Java 17, JPA, Security + JWT | Moyen |
| Base | MySQL 8 | OK |
| Infra | Docker Compose (3 services), multi-stage Dockerfiles, nginx reverse proxy | Bon pour DevOps |
| CI/CD | Dossier `.github/workflows` **vide** | Manquant |
| Tests | Quelques tests unitaires backend | Faible |
| i18n | Anglais + Lorem Ipsum | Non localisé |

### 2.2 Rôles métier existants

| Rôle | Capacités actuelles | Maturité |
|------|---------------------|----------|
| Admin | Users, départements, fabricants | Moyen |
| Médecin (DOCTOR) | Ordonnances, RDV, médicaments | Moyen |
| Pharmacien | Stock, factures médicaments | Moyen |
| Laborantin (LAB) | Tests, rapports | Moyen |
| Réceptionniste | RDV, affectation médecins | Moyen |
| Patient | Profil (limité) | Faible |
| Infirmier (NURSE) | Profil (quasi vide côté métier) | Faible |

### 2.3 Architecture actuelle

```
Browser
   │
   ▼
Frontend (nginx :4200)
   │  /api  et  /images  (proxy)
   ▼
Spring Boot (:8080)
   │
   ▼
MySQL (:3306 dans Docker, :3307 sur l’hôte)
```

### 2.4 Modules backend (entités)

- `Appointment`, `Bill`, `Department`, `Diagnostics`
- `Manufacturer`, `Medicine`, `Prescription`, `Report`, `TestEntity`
- Sécurité : `User`, `Role`, JWT, DataSeeder

### 2.5 Verdict global

| Axe | Note indicative | Commentaire |
|-----|-----------------|-------------|
| Full stack | 7/10 | Stack solide et cohérente |
| DevOps | 5/10 | Docker OK, CI/CD absent |
| Sécurité | 3/10 | API quasi ouverte |
| UX / Design | 4/10 | Template 2018–2020 |
| Contextualisation MA | 3/10 | Footer MA, reste générique |
| Métier bout-en-bout | 5/10 | Modules isolés, peu de workflow |
| Qualité / tests | 4/10 | Couverture faible |

**Conclusion :** bon squelette pour un PFE, **pas encore** un produit crédible « clinique marocaine 2026 ».

---

## 3. Points forts à conserver

1. **Stack full stack réelle** : Angular + Spring Boot + MySQL — alignée licence DevOps & Full Stack.
2. **Docker Compose opérationnel** : 1 commande, healthchecks, volumes, multi-stage builds.
3. **RBAC multi-rôles** (7 rôles) : bon fil rouge métier pour la soutenance.
4. **JWT + BCrypt** déjà en place (à durcir, pas à jeter).
5. **Domaine métier riche** : RDV, ordonnances, labo, pharmacie, facturation.
6. **Proxy nginx `/api`** : bonne pratique production-like.
7. **DataSeeder** : base pour comptes démo (à marocaniser).
8. **PDF factures** (jspdf/html2canvas) : à garder et francisiser.

---

## 4. Problèmes critiques

### 4.1 Sécurité (P0 — bloquant)

| Problème | Détail | Fichier / zone |
|----------|--------|----------------|
| API ouverte | `.requestMatchers("/api/**").permitAll()` avec TODO | `SecurityConfig.java` |
| JWT secret volatile | Secret régénéré à chaque redémarrage via `KeyGenerator` | `JwtService.java` |
| Mot de passe démo faible | `123` | `DataSeeder.java`, README |
| RoleGuard peu utilisé | Routes admin/pharma souvent sans garde | `app-routing.module.ts` |
| AuthGuard incomplet | Plusieurs routes sensibles accessibles sans login | Routing frontend |
| Pas de refresh token | Session JWT simple 24h | Auth backend |
| Pas d’audit | Aucun journal d’accès | — |
| Pas de rate limiting | Login brute-force possible | — |

**Action obligatoire :** retirer le `permitAll` global, appliquer les autorisations par rôle, configurer un secret JWT stable via variable d’environnement.

### 4.2 Contenu & identité (pas encore « Maroc »)

| Zone | Problème actuel | Cible |
|------|-----------------|-------|
| Navbar | `www.carehealth.com`, `+012 345 6789` | Domaine `.ma`, `+212` |
| Landing | Lorem Ipsum, « World's Best… » | Texte FR, clinique marocaine |
| Data seed | Doctor Raju, emails génériques | Noms marocains, `@clinique-….ma` |
| SQL dump | Dhaka, Azimpur | Casablanca / Rabat / villes MA |
| Monnaie | Montants sans devise | **MAD** |
| Identité patient | Pas de CIN, pas d’AMO/CNSS | CIN (+ option AMO) |
| Téléphone | `int cell` / formats invalides | String `+212 6XX…` |
| Langue | 100 % anglais | **Français** (défaut) |
| Footer | Déjà Casablanca / carehealth.ma | **Unifier** tout le site |

### 4.3 UX / Design (style daté)

- Template « Care Health Center » + jQuery + plugins CSS/JS lourds.
- Mélange Bootstrap 4 (assets) + Bootstrap 5 (npm).
- Liens `href` au lieu de `routerLink` (mauvaise SPA).
- Formulaires RDV de la landing **non branchés** (décoratifs).
- Sidebar jQuery (slimscroll, submenu `display:none`).
- Pas de design system, dark mode, skeleton loaders, toasts modernes.
- Payroll / salary / leave = **écrans quasi vides** (nuisible en démo).

### 4.4 Architecture & dette technique

| Problème | Impact PFE |
|----------|------------|
| Angular NgModule monolithe (pas standalone / lazy) | App lourde, peu « Angular moderne » |
| Entités exposées dans les controllers (peu de DTO) | Couplage, fuite de champs |
| `User` god-object (champs doctor + nurse) | Modèle fragile |
| `phone` en `int` (Bill) | Bugs (overflow, zéros) |
| Pas de Swagger / OpenAPI | Doc API faible |
| 0 workflow CI/CD | Manque volet DevOps |
| Tests minimes | Note qualité limitée |
| `db.json` (json-server) en parallèle MySQL | Confusion / dette |

### 4.5 Logique métier incomplète

- Pas de statuts RDV (`PENDING` / `CONFIRMED` / `CANCELLED` / `DONE`).
- Pas de créneaux / planning structuré.
- Facturation basique (pas de TVA, pas de lignes de soins, pas AMO).
- Ordonnance ↔ pharmacie peu reliée.
- Patient ne voit pas vraiment RDV / résultats / factures.
- Infirmier sous-exploité.
- Pas de notifications.
- Pas de dashboard KPI (RDV du jour, stock bas, CA en MAD).

---

## 5. Adaptation Maroc

### 5.1 Identité produit (à valider)

| Élément | Proposition A | Proposition B | Proposition C |
|---------|---------------|---------------|---------------|
| Nom | Clinique Atlas Santé | Hôpital Digital Maroc (HDM) | MediCare MA |
| Ville | Casablanca | Rabat | Marrakech (ou ville d’étude) |
| Domaine fictif | `clinique-atlas.ma` | `hdm.ma` | `medicare.ma` |
| Téléphone | `+212 522-000-000` | à définir | à définir |
| Devise | **MAD** | **MAD** | **MAD** |
| Langue UI | FR (défaut) + EN optionnel | idem | idem |
| Fuseau | `Africa/Casablanca` | idem | idem |

> **À décider avant le code de branding** : nom officiel + ville + palette.

### 5.2 Champs métier marocains

#### Patient / Utilisateur

- [ ] CIN (format marocain, String)
- [ ] Téléphone `+212 6XX-XXXXXX` (String, **jamais** int)
- [ ] Ville / région (ex. Casablanca-Settat)
- [ ] Sexe, date de naissance, adresse structurée
- [ ] (Optionnel) n° AMO / CNSS, type couverture : AMO / mutuelle / payant

#### Facturation

- [ ] Montants en `BigDecimal` + devise **MAD**
- [ ] TVA 20 % (configurable)
- [ ] Statuts : Brouillon / Émise / Payée / Annulée
- [ ] Modes de paiement : Espèces, Carte, Virement, Chèque
- [ ] Mentions légales facture (raison sociale, ICE **fictif** pour démo)

#### Pharmacie / Labo

- [ ] Fabricants / libellés réalistes (démo)
- [ ] Unités et dosages standards
- [ ] Alertes stock bas

### 5.3 Seed data Maroc

- [ ] Noms marocains (ex. Dr. Amina Benali, Karim El Fassi…)
- [ ] Départements : Cardiologie, Pédiatrie, Chirurgie générale, Neurologie, Orthopédie, Urgences, Maternité, Laboratoire, Pharmacie
- [ ] Emails `@clinique-atlas.ma` (ou domaine choisi)
- [ ] Mot de passe démo fort documenté (ex. `Demo@2026`)
- [ ] Adresses : Casablanca, Rabat, Marrakech, etc.

### 5.4 Contenu landing (remplacer le Lorem)

- [ ] Mission : digitalisation des soins au Maroc
- [ ] Horaires réalistes
- [ ] Services : RDV en ligne, résultats labo, ordonnances, facturation
- [ ] Mention : projet académique PFE (licence DevOps & Full Stack)
- [ ] Contact + (optionnel) carte OpenStreetMap

### 5.5 Cadre réglementaire (niveau PFE)

Ne pas prétendre être certifié HDS/RGPD complet, mais **montrer la réflexion** :

- [ ] Consentement patient (case à cocher / mention)
- [ ] Journal d’accès (audit log)
- [ ] Rôles stricts
- [ ] Politique de mots de passe
- [ ] Note mémoire : données de santé sensibles

---

## 6. Design & UX 2026

### 6.1 Direction visuelle

| Aspect | Ancien | Cible 2026 |
|--------|--------|------------|
| Style | Template médical Bootstrap classique | Design system, cards, soft shadows, radius 12–16px |
| Couleurs | Bleu primary générique | Vert médical + bleu nuit + accent soft |
| Typo | Défaut Bootstrap | Inter / Plus Jakarta Sans / DM Sans |
| Icônes | Font Awesome 4/6 mélangés | Lucide, Phosphor, **ou FA6 seul** |
| Layout app | Sidebar jQuery | Sidebar Angular pure, collapsible, mobile-first |
| Dashboards | Quasi absents | KPI cards + charts |
| Feedback | Alerts basiques | Toasts, empty states, skeletons |
| Accessibilité | Faible | Contraste, focus, labels FR |

### 6.2 Parcours UX prioritaires

1. **Patient** : RDV en 3 clics → confirmation → historique.
2. **Réception** : planning du jour → affectation médecin.
3. **Médecin** : patients du jour → ordonnance → demande labo.
4. **Pharmacie** : ordonnance → délivrance → facture MAD.
5. **Labo** : tests → rapport → consultation patient.
6. **Admin** : users, rôles, stats, audit.

### 6.3 Stack UI recommandée (réaliste)

| Choix | Avantage | Effort |
|-------|----------|--------|
| **A.** Angular + Bootstrap 5 custom (CSS variables) | Rapide, cohérent avec l’existant | Faible–moyen |
| **B.** Angular Material | Look pro, composants riches | Moyen |
| **C.** PrimeNG | Très pro dashboards/admin | Moyen–élevé |

**Recommandation PFE :** option **A** pour livrer vite, ou **B** si le jury valorise fort le design.

### 6.4 Nettoyage UI obligatoire

- [ ] Supprimer jQuery et plugins legacy non nécessaires
- [ ] Remplacer tous les `href` navigation par `routerLink`
- [ ] Unifier Bootstrap (plus de mix 4/5)
- [ ] Brancher ou retirer les formulaires décoratifs de la landing
- [ ] Sidebar 100 % Angular (plus de `display:none` jQuery)
- [ ] Empty states FR pour listes vides
- [ ] Toasts de succès / erreur

---

## 7. Modernisation technique

### 7.1 Frontend

| Actuel | Cible | Priorité |
|--------|-------|----------|
| NgModules monolithe | Standalone + lazy routes par rôle | P2 |
| CSS éparpillé + assets jQuery | SCSS design tokens + layout shells | P2 |
| Pas de state global clair | Signals Angular + services | P2 |
| AuthGuard partiel | AuthGuard + RoleGuard partout | **P0** |
| html2canvas / jspdf | Garder, factures FR + MAD | P1 |
| UI anglais | i18n FR (ngx-translate ou `@angular/localize`) | P1 |

### 7.2 Backend

| Actuel | Cible | Priorité |
|--------|-------|----------|
| Controllers CRUD bruts | DTO + validation `@Valid` | P1 |
| Security `permitAll` | `@PreAuthorize` / règles par rôle | **P0** |
| JWT secret volatile | Secret dans `.env` / Docker secrets | **P0** |
| Pas d’API docs | springdoc-openapi (Swagger UI) | P1 |
| Pas d’audit | Table `audit_logs` | P2 |
| Java 17 / Boot 3.3 | OK (Java 21 optionnel) | — |
| Exceptions ad hoc | `@ControllerAdvice` global | P1 |
| Types phone en int | String partout | **P0** |

### 7.3 DevOps (cœur de la licence)

| Élément | Action | Priorité |
|---------|--------|----------|
| CI GitHub Actions | Build FE + BE, tests, lint, docker build | **P1** |
| CD simple | Images GHCR ou démo cloud (optionnel) | P2 |
| Compose | `docker-compose.yml` (dev) + `docker-compose.prod.yml` | P1 |
| Observabilité | Health endpoints + logs ; bonus Prometheus/Grafana | P2 |
| Qualité | JaCoCo coverage ; bonus SonarQube | P2 |
| Secrets | `.env` + `.gitignore` strict | **P0** |
| Infra as Code | Terraform minimal ou manifests K8s (bonus) | P3 |

### 7.4 Tests

| Zone | Minimum PFE |
|------|-------------|
| Backend unit | Services critiques (Auth, Appointment, Bill, Medicine) |
| Backend integration | 1–2 tests API (MockMvc) |
| Frontend | Tests composants login + 1 liste critique (optionnel) |
| E2E | Optionnel (Playwright) si temps |

---

## 8. Améliorations fonctionnelles

### 8.1 Must-have (impressionner le jury)

| # | Feature | Pourquoi |
|---|---------|----------|
| 1 | Sécuriser l’API par rôles | Crédibilité DevOps/sécurité |
| 2 | Localisation FR + Maroc | Contextualisation PFE |
| 3 | Dashboards par rôle (KPI simples) | UX 2026 + démo visuelle |
| 4 | Cycle de vie RDV (statuts + affectation) | Métier réel |
| 5 | Espace patient réel | Différenciation |
| 6 | Facture PDF FR + MAD | Professionnalisme |
| 7 | CI/CD GitHub Actions + README pro | Note DevOps |
| 8 | Swagger + diagrammes architecture | Mémoire / soutenance |

### 8.2 Should-have

- [ ] Alertes stock médicaments
- [ ] Recherche / filtres / pagination sur listes
- [ ] Upload documents (résultats labo)
- [ ] Changement de mot de passe fonctionnel
- [ ] Dark mode
- [ ] Module infirmier minimal (constantes / suivi patients du jour)

### 8.3 Nice-to-have (si temps)

- [ ] i18n arabe (AR)
- [ ] Notifications email (Mailhog en Docker)
- [ ] Chatbot d’accueil
- [ ] Module AMO simplifié (ticket modérateur)
- [ ] Démo Kubernetes

### 8.4 À retirer ou marquer « non implémenté »

| Feature actuelle | Décision recommandée |
|------------------|----------------------|
| Payroll | **Retirer** ou implémenter minimalement |
| Salary settings | **Retirer** si non branché |
| Leave type | **Retirer** si non branché |
| `db.json` | **Archiver / supprimer** pour éviter la confusion |

> Règle : **ne jamais montrer un menu vide** en soutenance.

---

## 9. Roadmap PFE (phases)

Estimation totale indicative : **8–10 semaines**.

### Phase P0 — Fondations sécurité & bugs (Semaine 1)

**Objectif :** base saine avant d’ajouter des features.

| Tâche | Statut |
|-------|--------|
| Retirer `permitAll` global, définir règles par rôle | ✅ (2026-07-11) |
| JWT secret via env (`JWT_SECRET`) | ✅ |
| Access + refresh tokens + auto-refresh FE | ✅ |
| Rate limiting login (5/min/IP) | ✅ |
| Audit log (`audit_logs` + `GET /api/audit/recent`) | ✅ |
| AuthGuard + RoleGuard sur toutes les routes protégées | ✅ |
| Mots de passe démo plus forts + doc (`Demo@2026`) | ✅ |
| Health public `/api/health` + healthcheck Docker | ✅ |
| Fix types téléphone (String) | ☐ (reporté hors 4.1) |
| Vérifier CORS + proxy nginx | ☐ (déjà en place, re-test après deploy) |
| Checklist sécurité minimale dans README | ✅ |

**Critère de fin P0 :** impossible d’appeler une API sensible sans JWT + rôle correct.

---

### Phase P1 — Marocanisation & i18n FR/EN (Semaines 2–3)

**Objectif :** le projet « sent » le Maroc + bilinguisme.

| Tâche | Statut |
|-------|--------|
| Nom clinique + branding (Clinique Atlas Santé) | ✅ |
| i18n runtime FR **et** EN (choix utilisateur) | ✅ |
| Switcher langue (navbar, login, Settings) | ✅ |
| Footer / navbar / contact unifiés (+212, .ma, Casablanca) | ✅ |
| Seed data marocain (users, départements) | ✅ |
| Champs CIN + AMO + téléphone String +212 | ✅ |
| Devise MAD (pipe `mad`, factures, landing) | ✅ |
| Landing sans Lorem Ipsum | ✅ |
| README FR (contexte PFE Maroc) | ✅ |

**Critère de fin P1 :** un jury lit l’UI en 30 s et comprend « clinique marocaine » ; bascule FR/EN possible.

---

### Phase P2 — UX 2026 & dashboards (Semaines 3–5)

**Objectif :** look pro, navigation propre.

| Tâche | Statut |
|-------|--------|
| Design system (couleurs, typo, cards, boutons) | ✅ |
| Shell layout (sidebar Angular, topbar, responsive) | ✅ |
| Suppression jQuery / plugins inutiles (Bootstrap 5 only) | ✅ |
| Dark mode + page Apparence | ✅ |
| Toasts modernes + skeleton + empty states | ✅ |
| Sidebar Angular (plus de slimscroll / display:none jQuery) | ✅ |
| Landing RDV branché vers `/doappointment` | ✅ |
| Retirer menus morts (payroll / salary / leave → redirect) | ✅ |
| `routerLink` pages médecins / navigation SPA | ✅ (partiel restes possibles) |
| Dashboard KPI admin / rôles | ☐ (phase suivante) |

**Critère de fin P2 :** captures d’écran dignes d’un mémoire 2026.

---

### Phase P3 — Métier bout-en-bout (Semaines 5–7)

**Objectif :** un parcours patient → facture sans rupture.

| Tâche | Statut |
|-------|--------|
| Statuts RDV + workflow réception | ☐ |
| Ordonnance médecin liée patient + médecin | ☐ |
| Demande / résultats labo consultables | ☐ |
| Délivrance pharmacie + stock | ☐ |
| Facture MAD + PDF FR | ☐ |
| Espace patient : RDV, ordonnances, rapports, factures | ☐ |
| Validation formulaires côté FE + BE | ☐ |
| DTO API pour endpoints critiques | ☐ |
| Swagger / OpenAPI | ☐ |

**Critère de fin P3 :** scénario démo 5 minutes sans bug bloquant.

---

### Phase P4 — DevOps & qualité (Semaines 7–8)

**Objectif :** exceller sur la licence DevOps.

| Tâche | Statut |
|-------|--------|
| GitHub Actions CI (build + test FE/BE) | ☐ |
| Build images Docker dans la CI | ☐ |
| `docker-compose.prod.yml` | ☐ |
| Healthchecks documentés | ☐ |
| JaCoCo / tests services critiques | ☐ |
| Logs clairs + variables d’env documentées | ☐ |
| (Bonus) CD / déploiement démo | ☐ |
| (Bonus) Prometheus + Grafana | ☐ |

**Critère de fin P4 :** badge CI vert + `docker compose up` documenté + architecture dans le mémoire.

---

### Phase P5 — Mémoire, démo, polish (Semaines 8–10)

**Objectif :** soutenance impeccable.

| Tâche | Statut |
|-------|--------|
| Diagrammes architecture (C4 ou équivalent) | ☐ |
| Script de démo écrit + chronométré | ☐ |
| Jeu de données démo stable | ☐ |
| Captures d’écran FR / Maroc | ☐ |
| Vidéo démo (optionnel) | ☐ |
| Slides soutenance | ☐ |
| FAQ jury (sécurité, choix tech, limites) | ☐ |
| Nettoyage code / comments / TODO restants | ☐ |

**Critère de fin P5 :** prêt à présenter sans surprise.

---

## 10. Backlog priorisé (checklist)

Cocher au fur et à mesure. Ordre recommandé : **P0 → P1 → P2 → P3 → P4 → P5**.

### P0 — Sécurité & fondations

- [x] `SecurityConfig` : plus de `permitAll` sur `/api/**`
- [x] Règles : ADMIN, DOCTOR, NURSE, RECEPTIONIST, PHARMACIST, LAB, PATIENT
- [x] Endpoints publics limités : login, refresh, register, appointment save, departments GET, health
- [x] `JWT_SECRET` + access/refresh expiration en variables d’environnement
- [x] Refresh token + interceptor Angular (401 → refresh)
- [x] Rate limiting login
- [x] Audit logs
- [x] Frontend : RoleGuard sur routes admin / pharma / labo / etc.
- [x] Frontend : AuthGuard sur dashboards / welcome
- [ ] Fix `phone` / `cell` → String
- [x] Mots de passe seed : `Demo@2026` + README
- [x] Secrets documentés dans `.env.example` (ne pas committer de `.env` prod)

### P1 — Maroc + FR

- [ ] Nom clinique + logo + couleurs
- [ ] Traduire UI (landing, auth, menus, CRUD)
- [ ] Unifier contact (navbar = footer)
- [ ] Seed marocain
- [ ] CIN dans modèle User/Patient
- [ ] Affichage monétaire MAD
- [ ] Timezone affichage `Africa/Casablanca`
- [ ] README FR PFE

### P2 — Design 2026

- [ ] Tokens CSS (couleurs, spacing, radius)
- [ ] Layout app moderne
- [ ] Dashboards KPI
- [ ] Charts (ApexCharts ou Chart.js)
- [ ] Purge jQuery
- [ ] routerLink only
- [ ] Responsive mobile
- [ ] Menus morts retirés

### P3 — Métier

- [ ] Enum statut Appointment
- [ ] Workflow réception
- [ ] Ordonnance complète
- [ ] Labo → patient
- [ ] Pharma stock + facture
- [ ] PDF facture FR
- [ ] Espace patient
- [ ] Swagger
- [ ] DTO + `@Valid`
- [ ] `@ControllerAdvice`

### P4 — DevOps

- [ ] `.github/workflows/ci.yml`
- [ ] Tests dans la CI
- [ ] Docker build CI
- [ ] compose prod
- [ ] Doc ports / env / health
- [ ] Coverage minimale
- [ ] (Bonus) deploy démo

### P5 — Soutenance

- [ ] Architecture.md
- [ ] Script démo
- [ ] Captures
- [ ] Slides
- [ ] Mémoire sections tech
- [ ] Polish final

---

## 11. Scénario de démo jury (5 minutes)

| Min | Acteur | Action | Preuve |
|-----|--------|--------|--------|
| 0:00 | — | Ouvrir landing FR, clinique marocaine | Design + contexte MA |
| 0:30 | Patient | Réserver un RDV (CIN, +212) | Formulaire FR |
| 1:00 | Réception | Confirmer + assigner Dr Amina Benali | Statuts RDV |
| 1:45 | Médecin | Créer ordonnance + demande labo | Workflow métier |
| 2:30 | Labo | Publier un rapport | Résultat patient |
| 3:00 | Pharmacie | Délivrer + facturer **250,00 MAD** | PDF / stock |
| 3:45 | Patient | Voir RDV + facture + rapport | Espace patient |
| 4:15 | Admin | Dashboard KPI + users | Admin |
| 4:40 | — | Montrer CI GitHub Actions + Docker | DevOps |

**Compte démo (à finaliser en seed) :**

| Rôle | Email (exemple) | Mot de passe |
|------|-----------------|--------------|
| Admin | `admin@clinique-atlas.ma` | `Demo@2026` |
| Médecin | `dr.benali@clinique-atlas.ma` | `Demo@2026` |
| Réception | `reception@clinique-atlas.ma` | `Demo@2026` |
| Pharmacie | `pharma@clinique-atlas.ma` | `Demo@2026` |
| Labo | `labo@clinique-atlas.ma` | `Demo@2026` |
| Patient | `patient@clinique-atlas.ma` | `Demo@2026` |

---

## 12. Structure cible du dépôt

```text
HospitalManagementSystem-Angular-SpringBoot-MySQL/
│
├── docs/
│   ├── PFE-ANALYSE-ET-ROADMAP.md    ← CE DOCUMENT
│   ├── architecture.md             ← à créer
│   ├── api.md                      ← à créer (ou lien Swagger)
│   └── pfe-demo-script.md          ← à créer
│
├── angularProject/                 ← Frontend (renommer frontend/ plus tard si souhaité)
├── projectSpringBoot/              ← Backend
├── docker/
│   └── mysql/init/                 ← seed SQL Maroc
│
├── .github/workflows/
│   ├── ci.yml                      ← à créer
│   └── docker.yml                  ← optionnel
│
├── docker-compose.yml
├── docker-compose.prod.yml         ← à créer
├── .env.example
└── README.md                       ← FR + contexte PFE
```

---

## 13. Critères de notation PFE

| Critère jury | Aujourd’hui | Cible après modernisation |
|--------------|-------------|---------------------------|
| Full stack | Bon | Excellent |
| DevOps / conteneurs | Bon (Compose) | Excellent (+ CI/CD + prod) |
| Sécurité | Faible | Fort |
| UX / design | Faible–moyen | Fort |
| Contextualisation Maroc | Faible | Fort |
| Qualité code / tests | Moyen–faible | Moyen–fort |
| Documentation | README eng OK | Mémoire + Swagger + archi |
| Innovation 2026 | Faible | Moyen–fort |

### Messages clés pour la soutenance

1. **Problème :** digitalisation d’une clinique marocaine multi-rôles.
2. **Solution :** plateforme web full stack sécurisée.
3. **Stack :** Angular, Spring Boot, MySQL, Docker, CI/CD.
4. **Valeur DevOps :** pipelines, images multi-stage, healthchecks, config par env.
5. **Limites honnêtes :** pas de certification HDS, AMO simplifié, démo locale / cloud léger.

---

## 14. Décisions à prendre

À trancher **avant** d’avancer trop loin sur le design :

| # | Décision | Options | Choix retenu |
|---|----------|---------|--------------|
| 1 | Nom de la clinique | Atlas Santé / HDM / MediCare MA / autre | _à remplir_ |
| 2 | Ville | Casablanca / Rabat / autre | _à remplir_ |
| 3 | UI kit | Bootstrap custom / Material / PrimeNG | _à remplir_ |
| 4 | i18n | FR seul / FR+EN / FR+EN+AR | _à remplir_ |
| 5 | Module AMO | Non / simplifié / avancé | _à remplir_ |
| 6 | Payroll / leave | Supprimer / implémenter | _à remplir_ |
| 7 | Déploiement démo | Local only / cloud gratuit | _à remplir_ |
| 8 | Refactor Angular standalone | Oui progressif / Non (garder modules) | _à remplir_ |

---

## 15. Prochaine action immédiate

### Ordre d’exécution recommandé

```text
1) Valider les décisions §14 (nom, ville, UI kit)
2) Exécuter Phase P0 (sécurité)  ← priorité absolue
3) Exécuter Phase P1 (Maroc + FR)
4) Enchaîner P2 → P3 → P4 → P5
```

### Première session de code suggérée

1. Sécuriser `SecurityConfig` + JWT env.
2. Brancher RoleGuard sur le routing.
3. Remplacer le seed (noms MA + mots de passe).
4. Corriger navbar/footer (identité cohérente).

### Fichiers clés à toucher en premier

| Fichier | Action |
|---------|--------|
| `projectSpringBoot/.../SecurityConfig.java` | Fermer l’API, RBAC |
| `projectSpringBoot/.../JwtService.java` | Secret stable via env |
| `projectSpringBoot/.../DataSeeder.java` | Seed Maroc |
| `projectSpringBoot/.../application.properties` | JWT, timezone |
| `angularProject/src/app/app-routing.module.ts` | Guards par rôle |
| `angularProject/.../navbarhome` + `footerhome` | Branding MA |
| `angularProject/.../bodyhome` | Contenu FR |
| `.github/workflows/ci.yml` | Créer (phase P4) |
| `README.md` | FR PFE |

---

## Annexes

### A. Glossaire

| Terme | Signification |
|-------|---------------|
| PFE | Projet de Fin d’Études |
| RBAC | Role-Based Access Control |
| JWT | JSON Web Token |
| MAD | Dirham marocain |
| CIN | Carte d’Identité Nationale |
| AMO | Assurance Maladie Obligatoire |
| CI/CD | Continuous Integration / Delivery |
| DTO | Data Transfer Object |
| KPI | Key Performance Indicator |

### B. Commandes de base (rappel)

```powershell
# Depuis la racine du projet
docker compose up --build -d
docker compose ps
docker compose logs -f backend
docker compose down
```

UI : `http://localhost:4200`  
API : `http://localhost:8080`

### C. Historique du document

| Date | Version | Auteur | Notes |
|------|---------|--------|-------|
| 2026-07-11 | 1.0 | Analyse PFE | Document initial complet |

---

**Fin du document.**  
Utiliser les checkboxes des sections **9** et **10** comme tableau de bord d’avancement du PFE.
