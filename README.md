# Hospital Management System (HMS)

Hospital Management System is a full-stack application built with Angular for the frontend and Spring Boot with MySQL for the backend. It provides role-based access for Admin, Doctor, Pharmacist, Laboratorist, Receptionist, and Patient.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Requirements](#requirements)
- [Installation](#installation)
- [How to Run](#how-to-run)
- [Default Configuration](#default-configuration)
- [Screenshots](#screenshots)
- [License](#license)

## Project Overview

The application is organized into two main parts:

1. `angularProject/` for the Angular frontend.
2. `projectSpringBoot/` for the Spring Boot backend and MySQL API.

The system supports these user roles:

1. Admin
2. Doctor
3. Pharmacist
4. Laboratorist
5. Receptionist
6. Patient

## Requirements

Before starting, install the following tools on your machine:

1. Node.js 18+ and npm.
2. Java JDK 17 or later.
3. Maven 3.9+.
4. MySQL Server.
5. Angular CLI 18 if you want global Angular commands, otherwise `npx` is enough.

## Installation

### 1. Clone the repository

```bash
git clone <repository-url>
cd HospitalManagementSystem-Angular-SpringBoot-MySQL
```

### 2. Create the MySQL database

Create a database named `hms` in MySQL before starting the backend.

```sql
CREATE DATABASE hms;
```

### 3. Configure backend database access

Open [projectSpringBoot/src/main/resources/application.properties](projectSpringBoot/src/main/resources/application.properties) and verify these values:

- `spring.datasource.url=jdbc:mysql://localhost:3306/hms`
- `spring.datasource.username=root`
- `spring.datasource.password=jee59`

If your MySQL user or password is different, update the file accordingly.

### 4. Install frontend dependencies

```bash
cd angularProject
npm install
```

### 5. Install backend dependencies

The backend uses Maven. This repository does not include a working Maven wrapper, so use a local Maven installation.

```bash
cd projectSpringBoot
& 'C:\ProgramData\chocolatey\lib\maven\apache-maven-3.9.16\bin\mvn.cmd' clean compile
```

If `mvn` is not recognized in your terminal, use the full path above on Windows or add Maven to your `PATH`.

## How to Run

### 1. Start the backend first

From the `projectSpringBoot/` folder:

```bash
& 'C:\ProgramData\chocolatey\lib\maven\apache-maven-3.9.16\bin\mvn.cmd' spring-boot:run
```

If your shell already knows `mvn`, you can use `mvn spring-boot:run` instead.

The backend runs on `http://localhost:8080`.

### 2. Start the frontend

Open a second terminal in the `angularProject/` folder:

```bash
npm start
```

The frontend runs on `http://localhost:4200`.

### 3. Open the application

Visit `http://localhost:4200` in your browser after both services are running.

## Default Configuration

The current project configuration uses:

- Backend API base URL: `http://localhost:8080`
- Backend port: `8080`
- Frontend port: `4200`
- MySQL database: `hms`

If you change any of these values, make sure the frontend and backend point to the same API host.

## Technologies Used

### Frontend Development

- [<img src="https://github.com/user-attachments/assets/d591596e-3be6-40e2-9e77-a22e52611071" width="40" height="40">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/9e5891f0-25f9-4e6a-afb7-4e0c2d2dc109" width="40" height="40">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/76105614-0d88-4d34-9472-6a72e8c4415c" width="40" height="40">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/19881f38-d86a-4d10-87c9-e491f49793f1" width="40" height="40">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/1d546873-8eb2-40e3-bddc-eb903a1fdbcc" width="40" height="40">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/f3e7b973-2135-4c4e-b231-f74ee7b01d83" width="40" height="40">](https://github.com/mostofa-rezvi)

### Backend Development

- [<img src="https://github.com/user-attachments/assets/aa4a0ee5-8721-4339-bd52-8804c9780d4e" width="60" height="60">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/cda9df90-af0f-4ef2-8a4f-6ed33832501e" width="50" height="50">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/cc4a9948-912f-48c6-a04c-3ba916849f5c" width="100" height="40">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/41e62829-d1f3-46c7-a3f9-ce7bec94c0e2" width="100" height="40">](https://github.com/mostofa-rezvi)
- [<img src="https://github.com/user-attachments/assets/ccca53de-9d4b-4c05-8c00-7353b598fb10" width="50" height="40">](https://github.com/mostofa-rezvi)

### Software And Tools Required

> Visual Studio

> IntelliJ IDEA

> MySQL

> Java JDK 17+

> Spring Initializer

---

# Screenshots

## Landing Page:

### :pushpin: Home Page

![Landing Page](https://github.com/user-attachments/assets/4dd44c26-8de7-418e-a18a-6e4cf58cf268)

### :pushpin: All Department

![Department List](https://github.com/user-attachments/assets/8b47393d-c3ca-437b-bdcd-4e1e9d6b7389)

### :pushpin: Login Page (Also Registration and Forget Password)

![Login Page](https://github.com/user-attachments/assets/56a5eac5-bdca-4eb6-8ee6-ef2fb5f433fa)

### :pushpin: Public Appointment (Part 1 & 2)

![Appointment Page 01 (without login)](https://github.com/user-attachments/assets/4c529ae4-524a-4aed-97d7-08e5a1d4e56a)
![Appointment Page 02 (without login)](https://github.com/user-attachments/assets/2386eae9-5725-48a9-b388-d6d22de0603e)

## Role 1: Admin

### :pushpin: Department List (Admin)

![Admin - Department List](https://github.com/user-attachments/assets/48b868c5-9624-4ba7-aec3-9c8c07cdfbf1)

### :pushpin: Manufacturer List (Admin)

![Admin - Manufacturer List](https://github.com/user-attachments/assets/bf1ef034-65be-41ba-ace3-353423532925)

### :pushpin: User List (Admin)

![Admin - User List](https://github.com/user-attachments/assets/af83e533-d9e7-41c4-8ce4-d819e2b6f5cb)

### :pushpin: Create New User (Admin)

![Admin - Create User with Role base](https://github.com/user-attachments/assets/c7b06f6d-3255-4c14-862a-ba1dd4bda602)

### :pushpin: Create User Role Base (Admin)

![Admin - Role Doctor than add 4 extra row](https://github.com/user-attachments/assets/77554a7e-0008-4aee-be72-55c802c441ed)

## Role 2: Doctor

### :pushpin: Create Prescription (Doctor)

![Doctor - Create Prescription](https://github.com/user-attachments/assets/7d4e47d9-4906-48cc-a181-f6d59acf1b93)

### :pushpin: Medinice List Print (Doctor)

![Doctor - Create Medinice List Print](https://github.com/user-attachments/assets/58a6b784-84ed-4859-b688-1371a1efc9b4)

## Role 3: Pharmacist

### :pushpin: All Medicine List (Pharmacist)

![Pharmacist Medicine List](https://github.com/user-attachments/assets/c11e56aa-3233-4534-9841-568738dc1296)

### :pushpin: Medicine Bill Create (Pharmacist)

![Pharmacist Medicine Bill Create](https://github.com/user-attachments/assets/25e2b3ef-8fa9-4917-a158-dc1402292ee0)

### :pushpin: Medicine Bill List (Pharmacist)

![Pharmacist Medicine Bill List](https://github.com/user-attachments/assets/4ab645e9-a010-4e59-b976-bf71d4a7bdaa)

## Role 4: Laboratorist

### :pushpin: Create Reports (Laboratorist)

![Laboratorist Create Reports](https://github.com/user-attachments/assets/ec061ad0-a308-4853-a5b1-a512618cd3a6)

### :pushpin: Reports List (Laboratorist)

![Laboratorist Report List](https://github.com/user-attachments/assets/8fe4681a-91eb-43ea-a896-32bb69a6915b)

## Role 5: Receptionist

### :pushpin: Assign Doctors in Appointment (Receptionist)

![Receptionist - Assign Doctors against Appointment](https://github.com/user-attachments/assets/c59c083d-c369-4251-857a-9fa326545937)

### :pushpin: Receptionist Jobs

![Receptionist Jobs](https://github.com/user-attachments/assets/e48f7cf8-3c86-4189-b6b6-f205b0cc2b9b)

## Role 6: Patient

### :pushpin: Patient Jobs

![Patient Jobs](https://github.com/user-attachments/assets/4fef540f-f89f-41ab-9722-bd471acd18a3)

## For All (Common)

### :pushpin: Welcome Page (After Login & Common for all)

![Common Welcome Page for all](https://github.com/user-attachments/assets/9df36514-adec-469e-8c77-89d2020be725)

### :pushpin: Activities (Common for all)

![Activities - Common for all](https://github.com/user-attachments/assets/3dee0c7e-4aeb-47ac-8888-55d68e2b3be6)

---

**"Suggestions and project Improvements are always Invited!"**  
Thanks a lot,  
Project Leader

### License: ### [Mostofa Rezvi](https://github.com/mostofa-rezvi)
