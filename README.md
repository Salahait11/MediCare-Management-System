# Hospital Management System (HMS)

Complete beginner-friendly guide to run this project **even if you do not know Docker, Angular, or Spring Boot**.

This is a hospital management web application:

| Part | Technology | Role |
|------|------------|------|
| Interface (frontend) | Angular | What you see in the browser |
| API (backend) | Spring Boot | Business logic + security |
| Database | MySQL | Data storage |

With **Docker**, all 3 parts start together. You do **not** need to install Java, Node.js, Maven, or MySQL manually.

---

## Table of Contents

1. [What this project does](#1-what-this-project-does)
2. [What you need to install (once)](#2-what-you-need-to-install-once)
3. [Run the project (step by step)](#3-run-the-project-step-by-step)
4. [Open the app and log in](#4-open-the-app-and-log-in)
5. [Everyday commands](#5-everyday-commands)
6. [Project structure](#6-project-structure)
7. [Configuration (ports, passwords)](#7-configuration-ports-passwords)
8. [Common problems and fixes](#8-common-problems-and-fixes)
9. [Technologies](#9-technologies)
10. [Screenshots](#10-screenshots)
11. [License](#11-license)

---

## 1. What this project does

Web application with role-based access:

| Role | Example actions |
|------|-----------------|
| **Admin** | Users, departments, manufacturers |
| **Doctor** | Prescriptions |
| **Pharmacist** | Medicines, bills |
| **Laboratorist** | Tests, reports |
| **Receptionist** | Appointments, assign doctors |
| **Patient** | Patient area |

---

## 2. What you need to install (once)

### 2.1 Docker Desktop (required)

Docker runs the app in isolated “boxes” (containers).

1. Download Docker Desktop:  
   **https://www.docker.com/products/docker-desktop/**
2. Install it (enable **WSL 2** if Windows asks for it).
3. Restart your PC if the installer asks you to.
4. Open **Docker Desktop** from the Start menu.
5. Wait until the whale icon in the system tray is **stable**  
   (no more “Starting…” message).

> **Important:** Keep Docker Desktop **open** while you use the project.

### 2.2 Check that Docker works

1. Open **PowerShell** (right-click Start → Windows PowerShell or Terminal).
2. Run these commands one by one:

```powershell
docker version
docker compose version
```

**Expected result:**

- `docker version` shows both a **Client** section and a **Server** section.
- If you see an error like `dockerDesktopLinuxEngine` or `cannot connect`  
  → Docker Desktop is not ready yet. Wait about 1 minute and try again.

---

## 3. Run the project (step by step)

### Step A — Open the project folder

In PowerShell, go to the **project root** (the folder that contains `docker-compose.yml`).

If the project is already on your Desktop:

```powershell
cd "C:\Users\aitha\OneDrive\Desktop\HospitalManagementSystem-Angular-SpringBoot-MySQL"
```

If you clone from Git:

```powershell
git clone <repository-url>
cd HospitalManagementSystem-Angular-SpringBoot-MySQL
```

**How do you know you are in the right place?**

```powershell
dir
```

You should at least see:

- `docker-compose.yml`
- `angularProject`
- `projectSpringBoot`
- `README.md`

> If you are only inside `angularProject`, Docker commands will fail. Go up one folder with `cd ..`.

---

### Step B — (Optional) Customize ports / passwords

Default values already work. You can skip this step.

To customize:

```powershell
copy .env.example .env
```

Then open the `.env` file with Notepad and edit values if needed.

---

### Step C — Start the application

**First time** (or after code changes):

```powershell
docker compose up --build -d
```

**Simple explanation of the command:**

| Word | Meaning |
|------|---------|
| `docker compose` | Tool that starts several services together |
| `up` | Start |
| `--build` | Build images (frontend + backend) |
| `-d` | Background mode (terminal stays free) |

**The first build can take 5 to 15 minutes** (downloading dependencies).  
Do not close Docker Desktop during this time.

**Next times** (faster):

```powershell
docker compose up -d
```

---

### Step D — Check that everything is running

```powershell
docker compose ps
```

You should see **3 services**:

| Name | Role | Expected status |
|------|------|-----------------|
| `hms-mysql` | Database | running / healthy |
| `hms-backend` | Spring Boot API | running / healthy |
| `hms-frontend` | Angular website | running / healthy |

If the backend is still starting, **wait 1–2 minutes**, then run again:

```powershell
docker compose ps
```

To view backend logs (useful when something fails):

```powershell
docker compose logs -f backend
```

To stop following logs: **Ctrl + C** (this does **not** stop the application).

---

## 4. Open the app and log in

### 4.1 Important URLs

| What | URL / address | Use it? |
|------|----------------|---------|
| **Website (UI)** | http://localhost:4200 | **Yes — this is the main one** |
| Backend API | http://localhost:8080 | For technical tests only |
| MySQL (from your PC) | `localhost` port **3307** | Optional SQL tools |

Open Chrome / Edge / Firefox and go to:

```
http://localhost:4200
```

Or in PowerShell:

```powershell
start http://localhost:4200
```

### 4.2 Demo accounts

Common password for these accounts: **`123`**

| Role | Email |
|------|--------|
| Admin | `admin@gmail.com` |
| Doctor | `raju@gmail.com` |
| Pharmacist | `pha@gmail.com` |
| Laboratorist | `rblannk@gmail.com` |
| Receptionist | `recep@gmail.com` |
| Patient | `child@gmail.com` |

> These accounts exist only if the database was already seeded (SQL import or existing data).  
> Otherwise, register as a Patient, or create users as Admin once the system is ready.

---

## 5. Everyday commands

Always run these from the **project root** (where `docker-compose.yml` is).

| Action | Command |
|--------|---------|
| Start | `docker compose up -d` |
| Start + rebuild | `docker compose up --build -d` |
| Check status | `docker compose ps` |
| Stop (keeps data) | `docker compose down` |
| Stop + **delete database** | `docker compose down -v` |
| Backend logs | `docker compose logs -f backend` |
| Frontend logs | `docker compose logs -f frontend` |
| MySQL logs | `docker compose logs -f mysql` |
| Restart backend only | `docker compose restart backend` |

### Ultra-simple summary

```powershell
# 1. Open Docker Desktop
# 2. Go to the project
cd "C:\Users\aitha\OneDrive\Desktop\HospitalManagementSystem-Angular-SpringBoot-MySQL"

# 3. Start
docker compose up --build -d

# 4. Check
docker compose ps

# 5. Open the website
start http://localhost:4200

# 6. Stop later
docker compose down
```

---

## 6. Project structure

```
HospitalManagementSystem-Angular-SpringBoot-MySQL/
│
├── docker-compose.yml          ← Main Docker file (starts everything)
├── .env.example                ← Configuration example
├── README.md                   ← This guide
│
├── angularProject/             ← Angular frontend
│   ├── Dockerfile
│   ├── nginx.conf              ← Reverse proxy /api → backend
│   └── src/
│
├── projectSpringBoot/          ← Spring Boot backend
│   ├── Dockerfile
│   └── src/
│
├── docker/
│   └── mysql/init/             ← Optional SQL scripts (first MySQL start only)
│
└── ScreenShot/                 ← Screenshots & login info
```

### How it works (simple diagram)

```
You (browser)
      │
      │  http://localhost:4200
      ▼
┌─────────────────────┐
│  Frontend (Nginx)   │  ← Angular pages
│  container: frontend│
└──────────┬──────────┘
           │  /api/... forwarded automatically
           ▼
┌─────────────────────┐
│  Spring Backend     │  ← API port 8080 (inside Docker)
│  container: backend │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  MySQL              │  ← database "hms"
│  container: mysql   │
└─────────────────────┘
```

You only need to open **http://localhost:4200**. Docker handles the rest.

---

## 7. Configuration (ports, passwords)

### Default values (Docker)

| Setting | Value |
|---------|--------|
| Frontend | http://localhost:4200 |
| Backend | http://localhost:8080 |
| MySQL (from your PC) | host `localhost`, port **3307** |
| MySQL (between containers) | host `mysql`, port `3306` |
| Database name | `hms` |
| DB user | `hms` |
| DB password | `hms` |
| MySQL root password | `root` |

### Why is MySQL on port 3307?

Many computers already have MySQL installed on port **3306**.  
Docker uses **3307** on your machine to avoid that conflict.  
Inside Docker, the backend still uses `mysql:3306` (this is normal).

### Optional `.env` file

Copy `.env.example` to `.env` to change:

- `FRONTEND_PORT`
- `BACKEND_PORT`
- `MYSQL_PORT`
- `MYSQL_PASSWORD`
- etc.

---

## 8. Common problems and fixes

### Problem 1: `failed to connect to the docker API` / `dockerDesktopLinuxEngine`

**Cause:** Docker Desktop is not started (or not ready yet).

**Fix:**

1. Start Docker Desktop.
2. Wait until the icon is stable.
3. Check with `docker version`.
4. Run `docker compose up -d` again.

---

### Problem 2: Port already in use (`bind` / `port is already allocated`)

**Cause:** Another program is using 4200, 8080, or 3307.

**Fix A — change ports in `.env`:**

```env
FRONTEND_PORT=4201
BACKEND_PORT=8081
MYSQL_PORT=3308
```

Then:

```powershell
docker compose down
docker compose up -d
```

**Fix B — stop local MySQL** if it is blocking the old port 3306.

> Note: this project already uses **3307** for Docker MySQL on the host to avoid the most common conflict with 3306.

---

### Problem 3: Website does not open / blank page / network error

1. Check that all 3 containers are running: `docker compose ps`
2. Wait 1–2 minutes (especially the backend on first start).
3. Check logs:

```powershell
docker compose logs backend
docker compose logs frontend
```

4. Try http://localhost:4200 again.

---

### Problem 4: Backend cannot connect to MySQL

```powershell
docker compose logs mysql
docker compose logs backend
docker compose restart backend
```

If needed, full database reset:

```powershell
docker compose down -v
docker compose up --build -d
```

> Warning: `down -v` **deletes** Docker database data.

---

### Problem 5: Wrong folder

Typical error: `no configuration file provided: not found`

**Fix:**

```powershell
cd "C:\Users\aitha\OneDrive\Desktop\HospitalManagementSystem-Angular-SpringBoot-MySQL"
dir
docker compose up -d
```

---

### Problem 6: Build is very slow or fails (network)

- Check your Internet connection.
- Retry:

```powershell
docker compose up --build -d
```

---

## 9. Technologies

### Frontend

- Angular, TypeScript, HTML, CSS, Bootstrap, RxJS

### Backend

- Spring Boot, Java 17, Spring Security, Spring Data JPA, JWT

### Data & deployment

- MySQL 8
- Docker / Docker Compose
- Nginx (frontend server + `/api` proxy)

### Optional tools (outside Docker)

- Visual Studio Code / IntelliJ IDEA  
- Node.js 18+, JDK 17+, Maven 3.9+ — **only** if you develop without Docker

---

## 10. Screenshots

### Landing / public pages

#### Home Page

![Landing Page](https://github.com/user-attachments/assets/4dd44c26-8de7-418e-a18a-6e4cf58cf268)

#### All Department

![Department List](https://github.com/user-attachments/assets/8b47393d-c3ca-437b-bdcd-4e1e9d6b7389)

#### Login Page

![Login Page](https://github.com/user-attachments/assets/56a5eac5-bdca-4eb6-8ee6-ef2fb5f433fa)

#### Public Appointment

![Appointment Page 01 (without login)](https://github.com/user-attachments/assets/4c529ae4-524a-4aed-97d7-08e5a1d4e56a)
![Appointment Page 02 (without login)](https://github.com/user-attachments/assets/2386eae9-5725-48a9-b388-d6d22de0603e)

### Role: Admin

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

### Role: Doctor

#### Create Prescription

![Doctor - Create Prescription](https://github.com/user-attachments/assets/7d4e47d9-4906-48cc-a181-f6d59acf1b93)

#### Medicine List Print

![Doctor - Create Medinice List Print](https://github.com/user-attachments/assets/58a6b784-84ed-4859-b688-1371a1efc9b4)

### Role: Pharmacist

#### Medicine List

![Pharmacist Medicine List](https://github.com/user-attachments/assets/c11e56aa-3233-4534-9841-568738dc1296)

#### Medicine Bill Create

![Pharmacist Medicine Bill Create](https://github.com/user-attachments/assets/25e2b3ef-8fa9-4917-a158-dc1402292ee0)

#### Medicine Bill List

![Pharmacist Medicine Bill List](https://github.com/user-attachments/assets/4ab645e9-a010-4e59-b976-bf71d4a7bdaa)

### Role: Laboratorist

#### Create Reports

![Laboratorist Create Reports](https://github.com/user-attachments/assets/ec061ad0-a308-4853-a5b1-a512618cd3a6)

#### Reports List

![Laboratorist Report List](https://github.com/user-attachments/assets/8fe4681a-91eb-43ea-a896-32bb69a6915b)

### Role: Receptionist

#### Assign Doctors in Appointment

![Receptionist - Assign Doctors against Appointment](https://github.com/user-attachments/assets/c59c083d-c369-4251-857a-9fa326545937)

#### Receptionist Jobs

![Receptionist Jobs](https://github.com/user-attachments/assets/e48f7cf8-3c86-4189-b6b6-f205b0cc2b9b)

### Role: Patient

#### Patient Jobs

![Patient Jobs](https://github.com/user-attachments/assets/4fef540f-f89f-41ab-9722-bd471acd18a3)

### Common for all roles

#### Welcome Page

![Common Welcome Page for all](https://github.com/user-attachments/assets/9df36514-adec-469e-8c77-89d2020be725)

#### Activities

![Activities - Common for all](https://github.com/user-attachments/assets/3dee0c7e-4aeb-47ac-8888-55d68e2b3be6)

---

**Suggestions and project improvements are always welcome.**

## 11. License

Educational project for local / learning use.
