# COMPTE-RENDU DE CORRECTION - MFA / TOTP

## Problème constaté

L'application ne proposait pas de second facteur pour les comptes staff. Le risque relevé dans l'audit était l'absence de MFA sur les comptes à privilèges, ce qui augmente l'impact d'un vol de mot de passe.

## Correction appliquée

Un socle TOTP a été ajouté:

- ajout d'un secret MFA et d'un flag d'activation dans la table `users`
- ajout d'un service TOTP côté backend pour générer et vérifier les codes
- le login accepte désormais un `totpCode` optionnel dans le body JSON
- des endpoints existent pour préparer, confirmer et désactiver le MFA sur les comptes staff
- le formulaire de connexion Angular expose aussi un champ TOTP facultatif

## Fichiers modifiés

- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/entity/User.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/service/TotpService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/service/AuthService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/controller/AuthRestController.java`
- `projectSpringBoot/src/main/resources/db/migration/V7__mfa_totp.sql`
- `angularProject/src/app/Login-Page/login/login.component.ts`
- `angularProject/src/app/Login-Page/login/login.component.html`
- `angularProject/src/app/security/service/auth.service.ts`
- `angularProject/src/app/user/user.model.ts`
- `angularProject/src/assets/i18n/en.json`
- `angularProject/src/assets/i18n/fr.json`
- `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md`

## Vérification

- `mvn -q -DskipTests compile`
- `npm run build -- --configuration development`
- contrôle ciblé des erreurs d'accessibilité sur le login: aucun problème restant

## Impact audit

- la ligne 34 de l'audit est désormais marquée comme corrigée
- le risque MFA absent est réduit par un second facteur TOTP pour les comptes staff

## Formulation soutenance

L'authentification a été durcie par l'ajout d'un second facteur TOTP pour les comptes staff, avec stockage d'un secret dédié, validation des codes à l'ouverture de session et endpoints de configuration pour l'activation du MFA.

## Suite éventuelle

- ajouter une page dédiée de configuration MFA pour les staff si vous voulez une UX d'activation plus guidée
- brancher la génération QR code si vous souhaitez faciliter l'enrôlement dans une application d'authentification
