# Compte rendu — Correctif P0 : inscription publique & escalade de privilèges

| | |
|--|--|
| **Date** | 2026-07-12 |
| **Projet** | Clinique Atlas Santé — HMS (Angular + Spring Boot + MySQL) |
| **Réf. audit** | `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` — problème #1 (Critique / P0) |
| **Statut** | **Corrigé et testé** |
| **Gravité initiale** | Critique — prise de contrôle (création `ADMIN` sans authentification) |

---

## 1. Contexte

L’audit de sécurité avait identifié une faille d’**escalade de privilèges** :

- L’endpoint public `POST /api/user/saveUser` était ouvert (`permitAll`).
- Le serveur enregistrait l’utilisateur **tel que fourni par le client**, y compris le champ `role`.
- Un attaquant pouvait donc envoyer `role: "ADMIN"` (ou `DOCTOR`, etc.) et obtenir un compte staff sans JWT.

**Preuve avant correctif :** `UserService.save()` appelait `userRepository.save(user)` sans forcer `Role.PATIENT`.

---

## 2. Objectif du correctif

1. L’inscription publique ne peut créer **que** des comptes **PATIENT**.
2. La création de comptes staff (ADMIN, DOCTOR, NURSE, …) passe par un **endpoint admin** protégé.
3. Empêcher l’escalade de rôle via **mise à jour** de profil (non-admin).
4. Documenter le correctif et prouver par **tests unitaires**.

---

## 3. Modifications réalisées

### 3.1 Backend — `UserService.java`

| Méthode | Rôle |
|---------|------|
| `registerPatient(user, avatar)` | Force `Role.PATIENT`, nettoie les champs staff (diplômes médecin/infirmier, département), hash du mot de passe |
| `createByAdmin(user, avatar)` | Conserve le rôle demandé ; **exige** un rôle non null |
| `save(...)` | Alias déprécié → délègue à `registerPatient` (compatibilité) |
| `update(...)` | Si l’utilisateur connecté n’est **pas** ADMIN, le rôle existant est **conservé** (pas d’auto-promotion) |

Injection de `PasswordEncoder` (bean partagé) au lieu de `new BCryptPasswordEncoder()` à chaque appel.

### 3.2 Backend — `UserController.java`

| Endpoint | Auth | Comportement |
|----------|------|----------------|
| `POST /api/user/saveUser` | **Public** | → `registerPatient` (PATIENT forcé) |
| `POST /api/user/createByAdmin` | **ADMIN only** | → `createByAdmin` (rôle libre légitime) |
| `PUT /api/user/updateUser` | Authentifié | Rôle non modifiable hors ADMIN |

### 3.3 Backend — `SecurityConfig.java`

```text
POST /api/user/saveUser        → permitAll
POST /api/user/createByAdmin   → hasRole(ADMIN)
DELETE /api/user/**            → hasRole(ADMIN)
```

### 3.4 Backend — `PasswordConfig.java` (nouveau)

Bean `PasswordEncoder` isolé pour éviter une dépendance circulaire `SecurityConfig` ↔ `UserService`.

### 3.5 Frontend — `user.service.ts`

- L’admin (formulaire utilisateurs) appelle désormais **`POST /api/user/createByAdmin`** (avec JWT).
- L’inscription publique (`register.component.ts`) continue d’utiliser **`/api/user/saveUser`** (sans auth) — le serveur ignore tout rôle client.

### 3.6 Tests — `UserRegistrationSecurityTest.java`

| Test | Vérifie |
|------|---------|
| `registerPatient_ignoresClientAdminRole` | Payload `role=ADMIN` → sauvé en `PATIENT` ; champs staff null |
| `save_alias_alsoForcesPatient` | Ancien chemin `save()` aussi forcé PATIENT |
| `createByAdmin_preservesRequestedRole` | Admin peut créer un `DOCTOR` |
| `createByAdmin_requiresRole` | Sans rôle → erreur, pas de `save` |

