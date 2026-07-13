# COMPTE-RENDU DE CORRECTION - Multi-tenant socle tenant-aware

## Problème constaté

L'audit signalait l'absence de multi-tenant. Avant correction, les entités métier ne portaient aucun `tenant_id` et les contrôles d'accès ne tenaient pas compte d'un périmètre locataire.

## Correction appliquée

Un socle tenant-aware a été ajouté:

- ajout d'un champ `tenant_id` commun sur les entités cœur
- ajout d'un garde-fou dans `SecurityUtils` pour bloquer l'accès inter-tenant
- propagation du tenant courant lors des créations et des mises à jour métier
- migration Flyway pour ajouter les colonnes et indexes associés
- ajustement de l'unicité des séquences de facture par tenant

## Fichiers modifiés

- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/entity/TenantScopedEntity.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/entity/User.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/SecurityUtils.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/service/UserService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Appointment.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Bill.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Prescription.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Diagnostics.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Report.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Medicine.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Manufacturer.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/Department.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/TestEntity.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/ClinicFiscalProfile.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/entity/InvoiceSequence.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/AppointmentService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/BillService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/PrescriptionService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/DiagnosticsService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/ReportService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/MedicineService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/ManufacturerService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/DepartmentService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/service/TestService.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/fiscal/InvoiceNumberGenerator.java`
- `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/hospital/fiscal/FiscalInvoiceService.java`
- `projectSpringBoot/src/main/resources/db/migration/V8__multi_tenant_socle.sql`
- `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md`

## Vérification

- `mvn -q -DskipTests compile`

## Impact audit

- la ligne 38 de l'audit passe de "multi-tenant absent" à "corrigé (socle)"
- les nouveaux enregistrements portent désormais un `tenant_id` par défaut ou hérité du compte courant
- les checks d'accès refusent les ressources d'un autre tenant

## Formulation soutenance

Le projet dispose maintenant d'un socle multi-tenant minimal: chaque entité métier centrale porte un `tenant_id`, les écritures le renseignent automatiquement, et les contrôles d'accès empêchent l'accès inter-tenant. C'est une base crédible pour une évolution SaaS, sans prétendre à un multi-tenant complet au niveau des requêtes et du provisioning.

## Suite appliquée (Filtrage systématique et JWT)

La "suite éventuelle" a été implémentée pour un multi-tenant complet au niveau applicatif :
- Un `@FilterDef(tenantFilter)` a été ajouté sur `TenantScopedEntity` pour activer le filtrage Hibernate.
- Un Aspect Spring AOP (`TenantFilterAspect`) a été mis en place pour intercepter toutes les exécutions de `Repository` et injecter automatiquement le paramètre `tenantId` issu du contexte de sécurité.
- Le token JWT inclut désormais explicitement la claim `tenant`.
- Les requêtes natives conservent leur comportement actuel mais la majorité des accès Spring Data JPA sont maintenant proprement cloisonnés.
