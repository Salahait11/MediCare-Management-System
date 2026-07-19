# MediCare — Système de Gestion Hospitalière

> Plateforme complète de gestion hospitalière pour le contexte marocain — PFE Licence Professionnelle Full Stack & DevOps, Université Hassan II de Casablanca, 2025–2026.

---

## Table des matières

- [Aperçu](#aperçu)
- [Captures d'écran](#captures-décran)
- [Fonctionnalités](#fonctionnalités)
- [Architecture](#architecture)
- [Stack technique](#stack-technique)
- [Prérequis](#prérequis)
- [Démarrage rapide](#démarrage-rapide)
- [Configuration](#configuration)
- [Structure du projet](#structure-du-projet)
- [API REST](#api-rest)
- [Base de données](#base-de-données)
- [Sécurité](#sécurité)
- [Tests](#tests)
- [Déploiement](#déploiement)
- [CI/CD](#cicd)
- [Documentation](#documentation)
- [Contributeurs](#contributeurs)
- [Licence](#licence)

---

## Aperçu

**MediCare** est un système d'information hospitalier (SIH) développé dans le cadre d'un Projet de Fin d'Études. Il digitalise le parcours patient complet — de la prise de rendez-vous à la facturation — tout en respectant la fiscalité marocaine (TVA 20%, numérotation FF, CNSS).

Le système gère **7 rôles** avec des interfaces et permissions dédiées :

| Rôle | Description |
|------|-------------|
| **Admin** | Gestion des utilisateurs, départements, fabricants, profil fiscal |
| **Médecin** | Consultations, encounters, prescriptions, agenda |
| **Infirmier** | Signes vitaux, profil patient |
| **Patient** | Rendez-vous, dossier médical, ordonnances, factures |
| **Réceptionniste** | Prise de RDV (assistant 4 étapes), suivi des arrivées |
| **Pharmacien** | Catalogue médicaments, ordonnances, facturation pharmaceutique |
| **Lab Technician** | Tests laboratoire, résultats, validation |

---

## Captures d'écran

<div align="center">

| Connexion | Dashboard Admin | Liste Patients |
|:---------:|:---------------:|:--------------:|
| ![Login](Rapport-PFE/images/capture-01-login.png) | ![Dashboard](Rapport-PFE/images/capture-02-dashboard-admin.png) | ![Patients](Rapport-PFE/images/capture-04-liste-patients.png) |

| Prise de RDV | Consultation | Ordonnance |
|:------------:|:------------:|:----------:|
| ![RDV](Rapport-PFE/images/capture-06-prise-rdv.png) | ![Encounter](Rapport-PFE/images/capture-07-encounter.png) | ![Prescription](Rapport-PFE/images/capture-08-ordonnance.png) |

| Pharmacie | Laboratoire | Facture |
|:---------:|:-----------:|:-------:|
| ![Pharmacie](Rapport-PFE/images/capture-09-pharmacie.png) | ![Labo](Rapport-PFE/images/capture-10-laboratoire.png) | ![Facture](Rapport-PFE/images/capture-11-facture.png) |

</div>

---

## Fonctionnalités

### Module Patients
- CRUD complet (CIN, AMO, allergies, groupe sanguin)
- Recherche par nom / CIN / AMO
- Historique des encounters et consultations

### Rendez-vous
- Assistant de réservation en 4 étapes (Patient → Médecin → Date/Heure → Confirmation)
- Contraintes : max 12 patients/jour/médecin, max 2 RDV/mois/médecin
- Suivi du statut : PENDING → CONFIRMED → ARRIVED → WAITING → IN_CONSULTATION → COMPLETED
- Rappels automatiques

### Consultations (Encounters)
- Notes cliniques, diagnostic, type de consultation
- Filtrage par statut, plage de dates
- Historique chronologique par patient

### Prescriptions
- Création avec vérification (6 points de contrôle)
- Export PDF
- Suivi du statut (PENDING, DISPENSED, CANCELLED)

### Laboratoire
- 10 types d'analyses
- Saisie des résultats avec validation
- Rapports labo avec statut (DRAFT → RELEASED → ARCHIVED)

### Facturation
- Conforme fiscalité marocaine : TVA 20%, numérotation FA-YYYY-NNNNNN
- Profil fiscal : RC, IF, PATENTE, CNSS, ICE
- Notes de crédit
- Dashboard de facturation avec KPI

### Pharmacie
- Catalogue médicaments avec lots et dates d'expiration
- Gestion du stock (ajout/retrait)
- Édition de factures pharmaceutiques

### Dashboards
- 7 vues par rôle avec KPI temps réel
- Graphiques (Chart.js) : revenus, patients, rendez-vous, prescriptions

### Multilingue
- Interface en français (défaut) et anglais
- Basculable en temps réel via les settings

### Sécurité
- JWT HttpOnly cookies (15 min access + 7j refresh)
- MFA TOTP optionnel (Google Authenticator)
- RBAC 7 rôles avec permissions
- Rate limiting (5 tentatives/15 min)
- Audit log des événements de sécurité
- Export RGPD

---

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                      Utilisateur                         │
│                   (Navigateur Web)                       │
└────────────────────────┬────────────────────────────────┘
                         │ HTTPS
┌────────────────────────▼────────────────────────────────┐
│                    Angular 18                            │
│              PrimeNG 18 · Bootstrap 5                    │
│           10 modules lazy-loaded · Chart.js              │
└────────────────────────┬────────────────────────────────┘
                         │ REST JSON
┌────────────────────────▼────────────────────────────────┐
│                  Spring Boot 3.3                         │
│         Spring Security 6.x · JWT · MFA TOTP            │
│              JPA/Hibernate · MapStruct                   │
└───┬──────────┬──────────┬──────────┬────────────────────┘
    │          │          │          │
┌───▼───┐ ┌───▼───┐ ┌───▼───┐ ┌───▼───────┐
│ MySQL │ │ Redis │ │Prom.  │ │  Grafana  │
│  8.0  │ │ 7.2   │ │       │ │           │
└───────┘ └───────┘ └───────┘ └───────────┘
```

### Couches

| Couche | Technologie | Description |
|--------|-------------|-------------|
| **Présentation** | Angular 18 + PrimeNG 18 | SPA avec 10 modules lazy-loaded |
| **Sécurité** | Spring Security 6.x | JWT, MFA, RBAC 7 rôles |
| **Logique métier** | Spring Boot 3.3 | 13 controllers REST, services |
| **Persistance** | MySQL 8.0 + Flyway | 24 tables, 16 migrations |
| **Infrastructure** | Docker Compose | 7 services conteneurisés |
| **Monitoring** | Prometheus + Grafana | Métriques et dashboards |

---

## Stack technique

### Frontend

| Technologie | Version | Usage |
|-------------|---------|-------|
| Angular | 18.0.0 | Framework SPA |
| PrimeNG | 18.0.2 | Composants UI |
| Bootstrap | 5.3.3 | Layout |
| Chart.js | 4.5.1 | Graphiques dashboards |
| FullCalendar | 6.1.15 | Vue calendrier |
| Font Awesome | 6.6.0 | Icônes |
| jsPDF / pdfmake | — | Génération PDF |
| TypeScript | 5.4.2 | Typage statique |

### Backend

| Technologie | Version | Usage |
|-------------|---------|-------|
| Java | 17 | Langage |
| Spring Boot | 3.3.3 | Framework |
| Spring Security | 6.x | Authentification |
| Spring Data JPA | — | ORM |
| MySQL Connector | — | Driver BDD |
| Flyway | — | Migrations |
| Lombok | — | Boilerplate |
| MapStruct | 1.5.5 | DTO mapping |
| JJWT | 0.12.6 | Tokens JWT |
| Springdoc | 2.6.0 | Swagger/OpenAPI |
| Micrometer | — | Métriques Prometheus |

### Infrastructure

| Technologie | Version | Usage |
|-------------|---------|-------|
| Docker | — | Conteneurisation |
| Docker Compose | — | Orchestration locale |
| Kubernetes | — | Production |
| Nginx | — | Reverse proxy + TLS |
| MySQL | 8.0 | Base de données |
| Redis | 7.2 | Cache + rate limiting |
| Prometheus | 2.54.1 | Métriques |
| Grafana | 11.2.0 | Dashboards |
| Let's Encrypt | — | Certificats TLS |

---

## Prérequis

- **Docker** >= 24.0 + **Docker Compose** >= 2.20
- **Node.js** >= 20 (pour le dev frontend)
- **Java** 17 + **Maven** >= 3.9 (pour le dev backend)
- **Python** >= 3.10 (pour la génération de la présentation)

---

## Démarrage rapide

### Avec Docker (recommandé)

```bash
# 1. Cloner le dépôt
git clone https://github.com/votre-user/MediCare-Management-System.git
cd MediCare-Management-System

# 2. Copier et configurer les variables d'environnement
cp .env.example .env
# Éditer .env si nécessaire (les valeurs par défaut fonctionnent en dev)

# 3. Lancer tous les services
docker compose up -d

# 4. Vérifier que tout est up
docker compose ps
```

| Service | URL | Port |
|---------|-----|------|
| Frontend | http://localhost:4200 | 4200 |
| Backend API | http://localhost:8080 | 8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html | 8080 |
| Grafana | http://localhost:3000 | 3000 |
| Prometheus | http://localhost:9090 | 9090 |
| MySQL | localhost:3307 | 3307 |

### Comptes de démonstration

| Rôle | Email | Mot de passe |
|------|-------|-------------|
| Admin | `admin@medicare.local` | `Demo@2026LocalOnly!` |
| Médecin | `doctor@medicare.local` | `Demo@2026LocalOnly!` |
| Infirmier | `nurse@medicare.local` | `Demo@2026LocalOnly!` |
| Patient | `patient@medicare.local` | `Demo@2026LocalOnly!` |
| Réceptionniste | `receptionist@medicare.local` | `Demo@2026LocalOnly!` |
| Pharmacien | `pharmacist@medicare.local` | `Demo@2026LocalOnly!` |
| Lab Technician | `lab@medicare.local` | `Demo@2026LocalOnly!` |

### Sans Docker (développement local)

```bash
# --- Backend ---
cd projectSpringBoot
# Installer MySQL 8.0, créer la base 'hms'
# Lancer Flyway et le serveur
mvn spring-boot:run

# --- Frontend ---
cd angularProject
npm install
ng serve --proxy-config proxy.conf.json
```

Le frontend sera sur http://localhost:4200 et le backend sur http://localhost:8080.

---

## Configuration

### Variables d'environnement

| Variable | Défaut | Description |
|----------|--------|-------------|
| `MYSQL_ROOT_PASSWORD` | `root` | Mot de passe root MySQL |
| `MYSQL_DATABASE` | `hms` | Nom de la base |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `hms` / `hms` | Credentials BDD |
| `MYSQL_PORT` | `3307` | Port host MySQL |
| `BACKEND_PORT` | `8080` | Port host Backend |
| `FRONTEND_PORT` | `4200` | Port host Frontend |
| `JWT_SECRET` | *(vide)* | Clé HMAC JWT |
| `JWT_ALLOW_INSECURE` | `true` | Autoriser JWT faible (dev) |
| `JWT_ACCESS_EXPIRATION_MS` | `900000` | TTL access token (15 min) |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` | TTL refresh token (7 j) |
| `CORS_ALLOWED_ORIGINS` | `localhost` | Origins CORS |
| `SECURITY_SEED_ENABLED` | `true` | Créer les users de démo |
| `DEMO_PASSWORD` | `Demo@2026LocalOnly!` | Mot de passe démo |
| `RATE_LIMIT_BACKEND` | `memory` | `memory` ou `redis` |
| `REDIS_HOST` / `REDIS_PORT` | `redis` / `6379` | Redis |
| `SPRING_PROFILES_ACTIVE` | *(vide)* | `dev` ou `prod` |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `validate` | Gestion du schéma |
| `FLYWAY_ENABLED` | `true` | Migrations auto |
| `BACKUP_RETENTION_DAYS` | `14` | Rétention backups |
| `GRAFANA_ADMIN_PASSWORD` | `atlas-admin-change-me` | Login Grafana |

### Profils Spring

| Profil | Usage |
|--------|-------|
| *(défaut)* | Dev raisonnable, show-sql=false |
| `dev` | show-sql=true, logs Hibernate verbose |
| `prod` | JWT strict, Redis rate limiting, CORS strict, seed désactivé |

---

## Structure du projet

```
MediCare-Management-System/
├── angularProject/                    # Frontend Angular 18
│   ├── src/app/
│   │   ├── Component/                 # Composants par rôle
│   │   │   ├── admin/                 # department, manufacturer, fiscal-profile
│   │   │   ├── doctor/                # encounter, prescription
│   │   │   ├── nurse/                 # vitals, profil
│   │   │   ├── patient/               # profil patient
│   │   │   ├── pharmacist/            # medicine, medicine-bill, rx-review
│   │   │   ├── receptionist/          # appointment (wizard 4 étapes)
│   │   │   └── laboratorist/          # test, report, result-entry
│   │   ├── features/                  # Modules lazy-loaded
│   │   │   ├── auth/                  # login, register, welcome
│   │   │   ├── admin/                 # user-list, departments, manufacturers
│   │   │   ├── appointments/          # doappointment, appointment-list
│   │   │   ├── encounters/            # encounter CRUD
│   │   │   ├── prescriptions/         # prescriptions CRUD
│   │   │   ├── pharmacy/              # medicines, billing, rx-review
│   │   │   ├── lab/                   # reports, tests, result-entry
│   │   │   ├── hub/                   # dashboard, settings, activities
│   │   │   └── public/                # landing pages
│   │   ├── core/                      # Services singleton (i18n, theme, PDF)
│   │   ├── security/                  # Guard, interceptor, auth service
│   │   ├── shared/                    # Dashboard, profil, skeleton, UI
│   │   └── Home-Page/                 # Pages publiques
│   └── src/assets/i18n/               # en.json, fr.json
│
├── projectSpringBoot/                 # Backend Spring Boot 3.3
│   └── src/main/java/com/hms/projectSpringBoot/
│       ├── security/                  # Config, JWT, RBAC, MFA, rate limit
│       │   ├── entity/                # User, Role, DoctorProfile, PatientProfile...
│       │   ├── dto/                   # LoginRequest, UserRequest/Response
│       │   ├── repository/            # UserRepository, RefreshTokenRepository
│       │   ├── service/               # AuthService, JwtService, TotpService...
│       │   └── controller/            # AuthRestController, UserController...
│       ├── hospital/                  # Logique métier
│       │   ├── entity/                # 24 entités JPA
│       │   ├── repository/            # 17 repositories
│       │   ├── service/               # 16 services
│       │   ├── controller/            # 13 controllers REST
│       │   ├── dto/                   # Request/Response DTOs
│       │   └── fiscal/                # Fiscalité marocaine (TVA, numérotation)
│       └── config/                    # Exception handler, OpenAPI, Observability
│
├── docker/                            # Configs Docker
│   ├── nginx/                         # default.conf.template (TLS), ssl-params
│   ├── backup/                        # Dockerfile + scripts backup/restore
│   ├── prometheus/                    # prometheus.yml
│   └── grafana/                       # provisioning + dashboards
│
├── k8s/                               # Manifests Kubernetes
│   ├── 01-config.yaml                 # ConfigMap + Secret
│   ├── 02-mysql.yaml                  # StatefulSet MySQL
│   ├── 03-redis.yaml                  # Deployment Redis
│   ├── 04-backend.yaml                # Deployment Backend (3 replicas)
│   ├── 05-frontend.yaml               # Deployment Frontend (3 replicas)
│   └── 06-ingress.yaml               # Ingress Nginx
│
├── scripts/                           # Scripts utilitaires
│   ├── backup-now.sh / .ps1           # Backup manuel
│   ├── restore-backup.sh              # Restauration
│   ├── generate-self-signed-ssl.sh    # TLS auto-signé
│   └── init-letsencrypt.sh            # Let's Encrypt
│
├── docs/                              # 39 comptes-rendus techniques
├── Rapport-PFE/                       # Rapport de fin d'études (Typst/PDF)
├── Presentation-PFE/                  # Présentation soutenance (PowerPoint)
├── docker-compose.yml                 # Dev orchestration
├── docker-compose.prod.yml            # Prod overrides (TLS, hardened)
├── .env.example                       # Template variables d'environnement
└── .github/workflows/ci.yml           # Pipeline CI/CD
```

---

## API REST

### Authentification

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `POST` | `/api/auth/login` | Connexion (retourne JWT en cookie) |
| `POST` | `/api/auth/refresh` | Rafraîchir le token |
| `POST` | `/api/auth/logout` | Déconnexion |
| `POST` | `/api/auth/logout-all` | Déconnexion de toutes les sessions |
| `GET` | `/api/auth/me` | Utilisateur courant |
| `POST` | `/api/auth/mfa/setup` | Activer MFA TOTP |
| `POST` | `/api/auth/mfa/confirm` | Confirmer le code TOTP |
| `POST` | `/api/auth/mfa/disable` | Désactiver MFA |
| `GET` | `/api/auth/privacy/export` | Export RGPD |

### Utilisateurs

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/user/findAllUsers` | Liste tous les utilisateurs |
| `GET` | `/api/user/findUsersByRole?role=X` | Filtrer par rôle |
| `GET` | `/api/user/findById/{id}` | Détail utilisateur |
| `POST` | `/api/user/saveUser` | Auto-inscription (public) |
| `POST` | `/api/user/createByAdmin` | Créer par admin |
| `PUT` | `/api/user/updateUser` | Modifier |
| `DELETE` | `/api/user/deleteById/{id}` | Supprimer |

### Patients

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/appointments` | Liste RDV |
| `POST` | `/api/appointments/save` | Créer RDV |
| `POST` | `/api/appointments/{id}/arrive` | Marquer arrivé |
| `POST` | `/api/appointments/{id}/consult` | Marquer en consultation |
| `POST` | `/api/appointments/{id}/complete` | Marquer terminé |
| `POST` | `/api/appointments/{id}/cancel` | Annuler |

### Consultations

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/encounters` | Liste encounters |
| `POST` | `/api/encounters` | Créer encounter |
| `PUT` | `/api/encounters/{id}` | Modifier |

### Prescriptions

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/prescriptions` | Liste |
| `GET` | `/api/prescriptions/{id}` | Détail |
| `POST` | `/api/prescriptions` | Créer |
| `PUT` | `/api/prescriptions/{id}/status` | Changer statut |

### Médicaments

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/medicines` | Catalogue |
| `POST` | `/api/medicines` | Ajouter |
| `PUT` | `/api/medicines/{id}/add-stock` | Ajouter du stock |
| `PUT` | `/api/medicines/{id}/subtract-stock` | Retirer du stock |

### Laboratoire

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/tests` | Liste des analyses |
| `GET` | `/api/reports` | Liste des rapports |
| `POST` | `/api/reports` | Créer rapport |
| `PUT` | `/api/reports/{id}/status` | Valider rapport |

### Facturation

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/bills` | Liste factures |
| `POST` | `/api/bills/create` | Créer facture |
| `POST` | `/api/fiscal/bills/{id}/finalize` | Finaliser (TVA, numérotation) |
| `POST` | `/api/fiscal/bills/{id}/credit-note` | Note de crédit |
| `GET` | `/api/fiscal/profile` | Profil fiscal |
| `GET` | `/api/fiscal/checklist` | Checklist conformité |

### Dashboard

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/dashboard/kpis` | KPI globaux |
| `GET` | `/api/dashboard/action` | Activités récentes |

### Documentation

| URL | Description |
|-----|-------------|
| `/swagger-ui.html` | Interface Swagger interactive |
| `/v3/api-docs` | Spécification OpenAPI JSON |
| `/actuator/health` | Santé du service |
| `/actuator/prometheus` | Métriques Prometheus |

> **Note** : Toutes les routes `/api/*` nécessitent un token JWT valide (cookie HttpOnly), sauf `/api/auth/login`, `/api/user/saveUser` et `/api/health`.

---

## Base de données

### Schéma

Le modèle comporte **24 tables** et **16 migrations Flyway** (V1 à V16).

| Table | Description |
|-------|-------------|
| `users` | Utilisateurs (7 rôles) |
| `doctor_profiles` | Profil médecin |
| `nurse_profiles` | Profil infirmier |
| `patient_profiles` | Profil patient (CIN, AMO, allergies) |
| `refresh_tokens` | Tokens de rafraîchissement JWT |
| `security_audit_log` | Journal d'audit sécurité |
| `appointments` | Rendez-vous (9 statuts) |
| `encounters` | Consultations |
| `vitals` | Signes vitaux (7 paramètres) |
| `prescriptions` | Ordonnances |
| `medicines` | Catalogue médicaments |
| `medicine_lots` | Lots et dates d'expiration |
| `manufacturers` | Fabricants |
| `tests` | Analyses laboratoire |
| `reports` | Rapports labo |
| `departments` | Départements |
| `bills` | Factures |
| `bill_payments` | Paiements |
| `invoice_sequences` | Numérotation séquentielle |
| `clinic_fiscal_profiles` | Profil fiscal (RC, IF, PATENTE, CNSS, ICE) |
| `notifications` | Notifications in-app |
| `audit_logs` | Journal d'audit entités |
| `diagnostics` | Diagnostics |

### Migrations Flyway

| Version | Fichier | Description |
|---------|---------|-------------|
| V1 | `V1__baseline_hms_schema.sql` | Schéma complet initial |
| V2 | `V2__align_legacy_columns.sql` | Alignement colonnes legacy |
| V3 | `V3__refresh_tokens.sql` | Table refresh_tokens |
| V4 | `V4__indexes_fk_filters.sql` | Indexes performances |
| V5 | `V5__fiscal_morocco.sql` | Fiscalité marocaine |
| V6 | `V6__user_role_profiles.sql` | Profils par rôle |
| V7 | `V7__mfa_totp.sql` | Colonnes MFA |
| V8 | `V8__multi_tenant_socle.sql` | Multi-tenant (tenant_id) |
| V9 | `V9__appointment_status.sql` | Statuts RDV étendus |
| V10 | `V10__missing_tables_*.sql` | BillPayment, MedicineLot, Notification |
| V11 | `V11__create_entity_audit_logs_table.sql` | Audit logs entités |
| V12 | `V12__add_prescription_status.sql` | Statut prescription |
| V13 | `V13__align_tests_table_with_entity.sql` | Alignement table tests |
| V14 | `V14__remove_age_column.sql` | Suppression colonne age |
| V15 | `V15__vitals_table_and_report_status.sql` | Table vitals + statuts rapports |
| V16 | `V16__create_encounters_table.sql` | Table encounters |

---

## Sécurité

### Authentification

- **JWT HttpOnly cookies** : access token (15 min) + refresh token (7 jours)
- **Refresh token rotation** : nouveau token à chaque refresh, ancien révoqué
- **MFA TOTP** : optionnel, compatible Google Authenticator
- **BCrypt** : hashage des mots de passe

### Autorisation (RBAC)

| Rôle | Accès |
|------|-------|
| `ADMIN` | Tout le système |
| `DOCTOR` | Patients, RDV, encounters, prescriptions, rapports |
| `NURSE` | Signes vitaux, profil patient |
| `PATIENT` | Ses propres RDV, prescriptions, factures |
| `RECEPTIONIST` | RDV, agenda médecins |
| `PHARMACIST` | Médicaments, ordonnances, facturation pharma |
| `LAB` | Tests, rapports, résultats |

### Rate Limiting

- **Login** : 5 tentatives par minute (memory ou Redis)
- **Backend** : configurable par route

### Autres mesures

- **CORS** configurable (origins exactes)
- **Upload sécurisé** : max 2 MiB, JPEG/PNG/WebP uniquement, validation magic-byte
- **Nginx security headers** : X-Frame-Options, CSP, HSTS
- **Audit log** : traçabilité des événements de sécurité

---

## Tests

### Backend

```bash
cd projectSpringBoot
mvn test
```

| Métrique | Valeur |
|----------|--------|
| Tests unitaires | 123 |
| Fichiers test | 25 |
| Temps d'exécution | ~45s |
| Couverture | Auth (42), Sécurité (27), RDV (16), Facture (12) |

### Frontend

```bash
cd angularProject
ng test --watch=false
```

- 29 fichiers de test Angular
- Score Lighthouse : 92/100

### CI

La pipeline CI (`.github/workflows/ci.yml`) exécute automatiquement :
1. **Backend** : `mvn test` + Surefire reports
2. **Frontend** : `npm run build --configuration=production` + vérification headers Nginx
3. **Gate** : les deux jobs doivent passer

---

## Déploiement

### Docker Compose (dev)

```bash
docker compose up -d
```

### Docker Compose (prod)

```bash
# Nécessite un domaine et des certificats Let's Encrypt
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

Production inclut :
- TLS via Let's Encrypt (certbot)
- Ports backend/redis non exposés publiquement
- Rétention backups 30 jours
- Grafana/Prometheus bindés en localhost

### Kubernetes

```bash
# 1. Configurer les secrets
kubectl apply -f k8s/01-config.yaml

# 2. Déployer MySQL
kubectl apply -f k8s/02-mysql.yaml

# 3. Déployer Redis
kubectl apply -f k8s/03-redis.yaml

# 4. Déployer Backend (3 replicas)
kubectl apply -f k8s/04-backend.yaml

# 5. Déployer Frontend (3 replicas)
kubectl apply -f k8s/05-frontend.yaml

# 6. Configurer l'Ingress
kubectl apply -f k8s/06-ingress.yaml
```

### Backup / Restore

```bash
# Backup manuel
./scripts/backup-now.sh

# Restaurer
./scripts/restore-backup.sh <fichier.sql.gz>
```

---

## CI/CD

Pipeline GitHub Actions (`.github/workflows/ci.yml`) :

```
push / PR → main / master / develop
         ┌──────────────────┐
         │  backend-test    │  JDK 17 · mvn test
         └────────┬─────────┘
         ┌────────▼─────────┐
         │  frontend-build  │  Node 20 · npm build
         └────────┬─────────┘
         ┌────────▼─────────┐
         │     ci-ok        │  Gate (les deux passent)
         └──────────────────┘
```

---

## Documentation

### Rapport PFE

Le rapport complet (70 pages) est disponible en `Rapport-PFE/rapport-pfe.pdf`. Sources Typst dans `Rapport-PFE/rapport-pfe.typ`.

### Présentation de soutenance

La présentation PowerPoint (17 slides) est dans `Presentation-PFE/presentation.pptx`. Régénérable via :

```bash
pip install python-pptx matplotlib
cd Presentation-PFE
python3 presentation.py
```

### Comptes-rendus techniques

39 documents de fix dans `docs/`, couvrant :
- JWT HttpOnly, MFA TOTP, Rate Limiting Redis
- CORS strict, Nginx security headers
- Flyway migrations, multi-tenant, fiscalité marocaine
- Dashboard aggregates, upload images, pagination
- CI testing, backup MySQL, SSL Let's Encrypt
- Et plus...

### Swagger / OpenAPI

Documentation interactive disponible à `http://localhost:8080/swagger-ui.html` une fois le backend lancé.

---

## Contributeurs

| Nom | Rôle |
|-----|------|
| **AIT HAMMOU Salah** | Développeur Full Stack |
| **SABBANI Ahmed** | Développeur Full Stack |
| **Pr. Noureddine ABGHOUR** | Encadrant |

Université Hassan II de Casablanca — Faculté des Sciences Aïn Chock
Licence Professionnelle Full Stack & DevOps — 2025–2026

---

## Licence

Ce projet est un Projet de Fin d'Études. Tous droits réservés.
