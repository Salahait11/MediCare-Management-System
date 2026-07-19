# Guide de génération des images — Rapport PFE MediCare

Ce guide contient **toutes les images** nécessaires au rapport, classées par type.
Chaque image doit être placée dans `Rapport-PFE/images/` avec le nom exact indiqué.

---

## PARTIE A — Images à générer par IA (9 images)

Utilise **ChatGPT (DALL-E)**, **Midjourney**, ou **Leonardo.ai**.
Copie-colle le prompt tel quel. Les images doivent être en **1492×1054 pixels** minimum.

---

### Figure 1.1 — Diagramme des rôles et interactions

**Chapitre** : 1 — Introduction générale (section 1.1)

**Nom du fichier** : `fig-1-1-roles-interactions.png`

**Prompt à copier-coller** :

```
Professional organizational chart showing hospital staff interactions. Center: Patient. Surrounding: Doctor, Nurse, Receptionist, Pharmacist, Lab Technician, Administrator. Arrows showing communication flows between staff members. Teal (#0D5C63) color scheme, white background, clean modern infographic style, no text labels needed. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : Un organigramme avec le Patient au centre, entouré de 6 rôles (Médecin, Infirmier, Réceptionniste, Pharmacien, Technicien labo, Administrateur) avec des flèches montrant les interactions.

---

### Figure 1.2 — Flux du parcours patient actuel

**Chapitre** : 2 — Analyse (section 2.1.3)

**Nom du fichier** : `fig-1-2-parcours-patient-actuel.png`

**Prompt à copier-coller** :

```
Professional horizontal flowchart showing 8-step patient journey in a hospital. Steps from left to right: Accueil → Inscription → Rendez-vous → Consultation → Prescription → Pharmacie → Laboratoire → Facturation. Teal (#0D5C63) color scheme, rounded rectangles with arrows connecting each step, white background, clean modern style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : Un flux séquentiel de 8 étapes du parcours patient, de l'accueil à la facturation, avec des rectangles arrondis reliés par des flèches.

---

### Figure 2.1 — Structure hiérarchique du système de santé marocain

**Chapitre** : 2 — Analyse (section 2.1.1)

**Nom du fichier** : `fig-2-1-structure-sante-maroc.png`

**Prompt à copier-coller** :

```
Professional hierarchical organizational chart of Morocco's healthcare system. Top level: Ministère de la Santé. Three branches below: CHU (9 establishments - teaching, research, tertiary care), CHR/CHE (~80 establishments - regional, secondary care), Cliniques Privées (~1200 establishments - ambulatory, surgical, strong growth). Teal (#0D5C63) and blue (#1E40AF) color scheme, white background, modern infographic style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : Un arbre hiérarchique avec le Ministère de la Santé au sommet, et trois branches (CHU, CHR/CHE, Cliniques privées) avec le nombre d'établissements.

---

### Figure 2.3 — Architecture multi-composants de Bahmni

**Chapitre** : 2 — Analyse (section 2.2.1)

**Nom du fichier** : `fig-2-3-architecture-bahmni.png`

**Prompt à copier-coller** :

```
Technical architecture diagram of Bahmni hospital information system. Center box: Bahmni. Four surrounding boxes connected with bidirectional arrows: OpenMRS (clinical data), Odoo (billing and inventory), OpenELIS (laboratory), DCM4CHEE (PACS imaging). Arrow labels: API REST, HL7 FHIR, XML-RPC, DICOM. Teal (#0D5C63) and green (#065F46) color scheme, white background, clean technical diagram style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : Un diagramme technique avec Bahmni au centre et 4 composants (OpenMRS, Odoo, OpenELIS, DCM4CHEE) reliés par des flèches bidirectionnelles.

---

### Figure 3.1 — Architecture logicielle multicouche de MediCare

**Chapitre** : 3 — Conception (section 3.1)

**Nom du fichier** : `fig-3-1-architecture-multicouche.png`

**Prompt à copier-coller** :

```
Professional layered architecture diagram for hospital management system. 4 horizontal layers stacked vertically: Presentation Layer (Angular 18 + PrimeNG), Business Logic Layer (Spring Boot 3.3 + Spring Security), Data Access Layer (JPA/Hibernate + Flyway), Database Layer (MySQL 8.0). Side arrows showing REST API communication between Presentation and Business Logic. Teal (#0D5C63) color scheme, white background, modern technical diagram style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : 4 couches horizontales empilées (Présentation, Logique métier, Accès aux données, Base de données) avec des technologies annotées et des flèches latérales pour les API REST.

---

### Figure 3.3 — Diagramme de séquence — Authentification JWT

**Chapitre** : 3 — Conception (section 3.4.1)

**Nom du fichier** : `fig-3-3-sequence-jwt.png`

**Prompt à copier-coller** :

```
Professional UML sequence diagram showing JWT authentication flow. Two vertical lifelines: Client (browser) and Server. Messages flowing down: 1. Client sends POST /api/auth/login with email+password, 2. Server validates credentials, 3. Server returns JWT access token + refresh token in HttpOnly cookies, 4. Client sends subsequent request with cookie, 5. Server JwtFilter validates token, 6. If expired, refresh token used to get new token. Teal (#0D5C63) color scheme, white background, clean UML style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : Un diagramme de séquence UML avec le Client et le Serveur, montrant les 6 étapes du flux d'authentification JWT.

---

### Figure 4.1 — Structure du projet Angular

**Chapitre** : 4 — Réalisation (section 4.3.1)

**Nom du fichier** : `fig-4-1-structure-angular.png`

**Prompt à copier-coller** :

```
Professional directory tree diagram of Angular project structure. Show: angularProject/src/app/ with folders: core/ (guards/, interceptors/, services/), shared/ (components/, pipes/), features/ (auth/, admin/, patients/, appointments/, encounters/, prescriptions/, pharmacy/, laboratory/, billing/, dashboard/), layouts/, models/. Teal (#0D5C63) color scheme, white background, clean technical diagram style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : Un arborescence de dossiers du projet Angular avec les modules principaux (core, shared, features, layouts, models) et les sous-dossiers.

---

### Figure 4.2 — Structure du projet Spring Boot

**Chapitre** : 4 — Réalisation (section 4.4.1)

**Nom du fichier** : `fig-4-2-structure-springboot.png`

**Prompt à copier-coller** :

```
Professional directory tree diagram of Spring Boot project structure. Show: backendSpring/src/main/java/com/hms/ with folders: config/, controller/, dto/ (request/, response/, mapper/), entity/ (security/, hospital/), repository/, service/, security/, exception/, util/, migration/. Also show: src/main/resources/ with application.properties, application-dev.properties, application-prod.properties. Teal (#0D5C63) color scheme, white background, clean technical diagram style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : Un arborescence de dossiers du projet Spring Boot avec les packages principaux (config, controller, dto, entity, repository, service, security, etc.).

---

### Figure 4.3 — Architecture Docker Compose (7 services)

**Chapitre** : 4 — Réalisation (section 4.5.1)

**Nom du fichier** : `fig-4-3-architecture-docker.png`

**Prompt à copier-coller** :

```
Professional Docker architecture diagram for hospital management system. 7 containers connected on a network called hms-network: MySQL (port 3307), Backend/Spring Boot (port 8080), Frontend/Nginx (port 4200), Redis (port 6379), Prometheus (port 9090), Grafana (port 3000), DB-Backup. Show volumes for MySQL data, backend images, Redis data, Prometheus data, Grafana data. Teal (#0D5C63) color scheme, white background, clean technical diagram style. 1492x1054 pixels.
```

**Ce que l'image doit montrer** : 7 conteneurs Docker reliés sur un réseau, avec les ports, volumes et healthchecks annotés.

---

## PARTIE B — Diagrammes PlantUML (2 diagrammes)

Génère ces diagrammes sur **https://www.plantuml.com/plantuml/uml/** :
1. Colle le code dans l'éditeur
2. Clique "Submit"
3. Clique droit sur l'image → "Enregistrer sous"
4. Place le fichier dans `Rapport-PFE/images/`

---

### Figure 2.5 — Diagramme de cas d'utilisation

**Chapitre** : 2 — Analyse (section 2.5.1)

**Nom du fichier** : `fig-2-5-cas-utilisation.png`

**Code PlantUML** :

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam actorStyle awesome
skinparam usecase {
  BackgroundColor #F0F8FF
  BorderColor #0D5C63
  ArrowColor #0D5C63
}
skinparam rectangle {
  BackgroundColor #E8F5E9
  BorderColor #0D5C63
}

rectangle "Système MediCare" as system {
  usecase "S'authentifier" as UC01
  usecase "Gérer les\nutilisateurs" as UC02
  usecase "Prendre un\nrendez-vous" as UC03
  usecase "Consulter\nun patient" as UC04
  usecase "Créer une\nprescription" as UC05
  usecase "Vérifier une\nprescription" as UC06
  usecase "Enregistrer les\nsignes vitaux" as UC07
  usecase "Enregistrer un\nrésultat d'analyse" as UC08
  usecase "Émettre\nune facture" as UC09
  usecase "Consulter le\ntableau de bord" as UC10
}

actor "Administrateur" as Admin
actor "Médecin" as Medecin
actor "Infirmier(ère)" as Infirmier
actor "Patient" as Patient
actor "Réceptionniste" as Receptionniste
actor "Pharmacien" as Pharmacien
actor "Technicien\nde laboratoire" as Labo

Admin --> UC01
Admin --> UC02
Admin --> UC03
Admin --> UC04
Admin --> UC05
Admin --> UC06
Admin --> UC07
Admin --> UC08
Admin --> UC09
Admin --> UC10

Medecin --> UC01
Medecin --> UC03
Medecin --> UC04
Medecin --> UC05
Medecin --> UC10

Infirmier --> UC01
Infirmier --> UC03
Infirmier --> UC07
Infirmier --> UC10

Patient --> UC01
Patient --> UC03
Patient --> UC10

Receptionniste --> UC01
Receptionniste --> UC03
Receptionniste --> UC09
Receptionniste --> UC10

Pharmacien --> UC01
Pharmacien --> UC06
Pharmacien --> UC10

Labo --> UC01
Labo --> UC08
Labo --> UC10

@enduml
```

---

### Figure 3.2 — Diagramme de classes

**Chapitre** : 3 — Conception (section 3.2.2)

**Nom du fichier** : `fig-3-2-diagramme-classes.png`

**Code PlantUML** :

```plantuml
@startuml
skinparam classAttributeIconSize 0
skinparam class {
  BackgroundColor #F0F8FF
  BorderColor #0D5C63
  ArrowColor #0D5C63
}

class User {
  - id: Long
  - email: String
  - password: String
  - firstName: String
  - lastName: String
  - role: Role
  - enabled: Boolean
  - mfaEnabled: Boolean
  - totpSecret: String
}

class Patient {
  - id: Long
  - cin: String
  - amoNumber: String
  - dateOfBirth: LocalDate
  - gender: Gender
  - phone: String
  - address: String
  - allergies: String
  - bloodType: String
}

class Doctor {
  - id: Long
  - licenseNumber: String
  - specialty: String
  - department: Department
}

class Appointment {
  - id: Long
  - patient: Patient
  - doctor: Doctor
  - appointmentDate: LocalDateTime
  - status: AppointmentStatus
  - priority: Priority
  - reason: String
}

class Encounter {
  - id: Long
  - patient: Patient
  - doctor: Doctor
  - encounterDate: LocalDateTime
  - type: EncounterType
  - chiefComplaint: String
  - notes: String
  - diagnosis: String
}

class Prescription {
  - id: Long
  - encounter: Encounter
  - prescriptionDate: LocalDate
  - notes: String
  - status: PrescriptionStatus
}

class PrescriptionItem {
  - id: Long
  - prescription: Prescription
  - medication: Medication
  - dosage: String
  - frequency: String
  - duration: String
  - instructions: String
}

class Medication {
  - id: Long
  - name: String
  - dci: String
  - form: String
  - dosage: String
  - manufacturer: Manufacturer
}

class VitalSign {
  - id: Long
  - patient: Patient
  - nurse: Nurse
  - recordedAt: LocalDateTime
  - temperature: Double
  - bloodPressureSystolic: Integer
  - bloodPressureDiastolic: Integer
  - heartRate: Integer
  - oxygenSaturation: Double
  - weight: Double
  - height: Double
  - bloodGlucose: Double
}

class LabResult {
  - id: Long
  - patient: Patient
  - test: LaboratoryTest
  - resultDate: LocalDateTime
  - resultValue: String
  - unit: String
  - referenceRange: String
  - isAbnormal: Boolean
  - status: LabStatus
}

class Invoice {
  - id: Long
  - patient: Patient
  - invoiceNumber: String
  - invoiceDate: LocalDate
  - subtotalHT: BigDecimal
  - tvaRate: BigDecimal
  - tvaAmount: BigDecimal
  - totalTTC: BigDecimal
  - status: InvoiceStatus
  - paymentMethod: PaymentMethod
}

class Department {
  - id: Long
  - name: String
  - description: String
}

class Manufacturer {
  - id: Long
  - name: String
  - country: String
  - phone: String
  - email: String
}

User <|-- Patient
User <|-- Doctor
User <|-- Nurse
User <|-- Pharmacist
User <|-- LabTechnician
User <|-- Receptionist

Patient "1" -- "0..*" Encounter
Patient "1" -- "0..*" Appointment
Patient "1" -- "0..*" Invoice
Patient "1" -- "0..*" VitalSign
Patient "1" -- "0..*" LabResult

Doctor "1" -- "0..*" Appointment
Doctor "1" -- "0..*" Encounter

Appointment --> Patient
Appointment --> Doctor

Encounter --> Doctor
Encounter "1" -- "0..*" Prescription

Prescription "1" -- "1..*" PrescriptionItem
PrescriptionItem --> Medication

Medication --> Manufacturer
Medication "1" -- "0..*" MedicationBatch

VitalSign --> Patient
VitalSign --> Nurse

LabResult --> Patient
LabResult --> LaboratoryTest

Invoice --> Patient
Invoice "1" -- "1..*" InvoiceItem

Department "1" -- "0..*" Doctor

@enduml
```

---

## PARTIE C — Captures d'écran de l'application (11 captures)

Lance l'application avec `docker-compose up` puis connecte-toi et navigue pour capturer chaque écran.

---

### Capture 1 — Page de connexion

**Nom du fichier** : `capture-01-login.png`

**Page** : `http://localhost:4200/auth/login`

**Ce qu'il faut capturer** :
- Le formulaire de connexion avec les champs email et mot de passe
- Le bouton "Se connecter"
- Le lien "Mot de passe oublié"
- Le logo MediCare

---

### Capture 2 — Dashboard administrateur

**Nom du fichier** : `capture-02-dashboard-admin.png`

**Page** : `http://localhost:4200/dashboard` (connecté en tant qu'admin)

**Ce qu'il faut capturer** :
- Vue globale avec KPI (nombre total de patients, RDV du jour, revenus)
- Graphiques ou cartes de statistiques
- Alertes système si présentes
- Navigation sidebar visible

---

### Capture 3 — Dashboard médecin

**Nom du fichier** : `capture-03-dashboard-medecin.png`

**Page** : `http://localhost:4200/dashboard` (connecté en tant que médecin)

**Ce qu'il faut capturer** :
- Patients du jour
- Rendez-vous à venir
- Prescriptions en attente
- Résultats labo récents

---

### Capture 4 — Liste des patients

**Nom du fichier** : `capture-04-liste-patients.png`

**Page** : `http://localhost:4200/patients`

**Ce qu'il faut capturer** :
- Tableau de la liste des patients
- Barre de recherche
- Filtres si disponibles
- Bouton "Ajouter un patient"

---

### Capture 5 — Formulaire patient

**Nom du fichier** : `capture-05-formulaire-patient.png`

**Page** : `http://localhost:4200/patients/new` ou page de modification

**Ce qu'il faut capturer** :
- Champs : nom, prénom, CIN, numéro AMO, date de naissance, téléphone, adresse
- Sélection du genre
- Champs allergies et groupe sanguin
- Boutons Enregistrer / Annuler

---

### Capture 6 — Prise de rendez-vous (assistant 4 étapes)

**Nom du fichier** : `capture-06-prise-rdv.png`

**Page** : `http://localhost:4200/appointments/new`

**Ce qu'il faut capturer** :
- L'assistant de réservation en 4 étapes visible (barre de progression)
- Étape 1 : Sélection du département
- Si possible, montrer l'étape 2 (sélection du médecin)

---

### Capture 7 — Encounter médicale

**Nom du fichier** : `capture-07-encounter.png`

**Page** : `http://localhost:4200/encounters` ou fiche patient

**Ce qu'il faut capturer** :
- Notes cliniques / compte-rendu de consultation
- Historique des encounters
- Liens vers prescriptions
- Informations patient en en-tête

---

### Capture 8 — Ordonnance / Prescription

**Nom du fichier** : `capture-08-ordonnance.png`

**Page** : `http://localhost:4200/prescriptions` ou détail d'une prescription

**Ce qu'il faut capturer** :
- Liste des médicaments prescrits
- Posologie (dosage, fréquence, durée)
- Statut de la prescription (en attente / vérifiée)
- Bouton générer PDF si disponible

---

### Capture 9 — Pharmacie

**Nom du fichier** : `capture-09-pharmacie.png`

**Page** : `http://localhost:4200/pharmacy`

**Ce qu'il faut capturer** :
- Catalogue de médicaments
- Colonnes : nom, DCI, forme, dosage, fabricant
- Indicateurs de stock / alertes d'expiration
- Bouton ajouter un médicament

---

### Capture 10 — Laboratoire

**Nom du fichier** : `capture-10-laboratoire.png`

**Page** : `http://localhost:4200/laboratory`

**Ce quil faut capturer** :
- Liste des résultats d'analyses
- Types d'analyses (NFS, glycémie, etc.)
- Statuts (en cours, validé, transmis)
- Valeurs anormales marquées en couleur

---

### Capture 11 — Facture

**Nom du fichier** : `capture-11-facture.png`

**Page** : `http://localhost:4200/billing`

**Ce qu'il faut capturer** :
- Détail d'une facture
- Décomposition HT / TVA (20%) / TTC
- Numéro de facture séquentiel
- Statut de paiement
- Bouton imprimer / générer PDF

---

## Récapitulatif — Checklist des fichiers

| # | Fichier | Type | Statut |
|---|---------|------|--------|
| 1 | `fig-1-1-roles-interactions.png` | IA | ⬜ |
| 2 | `fig-1-2-parcours-patient-actuel.png` | IA | ⬜ |
| 3 | `fig-2-1-structure-sante-maroc.png` | IA | ⬜ |
| 4 | `fig-2-3-architecture-bahmni.png` | IA | ⬜ |
| 5 | `fig-3-1-architecture-multicouche.png` | IA | ⬜ |
| 6 | `fig-3-3-sequence-jwt.png` | IA | ⬜ |
| 7 | `fig-4-1-structure-angular.png` | IA | ⬜ |
| 8 | `fig-4-2-structure-springboot.png` | IA | ⬜ |
| 9 | `fig-4-3-architecture-docker.png` | IA | ⬜ |
| 10 | `fig-2-5-cas-utilisation.png` | PlantUML | ⬜ |
| 11 | `fig-3-2-diagramme-classes.png` | PlantUML | ⬜ |
| 12 | `capture-01-login.png` | Screenshot | ⬜ |
| 13 | `capture-02-dashboard-admin.png` | Screenshot | ⬜ |
| 14 | `capture-03-dashboard-medecin.png` | Screenshot | ⬜ |
| 15 | `capture-04-liste-patients.png` | Screenshot | ⬜ |
| 16 | `capture-05-formulaire-patient.png` | Screenshot | ⬜ |
| 17 | `capture-06-prise-rdv.png` | Screenshot | ⬜ |
| 18 | `capture-07-encounter.png` | Screenshot | ⬜ |
| 19 | `capture-08-ordonnance.png` | Screenshot | ⬜ |
| 20 | `capture-09-pharmacie.png` | Screenshot | ⬜ |
| 21 | `capture-10-laboratoire.png` | Screenshot | ⬜ |
| 22 | `capture-11-facture.png` | Screenshot | ⬜ |

**Total : 22 fichiers image dans `Rapport-PFE/images/`**
