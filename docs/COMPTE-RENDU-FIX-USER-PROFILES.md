# Compte rendu — Correctif P2 : User god-table → profils séparés

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | User god-table — Moyenne / P2 (évolution modèle) |
| **Statut** | **Corrigé** |

---

## 1. Problème

Table `users` « god-table » : colonnes **nulles pour 90 % des lignes**

| Colonnes sparse | Rôle concerné |
|-----------------|---------------|
| `doctor_degree`, `doctor_speciality`, `doctor_license` | DOCTOR |
| `nurse_degree`, `nurse_speciality`, `nurse_license` | NURSE |
| `cin`, `amo_number` | PATIENT (surtout) |

- Violation du principe « un user auth + demography / données métier par rôle »
- Évolution difficile (nouveaux champs staff, multi-clinique, etc.)

---

## 2. Solution

### Flyway V6

`db/migration/V6__user_role_profiles.sql`

| Table | PK | Contenu |
|-------|-----|---------|
| `doctor_profiles` | `user_id` → users | degree, speciality, license |
| `nurse_profiles` | `user_id` → users | degree, speciality, license |
| `patient_profiles` | `user_id` → users | cin, amo_number (+ index cin) |

1. CREATE tables  
2. **Migrate** données existantes depuis colonnes users  
3. **DROP** colonnes sparse sur `users` (+ index `idx_users_cin`)

### Entités JPA

```
User (auth + demography + role + department)
 ├── DoctorProfile  @OneToOne LAZY cascade ALL orphanRemoval
 ├── NurseProfile   @OneToOne LAZY …
 └── PatientProfile @OneToOne LAZY …
```

`@MapsId` : PK profil = `user_id`.

### API inchangée (FE)

DTOs `UserRequestDto` / `UserResponseDto` restent **plats** (`doctorDegree`, `cin`, …).

| Couche | Rôle |
|--------|------|
| `UserMapper` | `@AfterMapping` remplit les champs plats depuis les profils |
| `UserService.syncProfilesFromDto` | dual-write selon `role` |
| `UserRepository` | `@EntityGraph` inclut les 3 profils + department |

### Sécurité inscription publique

`sanitizePublicRegistrationFields` : `doctorProfile` / `nurseProfile` / `department` → **null**  
(rôle forcé `PATIENT` inchangé).

### Seeder

- Patients : `PatientProfile` (CIN + AMO)
- Médecins : `DoctorProfile` (diplôme + spécialité) à l’assignation de département

---

## 3. Tests

```bash
cd projectSpringBoot
mvn test
```

| Test | Couverture |
|------|------------|
| `UserMapperTest` | DTO plat hydraté depuis Doctor/Patient profiles ; password absent |
| `UserRegistrationSecurityTest` | profil médecin injecté → strip à l’inscription publique |
| `FetchTypePolicyTest` | `doctorProfile` / `nurseProfile` / `patientProfile` **LAZY** |

---

## 4. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Colonnes sparse users | 8 | **0** |
| Tables profils 1:1 | — | **3** |
| Contrat API FE | plat | **inchangé** |
| Item #24 | Ouvert | **Corrigé** |

---

## 5. Phrase soutenance (20 s)

> « La table users mélangeait auth et champs métier doctor/nurse/patient. Nous avons extrait trois tables de profil 1:1 via Flyway V6, avec cascade JPA et des DTOs plats pour ne pas casser le frontend Angular. »

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
