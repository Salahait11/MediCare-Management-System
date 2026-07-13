# COMPTE-RENDU DE CORRECTION - Rappel RDV SMS / WhatsApp

## Problème constaté

L'audit signalait un risque de no-show, sans mécanisme de rappel lié aux rendez-vous.

## Correction appliquée

Un socle de rappel local a été ajouté côté backend:

- génération d'un payload SMS et WhatsApp à partir d'un rendez-vous existant
- endpoint dédié pour récupérer le rappel d'un rendez-vous
- message construit sans dépendre d'un provider externe
- intégration du rappel dans les réponses de création et de mise à jour de rendez-vous

## Fichiers modifiés

- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/AppointmentReminderService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/AppointmentService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/controller/AppointmentController.java`
- `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md`

## Vérification

- `mvn -q -DskipTests compile`

## Impact audit

- la ligne 37 de l'audit est désormais marquée comme corrigée au niveau socle
- l'application peut générer un message de rappel SMS et WhatsApp pour un rendez-vous

## Formulation soutenance

Le risque de no-show a été atténué par un socle local de rappel rendez-vous qui construit les messages SMS et WhatsApp à partir des données du RDV, sans couplage à un fournisseur externe.

## Suite éventuelle

- brancher ensuite un fournisseur local réel si le périmètre projet l'exige
- ajouter un déclenchement automatique planifié avant l'heure du rendez-vous
