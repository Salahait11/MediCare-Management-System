# Compte rendu — Correctif P1 : Entités = DTO API + MapStruct

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS |
| **Réf. audit** | Entités = DTO API — Haute / P1 (couplage / fuite de champs) |
| **Statut** | **Corrigé** (couche critique + MapStruct) |

---

## 1. Problème

- Controllers / services exposaient des **entités JPA** (`User`, `Appointment`, `Bill`…)
- Risques :
  - **fuite de champs** (hash password, graphes EAGER, UserDetails)
  - **mass assignment** (client peut envoyer des relations arbitraires)
  - **couplage** schéma DB ↔ contrat API
- Angular consommait la forme JSON des entités (compatibilité à préserver)

---

## 2. Solution

### Dépendances

```xml
mapstruct 1.5.5.Final
lombok-mapstruct-binding 0.2.0
```

Annotation processors : Lombok → MapStruct (ordre dans `maven-compiler-plugin`).

### DTOs

| Package | Types |
|---------|--------|
| `security.dto` | `UserRequestDto`, `UserResponseDto`, `UserSummaryDto`, `UserMapper` |
| `hospital.dto` | Appointment/Bill/Medicine/Department request+response, summaries, `HospitalMapper` |

**Sécurité champs :**

- `UserResponseDto` : **pas de champ password**
- Nested users : `UserSummaryDto` (id, name, email, role, image…) — pas de hash
- Department / manufacturer : summaries sans listes d’utilisateurs
- Write : ids plats (`doctorId`) **ou** forme FE nested `{ doctor: { id } }` (compat)

### MapStruct

```java
@Mapper(componentModel = "spring")
public interface UserMapper {
  UserResponseDto toResponse(User user);   // password never mapped
  UserSummaryDto toSummary(User user);
  User toEntity(UserRequestDto dto);
}
```

`HospitalMapper` compose `UserMapper` pour appointments, bills, prescriptions, reports, medicines.

### Services (réponses = DTO)

| Service | Changement |
|---------|------------|
| `UserService` | pages/find/save/update → `UserResponseDto` |
| `AuthService` + `/auth/me` | login/refresh/me → `UserResponseDto` |
| `AppointmentService` | listes + CRUD → `AppointmentResponseDto` |
| `BillService` | listes + CRUD → `BillResponseDto` |
| `DepartmentService` | → `DepartmentSummaryDto` |
| `MedicineService` | → `MedicineResponseDto` |
| `PrescriptionService` / `ReportService` | → response DTOs |

Helper :

```java
PageResponses.putPageMapped(response, "users", page, userMapper::toResponse);
```

### Controllers (write = DTO)

- `UserController` : `@RequestPart UserRequestDto`
- `AppointmentController` : `@RequestBody AppointmentRequestDto`
- `BillController` : `BillRequestDto`
- `DepartmentController` / `MedicineController` : request DTOs

Overloads entity conservés en service pour tests unitaires internes.

---

## 3. Tests

```bash
mvn test
```

| Résultat |
|----------|
| **60 tests**, 0 fail, **BUILD SUCCESS** |
| Nouveau : `UserMapperTest` (password absent, summary, request→entity) |
| Existants : registration, IDOR, JWT, etc. verts |

---

## 4. Compatibilité frontend

- Champs métier conservés (name, email, role, department.departmentName…)
- Nested write encore accepté via `IdRef` + `resolveDoctorId()` etc.
- Password **jamais** renvoyé (même si FE a un champ local `password`)

---

## 5. Impact audit

| Indicateur | Avant | Après |
|------------|-------|-------|
| Entité = contrat API | Oui | **DTO + MapStruct** |
| Password dans JSON réponses | Possible (graphe / champs) | **Absent du DTO** |
| Couplage JPA↔API | Fort | **Atténué** |
| Item #13 | Ouvert | **Corrigé** |
| Global estimé | 77 | **79 / 100** |

---

## 6. Phrase soutenance (20 s)

> « L’API renvoyait les entités JPA, donc le schéma et les champs sensibles fuyaient. Nous avons introduit des DTOs MapStruct : les réponses utilisateur n’ont plus de password, les relations sont des résumés, et les écritures passent par des request DTOs compatibles avec le front. »

---

## 7. Suite

- DTOs restants (Manufacturer write, Diagnostics, Test create body)
- `@Valid` + `@ControllerAdvice` (item messages d’erreur)
- Projections JPA / LAZY (item #14 EAGER)
- OpenAPI springdoc annoté sur les DTO

---

*Compte rendu — Clinique Atlas Santé / HMS — 2026-07-12*
