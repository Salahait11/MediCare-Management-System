# Compte rendu — Correctif P2 : OpenAPI / Swagger exposé

|                |                            |
| -------------- | -------------------------- |
| **Date**       | 2026-07-13                 |
| **Projet**     | Clinique Atlas Santé — HMS |
| **Réf. audit** | Pas d’OpenAPI — Basse / P2 |
| **Statut**     | **Corrigé**                |

---

## 1. Problème

- L’API backend n’exposait pas de documentation OpenAPI exploitable
- Les partenaires et intégrateurs n’avaient ni schéma lisible ni UI Swagger
- Les endpoints du backend restaient documentés uniquement par le code source et l’audit

---

## 2. Solution

### Dépendance ajoutée

- `springdoc-openapi-starter-webmvc-ui`

### Exposition sécurité

Les routes suivantes sont désormais accessibles :

- `/v3/api-docs/**`
- `/swagger-ui/**`
- `/swagger-ui.html`

### Métadonnées OpenAPI

Un bean `OpenAPI` a été ajouté pour décrire :

- le titre de l’API
- la version
- une description projet
- les serveurs de déploiement local

### URL utiles

- JSON OpenAPI : `/v3/api-docs`
- UI Swagger : `/swagger-ui/index.html`

---

## 3. Fichiers principaux

| Zone          | Fichiers                                                                                 |
| ------------- | ---------------------------------------------------------------------------------------- |
| Dépendance    | `projectSpringBoot/pom.xml`                                                              |
| Sécurité      | `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/SecurityConfig.java` |
| Configuration | `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/config/OpenApiConfig.java`    |

---

## 4. Vérification

- Compilation backend : OK
- Les endpoints OpenAPI sont explicitement autorisés dans la sécurité
- Les métadonnées OpenAPI sont disponibles via le bean Spring

---

## 5. Impact audit

| Indicateur     | Avant    | Après                    |
| -------------- | -------- | ------------------------ |
| Docs API       | Absentes | **OpenAPI + Swagger UI** |
| Item #27       | Ouvert   | **Corrigé**              |
| DX partenaires | Faible   | **Améliorée**            |
| Global         | 90       | **90+ / 100**            |

---

## 6. Phrase soutenance (20 s)

> « L’API est maintenant documentée avec OpenAPI et Swagger UI. Les partenaires peuvent explorer les endpoints, les schémas JSON et les réponses sans lire le code. »

---

## 7. Suite

- Annoter les contrôleurs avec `@Operation` et `@ApiResponse` si une documentation plus riche est souhaitée
- Regrouper les tags par domaine métier
- Générer un export statique de la spec pour les partenaires

---

_Compte rendu — Clinique Atlas Santé / HMS — 2026-07-13_
