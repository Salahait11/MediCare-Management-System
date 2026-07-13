# COMPTE-RENDU DE CORRECTION - Login JSON body only

## Problème constaté

La connexion utilisait encore des paramètres de requête (`email`, `password`) sur `/api/auth/login`. Cela exposait potentiellement le mot de passe dans l'historique navigateur, les logs proxy, ou les traces de requêtes.

## Correction appliquée

Le contrat de login a été converti en body JSON:

- côté backend, le endpoint `/api/auth/login` lit désormais un `LoginRequestDto` via `@RequestBody`
- côté Angular, le service d'authentification envoie `{ email, password }` dans le corps de la requête
- la gestion des cookies JWT et la réponse applicative restent inchangées

## Fichiers modifiés

- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/controller/AuthRestController.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/dto/LoginRequestDto.java`
- `angularProject/src/app/security/service/auth.service.ts`
- `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md`

## Vérification

- `mvn -q -DskipTests compile` sur le backend
- `npm run build -- --configuration development` sur le frontend Angular

## Impact audit

- La ligne 31 de l'audit est désormais marquée comme corrigée.
- Le mot de passe ne transite plus via les paramètres d'URL pour l'authentification.

## Formulation soutenance

La connexion a été durcie en supprimant les identifiants des paramètres d'URL et en imposant un body JSON typé pour la requête d'authentification.

## Suite éventuelle

- Harmoniser les autres endpoints sensibles s'ils utilisent encore des paramètres de requête pour des données confidentielles.
