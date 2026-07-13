# COMPTE-RENDU DE CORRECTION - RGPD / CNDP socle export

## Problème constaté

L'audit signalait une couverture RGPD/CNDP incomplète. Avant correction, l'application n'offrait pas de moyen simple pour le titulaire du compte de récupérer ses données personnelles.

## Correction appliquée

Un socle de droit d'accès a été ajouté:

- endpoint backend d'export des données personnelles du compte courant en JSON
- exposition dans l'écran de paramètres Angular via un bouton de téléchargement
- export limité aux données liées au compte authentifié
- texte d'interface ajouté en français et en anglais

## Fichiers modifiés

- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/service/PrivacyService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/controller/AuthRestController.java`
- `angularProject/src/app/shared/Settings/language-settings/language-settings.component.ts`
- `angularProject/src/app/shared/Settings/language-settings/language-settings.component.html`
- `angularProject/src/app/security/service/auth.service.ts`
- `angularProject/src/assets/i18n/en.json`
- `angularProject/src/assets/i18n/fr.json`
- `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md`

## Vérification

- `mvn -q -DskipTests compile`
- `npm run build -- --configuration development`

## Impact audit

- la ligne 35 de l'audit est passée en état partiel corrigé / socle livré
- le titulaire du compte dispose maintenant d'un export JSON de ses données personnelles

## Formulation soutenance

Le socle RGPD/CNDP a été amorcé avec un droit d'accès concret: le patient ou le membre du staff connecté peut exporter ses données personnelles depuis l'interface de paramètres, avec une réponse JSON générée côté backend.

## Suite éventuelle

- compléter ensuite les droits de rectification et de suppression selon le périmètre légal retenu
- ajouter une page d'information de confidentialité et de conservation des données
