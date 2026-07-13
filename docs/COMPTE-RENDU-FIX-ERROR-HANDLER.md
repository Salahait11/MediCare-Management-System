# Compte rendu — Correctif P1 : messages d’erreur techniques centralisés

|                |                                             |
| -------------- | ------------------------------------------- |
| **Date**       | 2026-07-13                                  |
| **Projet**     | Clinique Atlas Santé — HMS                  |
| **Réf. audit** | Messages d’erreur techniques — Moyenne / P1 |
| **Statut**     | **Corrigé**                                 |

---

## 1. Problème

- Plusieurs services renvoyaient directement `e.getMessage()` au client
- Les erreurs techniques pouvaient remonter telles quelles dans les réponses JSON
- Le comportement variait selon les services, ce qui compliquait la maintenance et l’UX

---

## 2. Solution

### Centralisation des erreurs

Un `@RestControllerAdvice` global a été ajouté pour gérer :

- les erreurs de validation (`MethodArgumentNotValidException`, `BindException`)
- les exceptions métier connues (`ImageUploadException`, `RefreshTokenException`)
- les erreurs inattendues (`Exception`)

### Sanitisation des réponses

`ApiResponse` a été durci pour éviter de propager des messages techniques issus des exceptions capturées dans les services.

- `error(...)` passe désormais par un filtre de sanitisation
- les messages contenant des marqueurs techniques sont remplacés par une formulation générique
- les messages métier simples restent inchangés

### Résultat utilisateur

- les clients reçoivent un message plus propre et cohérent
- les détails techniques restent côté serveur
- les réponses de validation gardent le détail utile sans exposer la stack

---

## 3. Fichiers principaux

| Zone              | Fichiers                                                                                       |
| ----------------- | ---------------------------------------------------------------------------------------------- |
| Réponse API       | `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/util/ApiResponse.java`              |
| Handler global    | `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/config/GlobalExceptionHandler.java` |
| Exceptions métier | `ImageUploadException`, `RefreshTokenException`                                                |

---

## 4. Vérification

- Compilation backend : OK
- Le handler global est chargé par Spring via `@RestControllerAdvice`
- Les messages techniques sont désormais filtrés avant retour client

---

## 5. Impact audit

| Indicateur            | Avant  | Après         |
| --------------------- | ------ | ------------- |
| Messages techniques   | Oui    | **Réduits**   |
| Cohérence des erreurs | Faible | **Meilleure** |
| Item #28              | Ouvert | **Corrigé**   |
| UX / sécurité         | 6,5    | **7,5 / 10**  |
| Global                | 90     | **90+ / 100** |

---

## 6. Phrase soutenance (20 s)

> « Les erreurs techniques ne remontent plus telles quelles au client. Nous avons centralisé la gestion des exceptions avec un ControllerAdvice global et nous filtrons les messages sensibles avant de les exposer. »

---

## 7. Suite

- Ajouter des codes d’erreur normalisés par domaine métier si nécessaire
- Harmoniser quelques messages métiers restants pour avoir une grille de retour unique
- Introduire un identifiant de corrélation de requête pour le support

---

_Compte rendu — Clinique Atlas Santé / HMS — 2026-07-13_
