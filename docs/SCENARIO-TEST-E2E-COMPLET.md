# Cahier de Test E2E — Projet HMS (Clinique Atlas Santé)

> **Projet :** HospitalManagementSystem-Angular-SpringBoot-MySQL  
> **Établissement :** Clinique Atlas Santé, 12 Boulevard Mohammed VI, Casablanca  
> **Rédaction :** Équipe QA  
> **Date :** Juillet 2026  
> **Version :** 1.0

---

## Table des Matières

1. [Introduction & Objectifs](#1-introduction--objectifs)
2. [Périmètre Fonctionnel](#2-périmètre-fonctionnel)
3. [Données de Base (Seed)](#3-données-de-base-seed)
4. [PHASE 1 — Dashboard Admin & Configuration](#phase-1--dashboard-admin--configuration)
5. [PHASE 2 — Workflow Reception — Gestion des Rendez-vous](#phase-2--workflow-reception--gestion-des-rendez-vous)
6. [PHASE 3 — Dashboard Docteur & Consultation](#phase-3--dashboard-docteur--consultation)
7. [PHASE 4 — Laboratoire — Workflow Tests](#phase-4--laboratoire--workflow-tests)
8. [PHASE 5 — Pharmacie — Dispensation & Gestion des Lots](#phase-5--pharmacie--dispensation--gestion-des-lots)
9. [PHASE 6 — Paiement & Facturation](#phase-6--paiement--facturation)
10. [PHASE 7 — Tests Multi-Docteurs & Filtres Avancés](#phase-7--tests-multi-docteurs--filtres-avancés)
11. [PHASE 8 — Notifications Temps Réel & Contextuelles](#phase-8--notifications-temps-réel--contextuelles)
12. [PHASE 9 — Multi-Langue (i18n)](#phase-9--multi-langue-i18n)
13. [PHASE 10 — Sécurité & Intégrité](#phase-10--sécurité--intégrité)
14. [PHASE 11 — Validation des Données Pré-injectées (Seed)](#phase-11--validation-des-données-pré-injectées-seed)
15. [PHASE 12 — Responsive & UI/UX](#phase-12--responsive--uiux)
16. [PHASE 13 — Performance & Charge](#phase-13--performance--charge)
17. [PHASE 14 — Résilience Backend](#phase-14--résilience-backend)
18. [PHASE 15 — Parcours E2E Complet (Golden Path)](#phase-15--parcours-e2e-complet-golden-path)
19. [PHASE 16 — Piste d'Audit (Audit Trail)](#phase-16--piste-daudit-audit-trail)
20. [PHASE 17 — Tests de Concurrence](#phase-17--tests-de-concurrence)
21. [Annexes](#annexes)

---

## 1. Introduction & Objectifs

### 1.1 Contexte
La Clinique Atlas Santé est un établissement de santé privé situé à Casablanca. Le système HospitalManagementSystem (HMS) couvre l'intégralité des processus métier : gestion administrative, consultations médicales, laboratoire, pharmacie, facturation et reporting.

### 1.2 Objectifs du Plan de Test E2E
- Valider le fonctionnement intégré de **tous les modules** du système.
- Vérifier la conformité des données seed avec les spécifications.
- Tester les **workflows critiques** (rendez-vous → consultation → laboratoire → pharmacie → facturation).
- Valider les **règles de gestion** spécifiques au contexte marocain (TVA 20 %, gestion des lots de médicaments, etc.).
- Détecter les régressions fonctionnelles avant mise en production.

### 1.3 Environnement de Test
- **Base de données :** MySQL 8.0 avec jeu de données seed complet (~45 utilisateurs, ~120 rendez-vous, ~40 prescriptions, ~30 factures)
- **Backend :** Spring Boot 3.x (Java 17)
- **Frontend :** Angular 18 (Standalone Components)
- **Authentification :** Spring Security + JWT
- **Notifications :** Polling HTTP (intervalle 60s)
- **Période des données :** Mai 2026 — Juillet 2026

### 1.4 Identifiants de Test
```
Tous les utilisateurs : Mot de passe = Demo@2026
Admin       : admin@clinique-atlas.ma
Dr. Benali  : dr.benali@clinique-atlas.ma (Cardiologie)
Dr. Alaoui  : dr.alaoui@clinique-atlas.ma (Neurologie)
Reception   : reception@clinique-atlas.ma
Pharmacie   : pharma@clinique-atlas.ma
Laboratoire : labo@clinique-atlas.ma
Infirmier   : infirmiere@clinique-atlas.ma
Patient     : patient@clinique-atlas.ma
Patient     : patient2@clinique-atlas.ma
```

---

## 2. Périmètre Fonctionnel

Le périmètre couvre l'ensemble des modules suivants :

| Module | Description | Rôles impliqués |
|--------|-------------|-----------------|
| Dashboard Admin | Vue d'ensemble, KPIs, statistiques | ADMIN |
| Gestion Rendez-vous | Création, modification, annulation, statuts | RECEPTION, PATIENT |
| Consultation | Dossier patient, prescriptions, diagnostics | DOCTOR, NURSE |
| Laboratoire | Workflow complet des tests | LAB |
| Pharmacie | Dispensation, gestion des lots | PHARMACIST |
| Facturation | Création factures, paiements partiels/totaux | RECEPTION, ADMIN |
| Notifications | Alertes en temps réel par rôle | Tous |
| Multi-langue | i18n français/anglais | Tous |
| Audit | Traçabilité de toutes les opérations | ADMIN |
| Reporting | Rapports statistiques | ADMIN, DOCTOR |

---

## 3. Données de Base (Seed)

### 3.1 Départements (9)
| ID | Nom | Chef de service |
|----|-----|----------------|
| D1 | Cardiologie | Dr. Amina Benali |
| D2 | Neurologie | Dr. Karim Alaoui |
| D3 | Pédiatrie | Dr. Imane El Khoury |
| D4 | Chirurgie générale | Dr. Reda Mansouri |
| D5 | Orthopédie | Dr. Noura Idrissi |
| D6 | Urgences | Dr. Samir Benjelloun |
| D7 | Maternité | — |
| D8 | Laboratoire | — |
| D9 | Pharmacie | — |

### 3.2 Utilisateurs (≈45)

**Administrateur (1) :**
- Youssef El Amrani — admin@clinique-atlas.ma

**Médecins (7) :**
- Dr. Amina Benali — dr.benali@clinique-atlas.ma (Cardiologie)
- Dr. Karim Alaoui — dr.alaoui@clinique-atlas.ma (Neurologie)
- Dr. Imane El Khoury — dr.khoury@clinique-atlas.ma (Pédiatrie)
- Dr. Reda Mansouri — dr.mansouri@clinique-atlas.ma (Chirurgie générale)
- Dr. Noura Idrissi — dr.nidrissi@clinique-atlas.ma (Orthopédie)
- Dr. Samir Benjelloun — dr.benjelloun@clinique-atlas.ma (Urgences)
- Dr. Meryem Fassi — dr.fassi@clinique-atlas.ma (Cardiologie)

**Réceptionnistes (2) :**
- Nadia Bennani — reception@clinique-atlas.ma
- Yasmine Alami — reception2@clinique-atlas.ma

**Pharmaciens (2) :**
- Sara Idrissi — pharma@clinique-atlas.ma
- Ahmed Benjelloun — pharma2@clinique-atlas.ma

**Laborantins (2) :**
- Hassan Tazi — labo@clinique-atlas.ma
- Khalid Ouazzani — labo2@clinique-atlas.ma

**Infirmiers (3) :**
- Fatima Zahra — infirmiere@clinique-atlas.ma
- Samira Fassi — infirmiere2@clinique-atlas.ma
- Fatiha Rouissi — infirmiere3@clinique-atlas.ma

**Patients (28) :**
- Omar Chraibi — patient@clinique-atlas.ma
- Salma Ouazzani — patient2@clinique-atlas.ma
- Fatima Benali — ft.benali@clinique-atlas.ma
- Mohamed Alaoui — mhd.alaoui@clinique-atlas.ma
- Amina Bouziane — amina.bouziane@clinique-atlas.ma
- Hassan El Fassi — h.elfassi@clinique-atlas.ma
- Latifa Mansouri — l.mansouri@clinique-atlas.ma
- Said Oulhaj — said.oulhaj@clinique-atlas.ma
- Khadija Bennis — k.bennis@clinique-atlas.ma
- Brahim Bennani — b.bennani@clinique-atlas.ma
- Zineb El Amrani — z.elamrani@clinique-atlas.ma
- Rachid Ouahabi — r.ouahabi@clinique-atlas.ma
- Meryem Sakhi — m.sakhi@clinique-atlas.ma
- Nabil Rafiq — n.rafiq@clinique-atlas.ma
- Souad Lamrani — s.lamrani@clinique-atlas.ma
- Driss Benjelloun — d.benjelloun@clinique-atlas.ma
- Hafsa Kabbaj — h.kabbaj@clinique-atlas.ma
- Farid Bakkali — f.bakkali@clinique-atlas.ma
- Selma Aït Ali — s.aitali@clinique-atlas.ma
- Fouad Belmahi — f.belmahi@clinique-atlas.ma
- Malika Rifi — m.rifi@clinique-atlas.ma
- Adil Fakhri — a.fakhri@clinique-atlas.ma
- Naima Touzani — n.touzani@clinique-atlas.ma
- Younes El Bakkali — y.elbakkali@clinique-atlas.ma
- Laila Berrada — l.berrada@clinique-atlas.ma
- Mustapha Ghazi — m.ghazi@clinique-atlas.ma
- Hayat El Khayat — h.elkhayat@clinique-atlas.ma
- Rachida Bennis — rachida.bennis@clinique-atlas.ma

### 3.3 Médicaments (30) — Catalogues

| Médicament | Dosage | Prix (MAD) | Fabricant |
|------------|--------|-----------|-----------|
| Doliprane 1000mg | 1000 mg | 25 | Sothema |
| Dafalgan 500mg | 500 mg | 18 | Cooper Pharma |
| Augmentin 1g | 1 g | 45 | Cooper Pharma |
| Amoxicilline 500mg | 500 mg | 35 | Cooper Pharma |
| Doliprane 500mg Enfant | 500 mg/5ml | 30 | Sanofi Maroc |
| Ventoline 100µg | 100 µg | 55 | Sanofi Maroc |
| Lipitor 20mg | 20 mg | 120 | Pfizer Maroc |
| Norvasc 5mg | 5 mg | 80 | Pfizer Maroc |
| Ibuprofène 400mg | 400 mg | 20 | Sothema |
| Seretide 250µg | 250 µg | 180 | GSK Maroc |
| Augmentin 500mg Suspension | 500 mg/5ml | 40 | GSK Maroc |
| Exforge 10mg | 10 mg | 95 | Novartis Maroc |
| Glucophage 850mg | 850 mg | 45 | Novartis Maroc |
| Aspirine 100mg | 100 mg | 10 | Bayer Maroc |
| Lasilix 40mg | 40 mg | 30 | Bayer Maroc |
| Nexium 20mg | 20 mg | 75 | AstraZeneca Maroc |
| Zantac 150mg | 150 mg | 50 | GSK Maroc |
| Rhinureflex 8mg | 8 mg | 22 | Sanofi Maroc |
| Plaquenil 200mg | 200 mg | 95 | Cooper Pharma |
| Celebrex 200mg | 200 mg | 110 | Pfizer Maroc |
| Crestor 10mg | 10 mg | 140 | AstraZeneca Maroc |
| Voltarene 50mg | 50 mg | 28 | Sothema |
| Dafalgan 1g Effervescent | 1 g | 22 | Bayer Maroc |
| Humalog 100UI/ml | 100 UI/ml | 250 | Novartis Maroc |
| Atarax 25mg | 25 mg | 35 | Sanofi Maroc |
| Dépakine 500mg | 500 mg | 85 | Pfizer Maroc |
| Forxiga 10mg | 10 mg | 160 | Cooper Pharma |
| Jardiance 25mg | 25 mg | 170 | AstraZeneca Maroc |
| Xarelto 20mg | 20 mg | 200 | GSK Maroc |
| Synthroid 100µg | 100 µg | 60 | Novartis Maroc |

**Fabricants (8) :** Sothema, Cooper Pharma, Sanofi Maroc, Pfizer Maroc, GSK Maroc, Novartis Maroc, Bayer Maroc, AstraZeneca Maroc

### 3.4 Lots de Médicaments (≈50)
Environ 50 lots avec dates de péremption échelonnées (2026-2028), prix d'achat variables, et fournisseurs distincts.

### 3.5 Rendez-vous (≈120)
Étalés sur Mai 2026 — Juillet 2026. Statuts possibles :
- `COMPLETED` — Rendez-vous honoré
- `CONFIRMED` — Confirmé par la réception
- `PENDING` — En attente de confirmation
- `CANCELLED` — Annulé
- `NO_SHOW` — Patient non présenté
- `IN_CONSULTATION` — En cours de consultation

### 3.6 Prescriptions (≈40)
Entre 1 et 4 médicaments par prescription, liées aux rendez-vous COMPLETED.

### 3.7 Analyses Laboratoire (≈15)
NFS, Glycémie à jeun, Bilan lipidique, TSH, CRP, VS, Créatininémie, Bilan hépatique (ASAT/ALAT), Ionogramme sanguin, Ferritinémie, Vitamine D, HbA1c, Troponine, D-dimères, ECG.

### 3.8 Diagnostics (≈15)
Diagnostics associés aux consultations.

### 3.9 Factures (≈30)
TVA 20 %. Statuts : `PAID`, `PARTIALLY_PAID`, `PENDING`, `ISSUED`.
Environ 25 paiements enregistrés.

### 3.10 Rapports (≈10)
Rapports statistiques pré-générés.

### 3.11 Notifications (≈15)
Notifications pré-existantes dans le système.

---

## PHASE 1 — Dashboard Admin & Configuration

### Cas de test 1.1 : Connexion Administrateur
- **Action :** Se connecter avec admin@clinique-atlas.ma / Demo@2026LocalOnly!
- **Résultat attendu :** Accès au dashboard admin avec tous les modules visibles
- **Critère :** Redirection vers `/admin/dashboard`

### Cas de test 1.2 : KPIs du Dashboard
- **Action :** Vérifier les indicateurs clés
- **Vérifications :**
  - Nombre total de patients : ≥ 28
  - Nombre de rendez-vous aujourd'hui : selon planning
  - Taux d'occupation des médecins
  - Revenus du jour / mois / année
  - Nombre de nouveaux patients (30 derniers jours)
  - Répartition par département
- **Critère :** Tous les KPIs s'affichent avec des valeurs cohérentes

### Cas de test 1.3 : Graphiques et Statistiques
- **Action :** Naviguer dans les sections de graphiques
- **Vérifications :**
  - Graphique des rendez-vous par statut (circulaire)
  - Évolution des consultations (linéaire, 30 jours)
  - Top 5 des diagnostics les plus fréquents
  - Répartition des patients par âge / sexe
  - Revenus par département (barres)
- **Critère :** Graphiques rendus correctement (Chart.js ou équivalent)

### Cas de test 1.4 : Gestion des Départements
- **Action :** Accéder à Configuration → Départements
- **Vérification :** 9 départements listés
- **Action :** Ajouter un département test « Soins Intensifs »
- **Résultat :** Département créé avec succès
- **Action :** Supprimer le département test
- **Résultat :** Département supprimé

### Cas de test 1.5 : Gestion des Utilisateurs
- **Action :** Accéder à Configuration → Utilisateurs
- **Vérifications :**
  - Liste paginée des ≈45 utilisateurs
  - Filtrage par rôle (ADMIN, DOCTOR, RECEPTION, PHARMACIST, LAB, NURSE, PATIENT)
  - Recherche par nom / email
- **Action :** Modifier le profil du Dr. Benali (ajouter numéro de téléphone)
- **Résultat :** Modification persistée

### Cas de test 1.6 : Configuration Générale
- **Action :** Accéder aux paramètres généraux
- **Vérifications :**
  - Paramètres de la clinique (nom, adresse, téléphone)
  - TVA par défaut : 20 %
  - Devise : MAD
  - Langues disponibles : FR, EN
  - Créneaux de consultation (durée par défaut)
- **Critère :** Tous les paramètres modifiables et persistés

---

## PHASE 2 — Workflow Reception — Gestion des Rendez-vous

### Cas de test 2.1 : Connexion Réceptionniste
- **Action :** Se connecter avec reception@clinique-atlas.ma / Demo@2026LocalOnly!
- **Résultat attendu :** Dashboard réception avec calendrier des rendez-vous

### Cas de test 2.2 : Création d'un Rendez-vous
- **Action :** Créer un rendez-vous pour Omar Chraibi avec Dr. Benali (Cardiologie)
- **Détails :** 20 Juillet 2026, 10h00, motif « Douleurs thoraciques »
- **Résultat :**
  - Rendez-vous créé avec statut `PENDING`
  - Notification envoyée au patient et au docteur
  - Créneau bloqué dans le calendrier

### Cas de test 2.3 : Modification d'un Rendez-vous
- **Action :** Modifier le rendez-vous au 21 Juillet 2026, 14h00
- **Résultat :** Créneau mis à jour, notification de modification envoyée

### Cas de test 2.4 : Confirmation d'un Rendez-vous
- **Action :** Confirmer le rendez-vous
- **Résultat :** Statut passe à `CONFIRMED`

### Cas de test 2.5 : Annulation d'un Rendez-vous
- **Action :** Annuler le rendez-vous
- **Résultat :** Statut passe à `CANCELLED`, motif d'annulation requis, notification envoyée

### Cas de test 2.6 : Recherche de Rendez-vous
- **Action :** Rechercher par nom de patient, date, médecin, statut
- **Vérifications :**
  - Filtre par plage de dates fonctionnel
  - Filtre par médecin (liste déroulante avec les 7 docteurs)
  - Filtre par statut (COMPLETED, CONFIRMED, PENDING, CANCELLED, NO_SHOW, IN_CONSULTATION)
  - Recherche textuelle par nom patient

### Cas de test 2.7 : Vue Calendrier
- **Action :** Basculer en vue calendrier (jour/semaine/mois)
- **Vérifications :**
  - ≈120 rendez-vous visibles sur Mai-Juillet 2026
  - Code couleur par statut
  - Clic sur un rendez-vous affiche les détails
  - Glisser-déposer (drag & drop) pour modifier l'horaire

### Cas de test 2.8 : Enregistrement d'un Patient NON présenté
- **Action :** Marquer le rendez-vous de Salma Ouazzani comme `NO_SHOW`
- **Résultat :** Statut mis à jour, notification envoyée

### Cas de test 2.9 : Passage en Consultation
- **Action :** Action « Démarrer consultation » pour un rendez-vous confirmé
- **Résultat :** Statut passe à `IN_CONSULTATION`, notification au docteur

### Cas de test 2.10 : Gestion des Patients
- **Action :** Accéder à la liste des patients
- **Vérification :** 28 patients présents, triables
- **Action :** Ajouter un nouveau patient puis le supprimer
- **Résultat :** Retour à 28 patients

---

## PHASE 3 — Dashboard Docteur & Consultation

### Cas de test 3.1 : Connexion Docteur Cardiologue
- **Action :** Se connecter avec dr.benali@clinique-atlas.ma / Demo@2026LocalOnly!
- **Résultat attendu :** Dashboard docteur avec agenda du jour, patients en attente

### Cas de test 3.2 : Agenda du Docteur
- **Action :** Consulter l'agenda du jour
- **Vérifications :**
  - Liste des rendez-vous du jour
  - Patients en attente de consultation
  - Historique des consultations récentes
  - Filtrage par date

### Cas de test 3.3 : Ouverture du Dossier Patient
- **Action :** Ouvrir le dossier de Omar Chraibi
- **Vérifications :**
  - Informations personnelles
  - Antécédents médicaux
  - Allergies
  - Consultations précédentes
  - Prescriptions en cours
  - Résultats d'analyses
  - Factures impayées

### Cas de test 3.4 : Création d'une Consultation
- **Action :** Démarrer une consultation pour Omar Chraibi
- **Éléments :** Anamnèse, examen clinique (pouls, tension, température, poids, taille), diagnostic
- **Résultat :** Consultation enregistrée

### Cas de test 3.5 : Prescription Médicamenteuse
- **Action :** Prescrire Doliprane 1000mg (1 cp 3x/j, 5 jours) et Augmentin 1g (1 cp 2x/j, 7 jours)
- **Vérifications :**
  - Recherche de médicament par nom (autocomplétion)
  - Sélection du dosage
  - Saisie de la posologie, durée, quantité totale calculée
- **Résultat :** Prescription créée

### Cas de test 3.6 : Demande d'Analyses Laboratoire
- **Action :** Prescrire NFS et Glycémie à jeun
- **Vérifications :** Liste des ≈15 analyses disponibles, sélection multiple, priorité
- **Résultat :** Demande créée avec statut `PENDING`

### Cas de test 3.7 : Certificat Médical
- **Action :** Générer un certificat médical (arrêt de travail 3 jours)
- **Résultat :** Certificat généré et téléchargeable en PDF

### Cas de test 3.8 : Prescription par Neurologie
- **Action :** Se connecter avec dr.alaoui@clinique-atlas.ma
- **Action :** Prescrire Rivotril 2mg (1/2 cp 2x/j) pour Salma Ouazzani
- **Résultat :** Prescription créée, visible dans le dossier patient

### Cas de test 3.9 : Multi-consultations
- **Action :** Vérifier qu'un patient peut consulter chez différents médecins
- **Vérification :** Omar Chraibi chez Dr. Benali et Dr. Alaoui

### Cas de test 3.10 : Clôture de Consultation
- **Action :** Terminer la consultation
- **Résultat :** Rendez-vous passe à `COMPLETED`

---

## PHASE 4 — Laboratoire — Workflow Tests

### Cas de test 4.1 : Connexion Laborantin
- **Action :** Se connecter avec labo@clinique-atlas.ma / Demo@2026LocalOnly!
- **Résultat attendu :** Dashboard laboratoire avec liste des demandes

### Cas de test 4.2 : Liste des Demandes d'Analyse
- **Action :** Consulter les demandes d'analyse
- **Vérifications :** ≈15 demandes, filtrage par statut (PENDING, COLLECTED, IN_PROGRESS, COMPLETED, VALIDATED)

### Cas de test 4.3 : Collecte d'Échantillon (PENDING → COLLECTED)
- **Action :** Collecter échantillon pour NFS de Omar Chraibi
- **Détails :** Type sanguin, date/heure, opérateur
- **Résultat :** Statut COLLECTED

### Cas de test 4.4 : Analyse en Cours (COLLECTED → IN_PROGRESS)
- **Action :** Démarrer l'analyse
- **Résultat :** Statut IN_PROGRESS, horodatage de début

### Cas de test 4.5 : Saisie des Résultats (IN_PROGRESS → COMPLETED)
- **Action :** Saisir résultats NFS (Hématies 4,8, Hémoglobine 14,2, Hématocrite 42, Leucocytes 7200, Plaquettes 250000)
- **Résultat :** Résultats enregistrés, statut COMPLETED

### Cas de test 4.6 : Validation des Résultats (COMPLETED → VALIDATED)
- **Action :** Valider les résultats NFS
- **Résultat :** Résultats validés, notification au médecin prescripteur

### Cas de test 4.7 : Résultats Anormaux
- **Action :** Saisir Glycémie > 1,26 g/L (anormal)
- **Vérification :** Marqueur « Anormal », surlignage rouge, commentaire possible

### Cas de test 4.8 : Export Rapport PDF
- **Action :** Exporter le rapport validé
- **Vérification :** PDF avec logo, patient, résultats, références, signature

### Cas de test 4.9 : Workflow Complet Bilan Lipidique
- **Action :** Workflow complet pour Salma Ouazzani
- **Résultats :** Cholestérol total 2,40 g/L (anormal), HDL 0,45, LDL 1,50, Triglycérides 1,80
- **Validation finale :** Statut VALIDATED

### Cas de test 4.10 : Refus de Demande
- **Action :** Refuser une demande (motif : échantillon insuffisant)
- **Résultat :** Statut CANCELLED avec motif

---

## PHASE 5 — Pharmacie — Dispensation & Gestion des Lots

### Cas de test 5.1 : Connexion Pharmacien
- **Action :** Se connecter avec pharma@clinique-atlas.ma / Demo@2026LocalOnly!
- **Résultat attendu :** Dashboard pharmacie avec file d'attente des prescriptions

### Cas de test 5.2 : Liste des Prescriptions en Attente
- **Action :** Consulter les prescriptions à dispenser
- **Vérifications :** Filtrage par statut (PENDING, DISPENSED, PARTIALLY_DISPENSED, CANCELLED)

### Cas de test 5.3 : Dispensation Doliprane
- **Action :** Dispenser Doliprane pour Omar Chraibi
- **Vérifications :** Lot FIFO, quantité 15, prix 25,00 MAD, total 375,00 MAD

### Cas de test 5.4 : Dispensation Complète
- **Action :** Dispenser Augmentin 1g
- **Vérifications :** Lot FIFO, quantité 14, prix 45,00 MAD, total 630,00 MAD
- **Résultat :** Prescription totalement dispensée (DISPENSED)

### Cas de test 5.5 : Dispensation Partielle
- **Action :** Dispenser Rivotril pour Salma Ouazzani (stock insuffisant)
- **Quantité :** 10/28 comprimés disponibles
- **Résultat :** Statut PARTIALLY_DISPENSED, notification stock bas

### Cas de test 5.6 : Gestion des Lots
- **Action :** Consulter l'inventaire (≈50 lots)
- **Vérifications :** Filtrage, indicateurs péremption, ajout nouveau lot

### Cas de test 5.7 : Alertes de Stock Bas
- **Action :** Modifier seuil Lipitor à 50 unités
- **Résultat :** Alerte si stock < seuil

### Cas de test 5.8 : Historique des Dispensations
- **Action :** Consulter historique pour Omar Chraibi
- **Vérifications :** Date, médicament, lot, quantité, pharmacien

### Cas de test 5.9 : Retour de Médicament
- **Action :** Retourner 3 comprimés Doliprane
- **Résultat :** Stock mis à jour, motif enregistré

---

## PHASE 6 — Paiement & Facturation

### Cas de test 6.1 : Liste des Factures
- **Action :** Accéder à la section Facturation (réceptionniste)
- **Vérifications :** ≈30 factures, statuts PAID/PARTIALLY_PAID/PENDING/ISSUED

### Cas de test 6.2 : Création d'une Facture
- **Action :** Créer facture pour Omar Chraibi
- **Détails :** Consultation 300,00 + Doliprane 375,00 + Augmentin 630,00 = Sous-total 1 305,00 MAD
- **TVA 20% :** 261,00 MAD — **Total TTC : 1 566,00 MAD**
- **Résultat :** Facture créée (ISSUED)

### Cas de test 6.3 : Calcul de la TVA
- **Action :** Vérifier TVA sur plusieurs factures seed
- **Vérification :** TVA = 20% du HT, arrondi 2 décimales

### Cas de test 6.4 : Paiement Intégral
- **Action :** Payer 1 566,00 MAD en espèces
- **Résultat :** Statut PAID, reçu généré

### Cas de test 6.5 : Paiement Partiel
- **Action :** Payer 500,00 MAD sur une facture de 890,00 MAD (carte bancaire)
- **Résultat :** Statut PARTIALLY_PAID, reste 390,00 MAD

### Cas de test 6.6 : Solde Restant
- **Action :** Payer 390,00 MAD (chèque)
- **Résultat :** Statut PAID

### Cas de test 6.7 : Annulation de Facture
- **Action :** Annuler facture ISSUED (motif : erreur saisie)
- **Résultat :** Statut CANCELLED, stock restauré

### Cas de test 6.8 : Reçu de Caisse
- **Action :** Générer le reçu après paiement
- **Vérifications :** En-tête clinique, détails patient, lignes, HT/TVA/TTC, mode paiement, numéro unique

### Cas de test 6.9 : Paiement Multi-modes
- **Action :** Payer 2 000,00 MAD (1 200 espèces + 800 carte)
- **Résultat :** Paiement enregistré avec les deux modes

### Cas de test 6.10 : Rapports Financiers
- **Action :** Consulter les rapports financiers
- **Vérifications :** Revenus totaux, répartition mode paiement, évolution mensuelle, impayés

---

## PHASE 7 — Tests Multi-Docteurs & Filtres Avancés

### Cas de test 7.1 : Planning Multi-Docteurs
- **Action :** Afficher planning des 7 médecins simultanément
- **Vérifications :** Code couleur, navigation jour/semaine, détection conflits

### Cas de test 7.2 : Recherche Multicritères
- **Action :** Filtrer par période (01/05-30/06), statut COMPLETED, médecins Benali+Alaoui
- **Résultat :** Liste filtrée correcte

### Cas de test 7.3 : Export de Données
- **Action :** Exporter la liste filtrée
- **Formats :** CSV, Excel, PDF — encodage UTF-8

### Cas de test 7.4 : Vues Croisées
- **Action :** Tableau croisé médecins × mois

### Cas de test 7.5 : Recherche Patients Multicritères
- **Action :** Femmes > 40 ans avec ≥ 2 consultations
- **Résultat :** Liste filtrée correcte

### Cas de test 7.6 : Transfert entre Services
- **Action :** Transférer Omar Chraibi de Cardiologie vers Neurologie
- **Résultat :** Dossier transféré, notifications envoyées

---

## PHASE 8 — Notifications Temps Réel & Contextuelles

### Cas de test 8.1 : Nouveau Rendez-vous
- **Action :** Créer un rendez-vous
- **Vérification :** Notification temps réel reçue par le médecin

### Cas de test 8.2 : Résultats d'Analyses
- **Action :** Valider des résultats
- **Vérification :** Notification reçue par le médecin prescripteur

### Cas de test 8.3 : Dispensation
- **Action :** Dispenser une prescription
- **Vérification :** Notification reçue par médecin et patient

### Cas de test 8.4 : Paiement
- **Action :** Enregistrer un paiement
- **Vérification :** Notification reçue par patient et admin

### Cas de test 8.5 : Rappels de Rendez-vous
- **Action :** Vérifier l'envoi automatique (J-1)
- **Vérification :** Notification présente dans le centre

### Cas de test 8.6 : Notifications par Rôle
- **Action :** Connecter différents rôles simultanément
- **Vérifications :**
  - ADMIN : toutes les notifications système
  - DOCTOR : patients, labo, pharmacie
  - RECEPTION : rendez-vous
  - PHARMACIST : prescriptions
  - LAB : demandes d'analyse
  - PATIENT : rendez-vous, résultats

### Cas de test 8.7 : Marquer Lu / Non Lu
- **Action :** Marquer comme lue
- **Vérification :** Compteur décrémenté

### Cas de test 8.8 : Centre de Notifications
- **Action :** Ouvrir le centre de notifications
- **Vérifications :** Liste chronologique, filtrage, pagination, action rapide

### Cas de test 8.9 : Stock Bas
- **Action :** Atteindre le seuil d'alerte
- **Vérification :** Notification au pharmacien

### Cas de test 8.10 : Persistance
- **Action :** Déconnexion/reconnexion
- **Vérification :** Notifications non lues persistent

---

## PHASE 9 — Multi-Langue (i18n)

### Cas de test 9.1 : Changement de Langue
- **Action :** Basculer FR → EN
- **Résultat :** Interface traduite

### Cas de test 9.2 : Persistance du Choix
- **Action :** Choisir EN, fermer/rouvrir le navigateur
- **Résultat :** Langue persistée (localStorage/cookie)

### Cas de test 9.3 : Traduction Données Dynamiques
- **Action :** Statuts traduits (PENDING = « En attente » / « Pending »)

### Cas de test 9.4 : Format Dates et Nombres
- **Vérifications :**
  - FR : 15/07/2026, 1 566,00 MAD
  - EN : 07/15/2026, MAD 1,566.00

### Cas de test 9.5 : Traduction Notifications
- **Action :** Déclencher notification en mode EN
- **Vérification :** Contenu en anglais

### Cas de test 9.6 : Rapports PDF Traduits
- **Action :** Générer rapport en FR, EN
- **Vérification :** Contenu traduit

### Cas de test 9.7 : Routes et URLs
- **Action :** Vérifier que les URLs ne changent pas avec la langue
- **Résultat :** Routes RESTful en anglais uniquement

### Cas de test 9.8 : Gestion Langues Manquantes
- **Action :** Clé de traduction manquante
- **Résultat :** Fallback vers langue par défaut

---

## PHASE 10 — Sécurité & Intégrité

### Cas de test 10.1 : Accès Non Authentifié
- **Action :** Accéder à /admin/dashboard sans auth
- **Résultat :** Redirection login ou 401

### Cas de test 10.2 : Mauvais Identifiants
- **Action :** Email/mot de passe invalide
- **Résultat :** Message erreur, pas de JWT

### Cas de test 10.3 : Autorisation RBAC
- **Action :** Réceptionniste accède à /admin/dashboard
- **Résultat :** 403 Forbidden
- **Tests similaires :** Patient → users, Pharmacien → consultations, Lab → factures

### Cas de test 10.4 : Protection Routes Frontend
- **Action :** Navigation directe vers route protégée
- **Résultat :** AuthGuard → redirection login

### Cas de test 10.5 : JWT Expiré
- **Action :** Utiliser JWT expiré
- **Résultat :** 401 Unauthorized

### Cas de test 10.6 : JWT Falsifié
- **Action :** Modifier signature JWT
- **Résultat :** 401 Unauthorized

### Cas de test 10.7 : Injection SQL
- **Action :** Tenter injections (OR 1=1, DROP TABLE)
- **Résultat :** Échec, pas d'injection

### Cas de test 10.8 : XSS
- **Action :** Tenter XSS (script alert)
- **Résultat :** Contenu échappé/filtré

### Cas de test 10.9 : CSRF
- **Action :** Mutation sans token CSRF
- **Résultat :** Requête rejetée

### Cas de test 10.10 : Données Sensibles
- **Action :** Inspecter réponses API
- **Vérifications :** Pas de mot de passe, données masquées si nécessaire

### Cas de test 10.11 : Rate Limiting
- **Action :** 100 tentatives rapides
- **Résultat :** Blocage temporaire

### Cas de test 10.12 : Sessions Multiples
- **Action :** Connexion sur 2 navigateurs
- **Résultat :** Deux sessions valides, déconnexion indépendante

### Cas de test 10.13 : Validation Entrées
- **Action :** Email invalide, téléphone invalide, date impossible
- **Résultat :** Messages validation, pas de sauvegarde

### Cas de test 10.14 : Accès Inter-Patients
- **Action :** Docteur accède aux données d'un patient non assigné
- **Résultat :** Accès refusé ou données limitées

---

## PHASE 11 — Validation des Données Pré-injectées (Seed)

### Cas de test 11.1 : Nombre d'Utilisateurs
- **Action :** GET /api/users (admin)
- **Résultat :** ≈45 utilisateurs (1 ADMIN + 7 DOCTOR + 2 RECEPTION + 2 PHARMACIST + 2 LAB + 3 NURSE + 28 PATIENT)

### Cas de test 11.2 : Départements
- **Action :** GET /api/departments
- **Résultat :** 9 départements

### Cas de test 11.3 : Médecins par Spécialité
- **Action :** GET /api/doctors?department=Cardiologie
- **Résultat :** Dr. Benali + Dr. Fassi (2)
- **Action :** GET /api/doctors?department=Neurologie
- **Résultat :** Dr. Alaoui (1)

### Cas de test 11.4 : Médicaments (30)
- **Action :** GET /api/medicines
- **Résultat :** 30 médicaments avec prix et fabricants corrects

### Cas de test 11.5 : Fabricants (8)
- **Action :** GET /api/manufacturers
- **Résultat :** 8 fabricants

### Cas de test 11.6 : Lots de Médicaments (≈50)
- **Action :** GET /api/medicine-lots
- **Résultat :** ≈50 lots avec péremption, prix, fournisseur

### Cas de test 11.7 : Rendez-vous (≈120)
- **Action :** GET /api/appointments
- **Résultat :** ≈120 rendez-vous Mai-Juillet 2026, statuts variés

### Cas de test 11.8 : Prescriptions (≈40)
- **Action :** GET /api/prescriptions
- **Résultat :** ≈40 prescriptions, 1-4 médicaments chacune

### Cas de test 11.9 : Analyses Laboratoire (≈15)
- **Action :** GET /api/lab-tests
- **Résultat :** ≈15 types d'analyses

### Cas de test 11.10 : Diagnostics (≈15)
- **Action :** GET /api/diagnostics
- **Résultat :** ≈15 diagnostics

### Cas de test 11.11 : Factures (≈30)
- **Action :** GET /api/bills
- **Résultat :** ≈30 factures, TVA 20% correcte, statuts variés

### Cas de test 11.12 : Paiements (≈25)
- **Action :** GET /api/payments
- **Résultat :** ≈25 paiements

### Cas de test 11.13 : Rapports (≈10)
- **Action :** GET /api/reports
- **Résultat :** ≈10 rapports

### Cas de test 11.14 : Notifications (≈15)
- **Action :** GET /api/notifications
- **Résultat :** ≈15 notifications

### Cas de test 11.15 : Cohérence Référentielle
- **Action :** Vérifier l'intégrité des relations FK
- **Vérifications :**
  - Rendez-vous liés à patient et docteur valides
  - Prescriptions liées à rendez-vous et médicaments valides
  - Factures liées à patient valide
  - Paiements liés à facture valide
  - Résultats liés à demande valide

---

## PHASE 12 — Responsive & UI/UX

### Cas de test 12.1 : Desktop (1920×1080)
- **Action :** Plein écran sur tous les écrans
- **Vérifications :** Layout optimal, pas de scroll horizontal, menus dépliés

### Cas de test 12.2 : Tablette (768×1024)
- **Action :** Redimensionner à 768×1024
- **Vérifications :** Menu hamburger, tableaux responsifs, boutons tactiles

### Cas de test 12.3 : Mobile (375×667)
- **Action :** Redimensionner à 375×667
- **Vérifications :** Navigation onglets/bottom, cartes, formulaires pleine largeur

### Cas de test 12.4 : Accessibilité
- **Action :** Navigation clavier (Tab, Enter, Escape)
- **Vérifications :** Focus visible, labels ARIA, contraste suffisant

### Cas de test 12.5 : Temps de Chargement
- **Action :** Naviguer entre les pages
- **Vérifications :** Spinner/skeleton, chargement initial < 3s

### Cas de test 12.6 : Feedback Visuel
- **Action :** CRUD actions
- **Vérifications :** Toast/snackbar, animation, désactivation boutons, messages d'erreur

### Cas de test 12.7 : États Vides
- **Action :** Filtrer sans résultat
- **Résultat :** Message « Aucun résultat » avec illustration

### Cas de test 12.8 : Pagination
- **Action :** Naviguer dans les listes paginées
- **Vérifications :** Nombre par page configurable, compteur, première/dernière page

---

## PHASE 13 — Performance & Charge

### Cas de test 13.1 : Temps de Réponse API
- **Seuils :** Login < 500ms, Rendez-vous < 1s, Dashboard < 2s, Recherche < 1s, Création < 800ms

### Cas de test 13.2 : 50 Connexions Simultanées
- **Action :** JMeter — 50 connexions
- **Seuils :** Temps moyen < 2s, échec < 1%

### Cas de test 13.3 : 20 Créations Rendez-vous Simultanées
- **Action :** 20 réceptionnistes créent des rendez-vous
- **Résultat :** Tous créés sans conflit, pas de deadlock

### Cas de test 13.4 : Pagination Grand Volume
- **Action :** Page 20 de 200+ éléments
- **Seuil :** < 500ms

### Cas de test 13.5 : Recherche Full-Text
- **Action :** Recherche textuelle dans 28+ patients
- **Seuil :** < 500ms

### Cas de test 13.6 : Génération Rapports
- **Action :** Rapport financier sur 3 mois
- **Seuil :** < 5s

### Cas de test 13.7 : 10 Requêtes Simultanées Même Ressource
- **Action :** 10 utilisateurs consultent le même dossier
- **Résultat :** Temps normal, pas de blocage

### Cas de test 13.8 : Montée en Charge Progressive
- **Action :** 1 à 100 utilisateurs progressivement
- **Résultat :** Temps linéaire, pas de point de rupture

---

## PHASE 14 — Résilience Backend

### Cas de test 14.1 : Arrêt Base de Données
- **Action :** Arrêter MySQL, effectuer requête
- **Résultat :** 500/503, pas de corruption

### Cas de test 14.2 : Redémarrage Backend
- **Action :** Arrêter/redémarrer Spring Boot
- **Résultat :** Données persistées, sessions perdues (re-login)

### Cas de test 14.3 : Timeout
- **Action :** Simuler timeout 30s
- **Résultat :** Timeout géré, thread libéré

### Cas de test 14.4 : Contraintes Base
- **Action :** Violer FK, email dupliqué, prescription sans médicament
- **Résultat :** Erreur validation, pas de corruption

### Cas de test 14.5 : Transactions
- **Action :** Panne en milieu de transaction
- **Résultat :** Rollback complet

### Cas de test 14.6 : Cache
- **Action :** Mise à jour, vérifier invalidation cache
- **Résultat :** Donnée fraîche

### Cas de test 14.7 : File Notifications
- **Action :** 50 notifications simultanées
- **Résultat :** Toutes délivrées ou en file d'attente

### Cas de test 14.8 : Health Check
- **Action :** GET /actuator/health
- **Résultat :** Status UP avec détails

---

## PHASE 15 — Parcours E2E Complet (Golden Path)

Ce test simule le parcours complet d'un patient (Rachida Bennis) à travers tout le système.

### Étape 1 : Prise de Rendez-vous
- **Rôle :** Réceptionniste (Nadia Bennani)
- **Action :** Créer rendez-vous pour Rachida Bennis avec Dr. Samir Benjelloun (Urgences)
- **Date :** 25 Juillet 2026, 09h00 — Motif : Douleurs abdominales aiguës
- **Statut initial :** PENDING

### Étape 2 : Confirmation
- **Rôle :** Réceptionniste
- **Action :** Confirmer le rendez-vous → CONFIRMED

### Étape 3 : Début Consultation
- **Rôle :** Réceptionniste
- **Action :** Démarrer consultation → IN_CONSULTATION

### Étape 4 : Consultation Médicale
- **Rôle :** Dr. Samir Benjelloun
- **Examen :** Pouls 88, Tension 135/85, Température 38.2°C, Poids 72kg, Taille 165cm
- **Diagnostic :** Gastro-entérite aiguë
- **Prescription :** Smecta 3g (1 sachet 3x/j, 5j) + Spasfon 80mg (1 cp 3x/j, 5j) + Efferalgan 500mg (1 cp si douleur, max 4/j, 3j)

### Étape 5 : Demande d'Analyse
- **Rôle :** Dr. Benjelloun
- **Action :** Prescrire NFS et CRP → PENDING

### Étape 6 : Collecte Échantillon
- **Rôle :** Infirmier (Fatima Zahra)
- **Action :** Collecter échantillon sanguin → COLLECTED

### Étape 7 : Analyse Laboratoire
- **Rôle :** Laborantin (Hassan Tazi)
- **Résultats NFS :** Hématies 4,6 | Hémoglobine 13,8 | Leucocytes 11000 (élevé) | Plaquettes 320000
- **Résultats CRP :** 45 mg/L (élevé, normale < 5)
- **Statut :** COMPLETED

### Étape 8 : Validation
- **Rôle :** Laborantin
- **Action :** Valider les résultats → VALIDATED
- **Notification :** Envoyée à Dr. Benjelloun

### Étape 9 : Dispensation Pharmacie
- **Rôle :** Pharmacien (Sara Idrissi)
- **Détails :** Smecta 15×18,00=270,00 | Spasfon 15×28,00=420,00 | Efferalgan 12×22,00=264,00
- **Statut :** DISPENSED

### Étape 10 : Facturation
- **Rôle :** Réceptionniste
- **Détails :** Consultation 400,00 + Médicaments 954,00 = HT 1 354,00 | TVA 20% 270,80 | **TTC 1 624,80 MAD**
- **Statut :** ISSUED

### Étape 11 : Paiement Partiel
- **Rôle :** Réceptionniste
- **Action :** 800,00 MAD en espèces
- **Statut :** PARTIALLY_PAID — Reste : 824,80 MAD

### Étape 12 : Paiement Solde
- **Rôle :** Réceptionniste
- **Action :** 824,80 MAD par carte bancaire
- **Statut :** PAID

### Étape 13 : Clôture
- **Rôle :** Dr. Benjelloun
- **Action :** Consulter résultats, terminer consultation
- **Statut rendez-vous :** COMPLETED

### Étape 14 : Rapport
- **Rôle :** Administrateur (Youssef El Amrani)
- **Action :** Vérifier rapport financier du jour
- **Vérification :** Consultation Rachida Bennis dans les revenus (1 624,80 MAD)

---

## PHASE 16 — Piste d'Audit (Audit Trail)

### Cas de test 16.1 : Traçabilité Connexions
- **Action :** Consulter l'audit des connexions
- **Vérifications :** Date/heure, IP, user-agent, succès/échec, durée session

### Cas de test 16.2 : Traçabilité Créations
- **Action :** Créer rendez-vous, vérifier audit
- **Vérifications :** Action CREATE, ressource, auteur, date/heure

### Cas de test 16.3 : Traçabilité Modifications
- **Action :** Modifier rendez-vous, vérifier audit
- **Vérifications :** Action UPDATE, ancienne/nouvelle valeur

### Cas de test 16.4 : Traçabilité Suppressions
- **Action :** Supprimer utilisateur test
- **Vérifications :** Action DELETE, valeur supprimée

### Cas de test 16.5 : Accès Données Sensibles
- **Action :** Consulter dossier médical
- **Vérification :** Trace d'accès créée

### Cas de test 16.6 : Recherche dans l'Audit
- **Action :** Filtrer par utilisateur, action, ressource, période
- **Résultat :** Filtres fonctionnels

### Cas de test 16.7 : Export Audit
- **Action :** Exporter en CSV
- **Vérification :** Données complètes, non modifiables

### Cas de test 16.8 : Rétention Logs
- **Action :** Vérifier politique de rétention
- **Vérification :** Pas de purge automatique sans configuration

### Cas de test 16.9 : Horodatage
- **Action :** Vérifier timestamps logs
- **Vérification :** ISO 8601, fuseau Africa/Casablanca

### Cas de test 16.10 : Non-Répudiation
- **Action :** Vérifier que l'auteur est bien l'utilisateur authentifié
- **Vérification :** Pas d'impersonnation possible

---

## PHASE 17 — Tests de Concurrence

### Cas de test 17.1 : Création Simultanée Même Créneau
- **Action :** 2 réceptionnistes sur le même créneau
- **Résultat :** 1 succès, 1 erreur conflit

### Cas de test 17.2 : Modification Simultannée Dossier
- **Action :** 2 médecins modifient le même dossier
- **Résultat :** Optimistic locking — dernier sauvegardé reçoit erreur version

### Cas de test 17.3 : Dispensation Simultannée Lot
- **Action :** 2 pharmaciens, même lot, 50 unités en stock
- **Résultat :** 1er succès, 2e erreur stock insuffisant

### Cas de test 17.4 : Paiement Simultané Même Facture
- **Action :** 2 réceptionnistes paient la même facture
- **Résultat :** 1 accepté, 1 erreur

### Cas de test 17.5 : Validation Simultannée Analyse
- **Action :** 2 laborantins valident la même analyse
- **Résultat :** Validation unique

### Cas de test 17.6 : 20 Connexions Simultanées
- **Action :** 20 utilisateurs multi-rôles se connectent
- **Résultat :** Tous authentifiés sans erreur

### Cas de test 17.7 : 50 Requêtes GET Simultanées
- **Action :** 50 requêtes GET /api/appointments
- **Résultat :** Pool géré, pas de timeout

### Cas de test 17.8 : Vérouillage Pessimiste
- **Action :** Transaction longue sur un lot
- **Résultat :** Verrouillage ligne, autres en attente

### Cas de test 17.9 : Détection Deadlocks
- **Action :** Transaction A: lot1→lot2, B: lot2→lot1
- **Résultat :** Deadlock détecté, 1 transaction annulée

### Cas de test 17.10 : Test Charge JMeter/Gatling
- **Action :** 100 threads, parcours complet, 5 minutes
- **Métriques :** Throughput, temps réponse (moyen/p95/p99), erreur, CPU/mémoire
- **Seuils :** Moyen < 2s, p95 < 5s, erreur < 1%

---

## Annexes

### Annexe A : Résumé des Comptes de Test

| Rôle | Email | Nom | Mot de passe |
|------|-------|-----|--------------|
| ADMIN | admin@clinique-atlas.ma | Youssef El Amrani | Demo@2026LocalOnly! |
| DOCTOR | dr.benali@clinique-atlas.ma | Dr. Amina Benali | Demo@2026LocalOnly! |
| DOCTOR | dr.alaoui@clinique-atlas.ma | Dr. Karim Alaoui | Demo@2026LocalOnly! |
| DOCTOR | dr.khoury@clinique-atlas.ma | Dr. Imane El Khoury | Demo@2026LocalOnly! |
| DOCTOR | dr.mansouri@clinique-atlas.ma | Dr. Reda Mansouri | Demo@2026LocalOnly! |
| DOCTOR | dr.nidrissi@clinique-atlas.ma | Dr. Noura Idrissi | Demo@2026LocalOnly! |
| DOCTOR | dr.benjelloun@clinique-atlas.ma | Dr. Samir Benjelloun | Demo@2026LocalOnly! |
| DOCTOR | dr.fassi@clinique-atlas.ma | Dr. Meryem Fassi | Demo@2026LocalOnly! |
| RECEPTION | reception@clinique-atlas.ma | Nadia Bennani | Demo@2026LocalOnly! |
| RECEPTION | reception2@clinique-atlas.ma | Yasmine Alami | Demo@2026LocalOnly! |
| PHARMACIST | pharma@clinique-atlas.ma | Sara Idrissi | Demo@2026LocalOnly! |
| PHARMACIST | pharma2@clinique-atlas.ma | Ahmed Benjelloun | Demo@2026LocalOnly! |
| LAB | labo@clinique-atlas.ma | Hassan Tazi | Demo@2026LocalOnly! |
| LAB | labo2@clinique-atlas.ma | Khalid Ouazzani | Demo@2026LocalOnly! |
| NURSE | infirmiere@clinique-atlas.ma | Fatima Zahra | Demo@2026LocalOnly! |
| NURSE | infirmiere2@clinique-atlas.ma | Samira Fassi | Demo@2026LocalOnly! |
| NURSE | infirmiere3@clinique-atlas.ma | Fatiha Rouissi | Demo@2026LocalOnly! |
| PATIENT | patient@clinique-atlas.ma | Omar Chraibi | Demo@2026LocalOnly! |
| PATIENT | patient2@clinique-atlas.ma | Salma Ouazzani | Demo@2026LocalOnly! |

### Annexe B : Statuts des Rendez-vous

| Statut | Description |
|--------|-------------|
| PENDING | En attente de confirmation |
| CONFIRMED | Confirmé par la réception |
| ARRIVED | Patient arrivé à l'accueil |
| WAITING | En salle d'attente |
| IN_CONSULTATION | Patient en consultation |
| COMPLETED | Consultation terminée |
| LATE | Patient en retard |
| NO_SHOW | Patient non présenté |
| CANCELLED | Rendez-vous annulé |

### Annexe C : Workflow Laboratoire

```
PENDING → COLLECTED → IN_PROGRESS → COMPLETED → VALIDATED
                                                       ↘ CANCELLED
```

### Annexe D : Statuts des Factures

| Statut | Description |
|--------|-------------|
| ISSUED | Facture émise |
| PENDING | En attente de traitement |
| PARTIALLY_PAID | Payée partiellement |
| PAID | Payée intégralement |

### Annexe E : Liste des Analyses Laboratoire

1. NFS (Numération Formule Sanguine)
2. Glycémie à jeun
3. Bilan lipidique
4. TSH (Thyroid Stimulating Hormone)
5. CRP (Protéine C Réactive)
6. VS (Vitesse de Sédimentation)
7. Créatininémie
8. Bilan hépatique (ASAT / ALAT)
9. Ionogramme sanguin
10. Ferritinémie
11. Vitamine D
12. HbA1c (Hémoglobine glyquée)
13. Troponine
14. D-dimères
15. ECG (Électrocardiogramme)

### Annexe F : TVA Marocaine

Le système applique la TVA au taux standard marocain de **20 %**.

- Montant HT = Somme des lignes de facture
- Montant TVA = Montant HT × 0,20
- Montant TTC = Montant HT + Montant TVA

### Annexe G : Environnements de Test

| Environnement | URL Backend | URL Frontend | Base de données |
|---------------|-------------|--------------|-----------------|
| Local | http://localhost:8080 | http://localhost:4200 | MySQL local |
| Développement | https://dev-api.clinique-atlas.ma | https://dev.clinique-atlas.ma | MySQL Dev |
| Recette | https://staging-api.clinique-atlas.ma | https://staging.clinique-atlas.ma | MySQL Staging |
| Production | https://api.clinique-atlas.ma | https://clinique-atlas.ma | MySQL Production |

### Annexe H : Scénarios Complémentaires

**H.1 — Gestion des Patients Multiples**
- Un patient peut avoir plusieurs rendez-vous chez différents médecins
- L'historique complet est accessible depuis le dossier patient

**H.2 — Gestion des Congés**
- Un médecin peut être marqué comme indisponible
- Les créneaux ne sont pas proposés à la réservation

**H.3 — Urgences**
- Les patients urgents peuvent être prioritaires
- Création sans créneau prédéfini possible

**H.4 — Archivage**
- Dossiers > 5 ans archivables
- Factures soldées > 3 ans archivables

**H.5 — Réouverture de Dossier**
- Un dossier archivé peut être réouvert

### Annexe I : Critères d'Acceptation

1. Tous les cas de test de la Phase 11 (Seed Data) doivent passer à 100%
2. Le Parcours E2E (Phase 15) doit s'exécuter sans erreur
3. Aucun bug bloquant ou critique
4. Temps de réponse < 3s pour les requêtes courantes
5. Toutes les traductions i18n couvrent ≥ 90% des chaînes
6. Aucune faille de sécurité critique (OWASP Top 10)

### Annexe J : Signatures

| Rôle | Nom | Date | Signature |
|------|-----|------|-----------|
| Rédacteur QA | | | |
| Responsable Technique | | | |
| Chef de Projet | | | |
| MOA (Maîtrise d'Ouvrage) | | | |

### Annexe K : Sources des Données de Test

Les données de test sont générées automatiquement au démarrage de l'application par :

| Fichier | Rôle |
|---------|------|
| `projectSpringBoot/src/main/resources/db/migration/V5__fiscal_morocco.sql` | Profil fiscal & séquence de factures |
| `projectSpringBoot/src/main/resources/db/migration/V10__missing_tables_*.sql` | Tables manquantes (bill_payments, medicine_lots, notifications) |
| `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/DataSeeder.java` | 9 départements, 9 utilisateurs de base, profils médecins |
| `projectSpringBoot/src/main/java/com/hms/projectSpringBoot/security/DemoDataSeeder.java` | Données métier complètes (patients, rendez-vous, médicaments, factures, tests, prescriptions, etc.) |

**Pour réinitialiser les données :**
```sql
DROP DATABASE IF EXISTS hms;
CREATE DATABASE hms;
```
Redémarrer le backend → Flyway recrée les tables → Les seeders s'exécutent automatiquement.

---

*Clinique Atlas Santé — 12 Boulevard Mohammed VI, Casablanca, Maroc*
