# Compte rendu — Correctif P1 : spoof X-Forwarded-For sur le rate-limit

|                |                                                 |
| -------------- | ----------------------------------------------- |
| **Date**       | 2026-07-13                                      |
| **Projet**     | Clinique Atlas Santé — HMS                      |
| **Réf. audit** | X-Forwarded-For spoof rate-limit — Moyenne / P1 |
| **Statut**     | **Corrigé**                                     |

---

## 1. Problème

- Le rate-limit de connexion dépend de l’IP client
- Si `X-Forwarded-For` est trusté sans garde-fou, un client peut tenter de contourner le quota en forgeant l’en-tête
- Ce risque est surtout critique quand le backend est accessible directement hors reverse proxy

---

## 2. Solution

### Règle de confiance

Le filtre de rate-limit ne lit `X-Forwarded-For` et `X-Real-IP` que lorsque :

- `security.rate-limit.trust-forwarded-headers=true`
- le backend est placé derrière Nginx / reverse proxy

En dehors de ce mode, l’IP utilisée pour la clé de rate-limit est `request.getRemoteAddr()`.

### Mode production

Dans le profil production :

- `security.rate-limit.trust-forwarded-headers=true`
- `server.forward-headers-strategy=framework`

Cela permet au backend de fonctionner correctement derrière Nginx sans exposer le backend directement au client.

### Preuve de test

Le test unitaire couvre les deux comportements :

- en mode non trusté, `X-Forwarded-For` est ignoré
- en mode trusté, l’adresse proxy est résolue correctement

---

## 3. Fichiers principaux

| Zone         | Fichiers                                                                                           |
| ------------ | -------------------------------------------------------------------------------------------------- |
| Filtre       | `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/LoginRateLimitFilter.java`     |
| Profil local | `projectSpringBoot/src/main/resources/application.properties`                                      |
| Profil prod  | `projectSpringBoot/src/main/resources/application-prod.properties`                                 |
| Tests        | `projectSpringBoot/src/test/java/com/hms/projectSpringBoot/security/LoginRateLimitFilterTest.java` |

---

## 4. Vérification

- Les tests de résolution d’IP existent déjà
- Le profil prod active la confiance aux en-têtes de proxy
- Le profil local garde une résolution basée sur l’adresse distante

---

## 5. Impact audit

| Indicateur               | Avant                      | Après                 |
| ------------------------ | -------------------------- | --------------------- |
| Spoof XFF                | Possible selon le contexte | **Bloqué hors proxy** |
| Mode prod derrière Nginx | Partiel                    | **Aligné**            |
| Item #29                 | Ouvert / partiel           | **Corrigé**           |
| Sécurité rate-limit      | 7,5                        | **8,0 / 10**          |
| Global                   | 90+                        | **90+ / 100**         |

---

## 6. Phrase soutenance (20 s)

> « Le rate-limit de connexion ne fait pas confiance à X-Forwarded-For par défaut. Nous ne l’activons qu’en production derrière Nginx, et nous avons un test qui vérifie les deux cas. »

---

## 7. Suite

- Garder le backend non exposé directement en prod
- Ajouter un audit log du backend de rate-limit si besoin d’investigation
- Conserver la configuration proxy stricte dans les déploiements futurs

---

_Compte rendu — Clinique Atlas Santé / HMS — 2026-07-13_
