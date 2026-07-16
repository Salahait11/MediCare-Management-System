# Hospital Management System (HMS)

**Système de gestion hospitalière** — Angular + Spring Boot + MySQL  
Projet full stack & DevOps · contexte **PFE Maroc** · design / sécurité en modernisation 2026

Guide de démarrage **pas à pas** (Docker). Vous n’avez **pas** besoin d’installer Java, Node.js, Maven ou MySQL manuellement.

| Couche | Technologie | Rôle |
|--------|-------------|------|
| Interface (frontend) | **Angular 18** | Pages web multi-rôles |
| API (backend) | **Spring Boot 3.3** / Java 17 | Métier + **sécurité JWT / RBAC** |
| Base de données | **MySQL 8** | Persistance |
| Déploiement local | **Docker Compose** + Nginx | 3 conteneurs prêts |

---

## Table des matières

1. [Ce que fait le projet](#1-ce-que-fait-le-projet)
2. [Installation (une seule fois)](#2-installation-une-seule-fois)
3. [Lancer le projet](#3-lancer-le-projet)
4. [Ouvrir l’app et se connecter](#4-ouvrir-lapp-et-se-connecter)
5. [Sécurité (P0)](#5-sécurité-p0)
6. [Commandes du quotidien](#6-commandes-du-quotidien)
7. [Structure du projet](#7-structure-du-projet)
8. [Configuration (ports, secrets)](#8-configuration-ports-secrets)
9. [Problèmes fréquents](#9-problèmes-fréquents)
10. [Développement sans Docker (optionnel)](#10-développement-sans-docker-optionnel)
11. [Technologies](#11-technologies)
12. [Documentation PFE](#12-documentation-pfe)
13. [Captures d’écran](#13-captures-décran)
14. [Licence](#14-licence)

---

## 1. Ce que fait le projet

Application web multi-rôles pour une clinique / hôpital :

| Rôle | Exemples d’actions |
|------|--------------------|
| **Admin** | Utilisateurs, départements, fabricants, audit |
| **Médecin** | Ordonnances, consultation listes médicaments |
| **Pharmacien** | Stock médicaments, factures |
| **Laborantin** | Tests, rapports |
| **Réceptionniste** | Rendez-vous, affectation médecins |
| **Infirmier** | Profil / espace infirmier |
| **Patient** | Profil patient, accès selon droits |

### Architecture (développement & production)

**En développement (local) :**
```
Navigateur ── http://localhost:4200 (Angular dev server)
    │
    ▼ (Proxy de dev /api -> localhost:8080)
Backend Spring Boot (Docker: hms-backend) ── localhost:8080
    │
    ▼
MySQL (Docker: hms-mysql) ── localhost:3307
```

**En production (Docker complet) :**
```
Navigateur ── http://localhost:4200 (ou port HTTPS)
    │
    ▼
Frontend Nginx (Docker: hms-frontend)
    │
    ▼ (Proxy Nginx /api)
Backend Spring Boot (Docker: hms-backend)
    │
    ▼
MySQL (Docker: hms-mysql)
```

Ouvrez **http://localhost:4200** : en développement, le serveur de développement Angular relaie l'API vers le backend. En production, c'est Nginx.

---

## 2. Installation (une seule fois)

### 2.1 Docker Desktop (obligatoire)

1. Télécharger : [Docker Desktop](https://www.docker.com/products/docker-desktop/)
2. Installer (activer **WSL 2** sous Windows si demandé)
3. Redémarrer le PC si l’installateur le demande
4. Lancer **Docker Desktop**
5. Attendre que l’icône baleine soit **stable** (plus de « Starting… »)

> **Important :** gardez Docker Desktop **ouvert** pendant l’utilisation du projet.

### 2.2 Vérifier Docker

PowerShell :

```powershell
docker version
docker compose version
```

- `docker version` doit afficher **Client** et **Server**.
- Si erreur `dockerDesktopLinuxEngine` / `cannot connect` → Docker n’est pas prêt : attendez ~1 min et réessayez.

---

## 3. Lancer le projet

### Étape A — Aller à la racine du projet

```powershell
cd "C:\Users\aitha\OneDrive\Desktop\HospitalManagementSystem-Angular-SpringBoot-MySQL"
```

Ou après un clone :

```powershell
git clone <url-du-depot>
cd HospitalManagementSystem-Angular-SpringBoot-MySQL
```

Vérifiez la présence de :

- `docker-compose.yml`
- `angularProject`
- `projectSpringBoot`
- `README.md`

> Si vous êtes dans `angularProject`, remontez d’un cran : `cd ..`

### Étape B — (Optionnel) Fichier `.env`

```powershell
copy .env.example .env
```

Modifiez ports, mots de passe DB, `JWT_SECRET`, `DEMO_PASSWORD`, etc.  
Les valeurs par défaut fonctionnent déjà pour un usage local.

### Étape C — Démarrer le Backend (Docker)

Depuis la racine du projet, démarrez le backend et les autres services nécessaires (MySQL, Redis, etc.) :

```powershell
docker compose up -d
```

Si c'est le premier lancement ou après une modification majeure du backend, forcez le rebuild :
```powershell
docker compose up --build -d
```

### Étape D — Démarrer le Frontend (Local)

Le frontend Angular s'exécute nativement en local pour plus de stabilité et de rapidité :

```powershell
cd angularProject
npm install
npm start
```

Le frontend est automatiquement configuré pour rediriger ses requêtes d'API vers `http://localhost:8080` grâce au fichier `proxy.conf.json`.

### Étape E — Vérifier

Vérifier le statut des services Docker :

```powershell
docker compose ps
```

| Conteneur | Rôle | Statut attendu |
|-----------|------|----------------|
| `hms-mysql` | Base de données | running / healthy |
| `hms-backend` | API Spring Boot | running / healthy |

*(Note : le conteneur `hms-frontend` n'est plus utilisé en développement local).*

Logs backend :

```powershell
docker compose logs -f backend
```

Arrêt du suivi des logs : **Ctrl + C** (n’arrête **pas** l’application).

---

## 4. Ouvrir l’app et se connecter

### 4.1 URLs importantes

| Élément | Adresse | Usage |
|---------|---------|--------|
| **Site (UI)** | http://localhost:4200 | **Principal** |
| API backend | http://localhost:8080 | Tests techniques |
| Health public | http://localhost:8080/api/health | Sonde / monitoring |
| MySQL (depuis le PC) | `localhost` port **3307** | Outils SQL optionnels |

```powershell
start http://localhost:4200
```

### 4.2 Comptes de démonstration

**Identité :** Clinique Atlas Santé · Casablanca · `www.clinique-atlas.ma`  
Mot de passe commun : **`Demo@2026`**

| Rôle | Email (recommandé) |
|------|---------------------|
| Admin | `admin@clinique-atlas.ma` |
| Médecin | `dr.benali@clinique-atlas.ma` |
| Pharmacien | `pharma@clinique-atlas.ma` |
| Laborantin | `labo@clinique-atlas.ma` |
| Réceptionniste | `reception@clinique-atlas.ma` |
| Infirmier | `infirmiere@clinique-atlas.ma` |
| Patient | `patient@clinique-atlas.ma` |

Alias legacy (même mot de passe) : `admin@gmail.com`, `raju@gmail.com`, `pha@gmail.com`, etc.

**Notes :**

- Seed **uniquement si la base est vide** (`DataSeeder` + départements marocains).
- Champs patient : **CIN**, téléphone **`+212…`** (string), **AMO/CNSS** optionnel.
- Devise affichée : **MAD** (dirham marocain).
- **Langue UI : FR + EN** — bascule sur la navbar publique, la page login, et **Paramètres → Language** (`/settings/language`).
- Réinitialiser la base après mise à jour identité / types téléphone :

```powershell
docker compose down -v
docker compose up --build -d
```

- Mot de passe seed : variable `DEMO_PASSWORD` (voir `.env.example`).

---

## 5. Sécurité (P0)

Mise à jour sécurité (blocage API ouverte, JWT stable, guards frontend, etc.).

| Mécanisme | Détail |
|-----------|--------|
| **RBAC** | Accès API et routes UI selon le rôle (ADMIN, DOCTOR, NURSE, RECEPTIONIST, PHARMACIST, LAB, PATIENT) |
| **JWT access** | ~**15 minutes** — header `Authorization: Bearer …` |
| **JWT refresh** | ~**7 jours** — `POST /api/auth/refresh` ; le frontend renouvelle automatiquement sur 401 |
| **Secret JWT** | Variable d’env **`JWT_SECRET`** (stable au redémarrage, plus de clé aléatoire) |
| **Rate limit login** | **5 tentatives / IP / 60 s** → HTTP **429** |
| **Audit** | Table `audit_logs` (login, refresh) ; admin : `GET /api/audit/recent` |
| **Health** | `GET /api/health` (public, utilisé par le healthcheck Docker) |

### Endpoints publics (sans token)

| Méthode | Chemin | Usage |
|---------|--------|--------|
| POST | `/api/auth/login` | Connexion |
| POST | `/api/auth/refresh` | Renouvellement des tokens |
| GET | `/api/health` | Santé du service |
| POST | `/api/user/saveUser` | Inscription |
| GET | `/api/departments/**` | Liste publique départements |
| POST | `/api/appointments/save` | Prise de RDV publique |
| GET | `/images/**` | Images |

**Tout le reste de `/api/**` exige un JWT valide + le bon rôle.**

### Tests rapides API

```powershell
# Santé
curl http://localhost:8080/api/health

# Sans token → refus (401/403)
curl http://localhost:8080/api/user/findAllUsers

# Login (mot de passe Demo@2026)
curl -X POST "http://localhost:8080/api/auth/login?email=admin@gmail.com&password=Demo%402026"
```

Détails techniques : [`docs/SECURITY-P0.md`](docs/SECURITY-P0.md)

---

## 6. Commandes du quotidien

| Action | Commande |
|--------|----------|
| Démarrer le backend | Depuis la racine : `docker compose up -d` |
| Démarrer + rebuild backend | Depuis la racine : `docker compose up --build -d` |
| Statut des conteneurs | Depuis la racine : `docker compose ps` |
| Arrêter le backend | Depuis la racine : `docker compose down` |
| Arrêter + supprimer la base | Depuis la racine : `docker compose down -v` |
| Logs backend | Depuis la racine : `docker compose logs -f backend` |
| Logs MySQL | Depuis la racine : `docker compose logs -f mysql` |
| Redémarrer le backend | Depuis la racine : `docker compose restart backend` |
| **Démarrer le frontend** | `cd angularProject` puis `npm start` |
| **Installer le frontend** | `cd angularProject` puis `npm install` |
| **Tests backend (JUnit)** | `cd projectSpringBoot` puis `mvn test` |
| Build frontend | `cd angularProject` puis `npm run build` |

### CI (GitHub Actions)

Pipeline **obligatoire** : [`.github/workflows/ci.yml`](.github/workflows/ci.yml)

| Job | Contenu |
|-----|---------|
| Backend | `mvn test` (sans `-DskipTests`) puis package |
| Frontend | check headers Nginx + `npm ci` + build production |
| Gate | les deux jobs doivent passer |

Headers sécurité Nginx (CSP, XFO, HSTS…) : [`angularProject/nginx.conf`](angularProject/nginx.conf) — détail [`docs/COMPTE-RENDU-FIX-NGINX-SECURITY-HEADERS.md`](docs/COMPTE-RENDU-FIX-NGINX-SECURITY-HEADERS.md).

### Rate-limit login (Redis multi-nœuds)

```powershell
# Dev mono-JVM : RATE_LIMIT_BACKEND=memory (défaut)
# Multi-nœuds / prod :
docker compose --profile redis up -d
# .env : RATE_LIMIT_BACKEND=redis
```

Prod compose active Redis automatiquement. Détail : [`docs/COMPTE-RENDU-FIX-RATE-LIMIT-REDIS.md`](docs/COMPTE-RENDU-FIX-RATE-LIMIT-REDIS.md)

### Monitoring (Prometheus / Grafana)

```powershell
docker compose --profile monitoring up -d
# Grafana  http://localhost:3000  (admin / atlas-admin-change-me)
# Prometheus http://localhost:9090
# Métriques: http://localhost:8080/actuator/prometheus
```

Détail : [`docs/COMPTE-RENDU-FIX-MONITORING-PROMETHEUS.md`](docs/COMPTE-RENDU-FIX-MONITORING-PROMETHEUS.md)

### Backups MySQL

```powershell
# Activer le service de backup (profil)
docker compose --profile backup up -d --build db-backup

# Dump immédiat
.\scripts\backup-now.ps1
# Fichiers → .\backups\*.sql.gz
```

Détail / restore / offsite : [`docs/COMPTE-RENDU-FIX-BACKUP-MYSQL.md`](docs/COMPTE-RENDU-FIX-BACKUP-MYSQL.md)

### Production HTTPS (Let’s Encrypt)

```powershell
# 1. .env : DOMAIN, CERTBOT_EMAIL, JWT_SECRET, MYSQL_*, CORS_ALLOWED_ORIGINS=https://DOMAIN
# 2. Première émission certificat (serveur public, DNS pointé)
#    Git Bash / WSL :
bash scripts/init-letsencrypt.sh

# 3. Démarrage quotidien
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

Détail : [`docs/COMPTE-RENDU-FIX-SSL-LETSENCRYPT.md`](docs/COMPTE-RENDU-FIX-SSL-LETSENCRYPT.md)  
Test local self-signed : `DOMAIN=localhost bash scripts/generate-self-signed-ssl.sh`

Le Dockerfile backend exécute les tests **par défaut**. Skip local uniquement si besoin de vitesse :

```powershell
docker compose build --build-arg SKIP_TESTS=true backend
```

Détail : [`docs/COMPTE-RENDU-FIX-TESTS-CI.md`](docs/COMPTE-RENDU-FIX-TESTS-CI.md)

### Récap ultra-simple

```powershell
# 1. Ouvrir Docker Desktop
# 2. Aller au projet
cd "C:\Users\aitha\OneDrive\Desktop\HospitalManagementSystem-Angular-SpringBoot-MySQL"

# 3. Lancer le backend
docker compose up -d

# 4. Lancer le frontend (dans un autre terminal)
cd angularProject
npm install    # (uniquement la première fois)
npm start

# 5. Ouvrir le site
start http://localhost:4200

# 6. Arrêter le backend plus tard
docker compose down
```

---

## 7. Structure du projet

```text
HospitalManagementSystem-Angular-SpringBoot-MySQL/
│
├── docker-compose.yml          ← Orchestration (3 services)
├── .env.example                ← Modèle de configuration
├── README.md                   ← Ce guide
│
├── docs/
│   ├── PFE-ANALYSE-ET-ROADMAP.md   ← Analyse PFE + plan d’action
│   └── SECURITY-P0.md              ← Détail sécurité P0
│
├── angularProject/             ← Frontend Angular
│   ├── Dockerfile
│   ├── nginx.conf              ← Proxy /api et /images → backend
│   └── src/
│
├── projectSpringBoot/          ← Backend Spring Boot
│   ├── Dockerfile
│   └── src/
│
├── docker/
│   └── mysql/init/             ← Scripts SQL (1er démarrage MySQL)
│
└── ScreenShot/                 ← Captures + infos login
```

---

## 8. Configuration (ports, secrets)

### Valeurs par défaut (Docker)

| Paramètre | Valeur |
|-----------|--------|
| Frontend | http://localhost:4200 |
| Backend | http://localhost:8080 |
| MySQL (PC hôte) | `localhost`:**3307** |
| MySQL (entre conteneurs) | host `mysql`, port `3306` |
| Base | `hms` |
| User DB | `hms` |
| Password DB | `hms` |
| Root MySQL | `root` |
| Mot de passe comptes démo | `Demo@2026` |

### Pourquoi MySQL sur 3307 ?

Beaucoup de PC ont déjà MySQL sur **3306**.  
Docker expose **3307** sur l’hôte pour éviter le conflit.  
Entre conteneurs, le backend utilise toujours `mysql:3306`.

### Variables utiles (`.env` / `.env.example`)

| Variable | Rôle |
|----------|------|
| `FRONTEND_PORT` | Port du site sur l’hôte |
| `BACKEND_PORT` | Port de l’API sur l’hôte |
| `MYSQL_PORT` | Port MySQL sur l’hôte |
| `MYSQL_*` | Identifiants base |
| `CORS_ALLOWED_ORIGINS` | Origines autorisées |
| **`JWT_SECRET`** | Secret de signature JWT (**à changer hors local**) |
| `JWT_ACCESS_EXPIRATION_MS` | Durée access token (défaut 900000 = 15 min) |
| `JWT_REFRESH_EXPIRATION_MS` | Durée refresh token (défaut 7 jours) |
| `DEMO_PASSWORD` | Mot de passe des users seed |
| `LOGIN_RATE_LIMIT_MAX` | Max tentatives login / fenêtre |
| `LOGIN_RATE_LIMIT_WINDOW_MS` | Fenêtre rate limit (ms) |

> En production / démo publique : générez un secret fort, par ex.  
> `openssl rand -base64 32` → coller dans `JWT_SECRET`.

---

## 9. Problèmes fréquents

### 1. Docker ne répond pas

**Cause :** Docker Desktop non démarré ou pas prêt.

**Fix :** démarrer Docker Desktop → attendre l’icône stable → `docker version` → relancer `docker compose up -d`.

---

### 2. Port déjà utilisé

**Cause :** un autre programme utilise 4200, 8080 ou 3307.

**Fix — changer les ports dans `.env` :**

```env
FRONTEND_PORT=4201
BACKEND_PORT=8081
MYSQL_PORT=3308
```

```powershell
docker compose down
docker compose up -d
```

---

### 3. Site blanc / erreur réseau

1. `docker compose ps` — 3 services healthy
2. Attendre 1–2 min au premier démarrage du backend
3. Logs :

```powershell
docker compose logs backend
docker compose logs frontend
```

4. Réessayer http://localhost:4200

---

### 4. Backend ne se connecte pas à MySQL

```powershell
docker compose logs mysql
docker compose logs backend
docker compose restart backend
```

Reset complet de la base :

```powershell
docker compose down -v
docker compose up --build -d
```

> `down -v` **efface** les données MySQL Docker.

---

### 5. Login échoue avec `Demo@2026`

**Cause :** ancienne base seedée avec le mot de passe `123`.

**Fix :**

```powershell
docker compose down -v
docker compose up --build -d
```

---

### 6. API renvoie 401 / 403

**Normal** sans token, ou avec un rôle insuffisant.

- Se connecter via l’UI (token stocké automatiquement)
- Ou envoyer `Authorization: Bearer <accessToken>` après login
- Token expiré (~15 min) : le frontend appelle `/api/auth/refresh` ; sinon se reconnecter

---

### 7. Mauvais dossier

Erreur typique : `no configuration file provided: not found`

```powershell
cd "C:\Users\aitha\OneDrive\Desktop\HospitalManagementSystem-Angular-SpringBoot-MySQL"
dir
docker compose up -d
```

---

### 8. Build lent ou en échec (réseau)

Vérifier Internet, puis :

```powershell
docker compose up --build -d
```

---

## 10. Développement sans Docker (optionnel)

| Outil | Version conseillée |
|-------|--------------------|
| JDK | 17+ |
| Maven | 3.9+ |
| Node.js | 18+ |
| MySQL | 8 |

**Backend :**

```powershell
cd projectSpringBoot
# Configurer application.properties ou variables d'env (DB + JWT_SECRET)
mvn spring-boot:run
```

**Frontend :**

```powershell
cd angularProject
npm ci
npm start
```

L’UI dev (`ng serve`) appelle l’API sur `http://localhost:8080` (`environment.ts`).

---

## 11. Technologies

### Frontend

- Angular 18, TypeScript, Bootstrap 5, RxJS
- Auth : JWT access + refresh, `AuthGuard` / `RoleGuard`
- Nginx (prod Docker) : SPA + reverse proxy `/api`

### Backend

- Spring Boot 3.3, Java 17
- Spring Security (stateless JWT, RBAC `ROLE_*`)
- Spring Data JPA, Validation, BCrypt
- JWT (jjwt) : access + refresh
- Rate limiting login, journal d’audit

### Data & DevOps

- MySQL 8
- Docker multi-stage (frontend Node → Nginx, backend Maven → JRE)
- Docker Compose + healthchecks
- Variables d’environnement (`.env.example`)

---

## 12. Documentation PFE

| Document | Contenu |
|----------|---------|
| [`docs/PFE-ANALYSE-ET-ROADMAP.md`](docs/PFE-ANALYSE-ET-ROADMAP.md) | Analyse complète, adaptation Maroc, design 2026, backlog P0→P5 |
| [`docs/SECURITY-P0.md`](docs/SECURITY-P0.md) | Détail des correctifs sécurité P0 |
| [`docs/MAROC-IDENTITE-P1.md`](docs/MAROC-IDENTITE-P1.md) | Identité Maroc, i18n FR/EN, CIN/AMO, MAD |
| [`docs/RAPPORT-AUDIT-PFE-PRODUCTION.md`](docs/RAPPORT-AUDIT-PFE-PRODUCTION.md) | Audit production / scores |
| [`docs/COMPTE-RENDU-FIX-TESTS-CI.md`](docs/COMPTE-RENDU-FIX-TESTS-CI.md) | JUnit 57 + CI obligatoire |
| [`ScreenShot/Login Information.txt`](ScreenShot/Login%20Information.txt) | Comptes démo |

**Roadmap en cours (résumé) :**

| Phase | Thème | Statut |
|-------|--------|--------|
| **P0** | Sécurité (RBAC, JWT, refresh, rate limit, audit, guards) | **Fait** |
| **P0** | Tests JUnit + CI GitHub Actions | **Fait** (57 tests) |
| **P1** | Identité Maroc + FR/EN + CIN/AMO + MAD + seed | **Fait** |
| P2 | Design / UX 2026 + dashboards | En cours / partiel |
| P3 | Parcours métier bout-en-bout | À faire |
| P4 | CD (push images) + compose prod renforcé | Partiel (`docker-compose.prod.yml`) |
| P5 | Mémoire, démo jury, polish | À faire |

---

## 13. Captures d’écran

### Landing / pages publiques

#### Home Page

![Landing Page](https://github.com/user-attachments/assets/4dd44c26-8de7-418e-a18a-6e4cf58cf268)

#### All Department

![Department List](https://github.com/user-attachments/assets/8b47393d-c3ca-437b-bdcd-4e1e9d6b7389)

#### Login Page

![Login Page](https://github.com/user-attachments/assets/56a5eac5-bdca-4eb6-8ee6-ef2fb5f433fa)

#### Public Appointment

![Appointment Page 01 (without login)](https://github.com/user-attachments/assets/4c529ae4-524a-4aed-97d7-08e5a1d4e56a)
![Appointment Page 02 (without login)](https://github.com/user-attachments/assets/2386eae9-5725-48a9-b388-d6d22de0603e)

### Rôle : Admin

#### Department List

![Admin - Department List](https://github.com/user-attachments/assets/48b868c5-9624-4ba7-aec3-9c8c07cdfbf1)

#### Manufacturer List

![Admin - Manufacturer List](https://github.com/user-attachments/assets/bf1ef034-65be-41ba-ace3-353423532925)

#### User List

![Admin - User List](https://github.com/user-attachments/assets/af83e533-d9e7-41c4-8ce4-d819e2b6f5cb)

#### Create New User

![Admin - Create User with Role base](https://github.com/user-attachments/assets/c7b06f6d-3255-4c14-862a-ba1dd4bda602)

#### Create User Role Base

![Admin - Role Doctor than add 4 extra row](https://github.com/user-attachments/assets/77554a7e-0008-4aee-be72-55c802c441ed)

### Rôle : Médecin

#### Create Prescription

![Doctor - Create Prescription](https://github.com/user-attachments/assets/7d4e47d9-4906-48cc-a181-f6d59acf1b93)

#### Medicine List Print

![Doctor - Create Medinice List Print](https://github.com/user-attachments/assets/58a6b784-84ed-4859-b688-1371a1efc9b4)

### Rôle : Pharmacien

#### Medicine List

![Pharmacist Medicine List](https://github.com/user-attachments/assets/c11e56aa-3233-4534-9841-568738dc1296)

#### Medicine Bill Create

![Pharmacist Medicine Bill Create](https://github.com/user-attachments/assets/25e2b3ef-8fa9-4917-a158-dc1402292ee0)

#### Medicine Bill List

![Pharmacist Medicine Bill List](https://github.com/user-attachments/assets/4ab645e9-a010-4e59-b976-bf71d4a7bdaa)

### Rôle : Laborantin

#### Create Reports

![Laboratorist Create Reports](https://github.com/user-attachments/assets/ec061ad0-a308-4853-a5b1-a512618cd3a6)

#### Reports List

![Laboratorist Report List](https://github.com/user-attachments/assets/8fe4681a-91eb-43ea-a896-32bb69a6915b)

### Rôle : Réceptionniste

#### Assign Doctors in Appointment

![Receptionist - Assign Doctors against Appointment](https://github.com/user-attachments/assets/c59c083d-c369-4251-857a-9fa326545937)

#### Receptionist Jobs

![Receptionist Jobs](https://github.com/user-attachments/assets/e48f7cf8-3c86-4189-b6b6-f205b0cc2b9b)

### Rôle : Patient

#### Patient Jobs

![Patient Jobs](https://github.com/user-attachments/assets/4fef540f-f89f-41ab-9722-bd471acd18a3)

### Commun à tous les rôles

#### Welcome Page

![Common Welcome Page for all](https://github.com/user-attachments/assets/9df36514-adec-469e-8c77-89d2020be725)

#### Activities

![Activities - Common for all](https://github.com/user-attachments/assets/3dee0c7e-4aeb-47ac-8888-55d68e2b3be6)

---

Les suggestions d’amélioration sont les bienvenues.

## 14. Licence

Projet **éducatif** (PFE / apprentissage). Usage local et académique.