**Résultat Maven :** `Tests run: 4, Failures: 0, Errors: 0` — **BUILD SUCCESS**.

```bash
cd projectSpringBoot
mvn -Dtest=UserRegistrationSecurityTest test
```

---

## 4. Scénarios de validation manuelle

### 4.1 Attaque bloquée (inscription publique)

```http
POST /api/user/saveUser
Content-Type: multipart/form-data
# part "user" JSON :
{
  "name": "Attaquant",
  "email": "hack@evil.ma",
  "password": "Secret1!",
  "role": "ADMIN"
}
```

**Attendu :** compte créé avec `role = PATIENT` uniquement.

### 4.2 Admin légitime

```http
POST /api/user/createByAdmin
Authorization: Bearer <JWT_ADMIN>
# part user avec "role": "DOCTOR"
```

**Attendu :** 200 + utilisateur DOCTOR.

### 4.3 Non-admin sur createByAdmin

```http
POST /api/user/createByAdmin
Authorization: Bearer <JWT_PATIENT>
```

**Attendu :** 403 Forbidden.

---

## 5. Fichiers touchés

| Fichier | Action |
|---------|--------|
| `projectSpringBoot/.../UserService.java` | Réécriture sécurisée |
| `projectSpringBoot/.../UserController.java` | 2 endpoints distincts |
| `projectSpringBoot/.../SecurityConfig.java` | Règle `createByAdmin` + injection encoder |
| `projectSpringBoot/.../PasswordConfig.java` | **Nouveau** |
| `projectSpringBoot/pom.xml` | `spring-boot-starter-test` |
| `projectSpringBoot/src/test/.../UserRegistrationSecurityTest.java` | **Nouveau** |
| `angularProject/src/app/user/user.service.ts` | URL admin |
| `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md` | Mise à jour scores / statut P0 #1 |
| `docs/COMPTE-RENDU-FIX-INSCRIPTION-ROLE.md` | **Ce document** |

---

## 6. Impact sur les notes d’audit (rappel)

| Indicateur | Avant | Après |
|------------|-------|-------|
| Sécurité (section 19) | 4,0 / 10 | **5,0 / 10** |
| Score global | 52 / 100 | **55 / 100** |
| Production | 3,5 / 10 | **4,0 / 10** |
| Problème tableau #1 | Critique ouvert | **Corrigé** |

---

## 7. Limites restantes (hors scope de ce correctif)

Toujours à traiter (P0 / P1 audit) :

- Upload d’images non filtré (MIME / taille)
- Secrets JWT / demo par défaut
- `ddl-auto=update` sans migrations
- IDOR partiel sur certaines listes (RDV)
- JWT en `localStorage`
- CI/CD et couverture de tests plus large

---

## 8. Message pour la soutenance (30 s)

> « Nous avions une faille critique d’escalade de privilèges sur l’inscription publique : le client pouvait choisir le rôle. Nous l’avons corrigée en forçant le rôle PATIENT côté serveur, en réservant la création multi-rôles à un endpoint ADMIN authentifié, en bloquant le changement de rôle à la mise à jour pour les non-admins, et en ajoutant des tests unitaires qui prouvent qu’un payload `role=ADMIN` ne crée plus qu’un patient. »

---

## 9. Conclusion

| Critère | Statut |
|---------|--------|
| Faille d’inscription publique | **Fermée** |
| Endpoint admin staff | **En place** |
| Protection update rôle | **En place** |
| Tests automatisés ciblés | **4/4 OK** |
| Rapport d’audit | **Mis à jour** |

**Prochaine action recommandée :** ~~sécuriser l’upload~~ **Fait** — voir `docs/COMPTE-RENDU-FIX-UPLOAD-IMAGES.md`. Suivant : secrets JWT/demo non-default.

---

*Compte rendu technique — Clinique Atlas Santé / HMS — 2026-07-12*
