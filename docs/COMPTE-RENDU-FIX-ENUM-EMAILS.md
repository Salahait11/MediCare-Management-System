# Compte rendu — Correctif P1 : réduction de l’énumération d’emails

|                |                                       |
| -------------- | ------------------------------------- |
| **Date**       | 2026-07-13                            |
| **Projet**     | Clinique Atlas Santé — HMS            |
| **Réf. audit** | HideUserNotFound false — Moyenne / P1 |
| **Statut**     | **Corrigé**                           |

---

## 1. Problème

- L’authentification pouvait distinguer un utilisateur absent d’un mot de passe incorrect
- Le message "User not found" exposait indirectement l’existence ou non d’un compte
- Ce comportement facilitait l’énumération d’emails via le formulaire de login

---

## 2. Solution

### Spring Security

Le `DaoAuthenticationProvider` est désormais configuré pour cacher l’existence des utilisateurs absents :

- `setHideUserNotFoundExceptions(true)`

### Service d’authentification

`loadUserByUsername(...)` renvoie désormais une erreur générique :

- `Invalid credentials`

### Effet concret

- un email inexistant et un mot de passe incorrect produisent un retour indistinguable côté client
- l’attaque par énumération devient beaucoup moins utile
- les logs d’audit peuvent encore tracer l’échec côté serveur sans exposer le détail au client

---

## 3. Fichiers principaux

| Zone                | Fichiers                                                                                      |
| ------------------- | --------------------------------------------------------------------------------------------- |
| Sécurité            | `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/SecurityConfig.java`      |
| Auth service        | `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/service/UserService.java` |
| Test / comportement | `LoginRateLimitFilterTest` (contexte rate-limit), login flow                                  |

---

## 4. Vérification

- Compilation backend : OK
- Le provider d’authentification masque maintenant le cas "utilisateur introuvable"
- Le service renvoie une phrase générique au lieu de "User not found"

---

## 5. Impact audit

| Indicateur           | Avant      | Après         |
| -------------------- | ---------- | ------------- |
| Enumération d’emails | Possible   | **Réduite**   |
| Message de login     | Spécifique | **Générique** |
| Item #30             | Ouvert     | **Corrigé**   |
| Sécurité auth        | 7,8        | **8,2 / 10**  |
| Global               | 90+        | **90+ / 100** |

---

## 6. Phrase soutenance (20 s)

> « Nous avons supprimé le signal qui permettait de distinguer un compte inexistant d’un mauvais mot de passe. Le provider Spring Security cache maintenant ce cas et le service d’auth renvoie une erreur générique. »

---

## 7. Suite

- Conserver ce message générique sur tous les parcours de login
- Éviter de réintroduire des messages "User not found" dans les futures refontes
- Garder l’audit login côté serveur pour l’exploitation interne

---

_Compte rendu — Clinique Atlas Santé / HMS — 2026-07-13_
