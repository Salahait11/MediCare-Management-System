# Cahier de Test E2E — Projet HMS (Clinique Atlas Santé)
**Basé sur le seed massif `SEED-TEST-DATA-MASSIVE.sql`**

> **Prérequis :** Exécuter `SEED-TEST-DATA-MASSIVE.sql` après Flyway + DataSeeder.
> **Mot de passe commun :** `Demo@2026LocalOnly!` (variable `DEMO_PASSWORD`).
> **URL :** `http://localhost:4200`

---

## Comptes de test (tirés du seed)

| Rôle | Email | Nom | Département |
|------|-------|-----|-------------|
| ADMIN | `admin@clinique-atlas.ma` | Youssef El Amrani | — |
| ADMIN legacy | `admin@gmail.com` | Admin (legacy) | — |
| DOCTEUR | `dr.benali@clinique-atlas.ma` | Dr. Amina Benali | Cardiologie |
| DOCTEUR | `dr.alaoui@clinique-atlas.ma` | Dr. Karim Alaoui | Neurologie |
| DOCTEUR | `dr.mansouri@clinique-atlas.ma` | Dr. Leila Mansouri | Cardiologie |
| DOCTEUR | `dr.benjelloun@clinique-atlas.ma` | Dr. Hassan Benjelloun | Cardiologie |
| DOCTEUR | `dr.fassi@clinique-atlas.ma` | Dr. Nadia Fassi | Pédiatrie |
| DOCTEUR | `dr.belmahi@clinique-atlas.ma` | Dr. Rachid Belmahi | Orthopédie |
| DOCTEUR | `dr.kabbaj@clinique-atlas.ma` | Dr. Mehdi Kabbaj | Gastro-entérologie |
| DOCTEUR | `dr.chraibi@clinique-atlas.ma` | Dr. Adil Chraibi | Psychiatrie |
| DOCTEUR | `doctor@gmail.com` | Dr. Karim Alaoui | Neurologie |
| RÉCEPTION | `reception@clinique-atlas.ma` | Nadia Bennani | — |
| RÉCEPTION | `recep@gmail.com` | Nadia Bennani (legacy) | — |
| PHARMACIEN | `pharma@clinique-atlas.ma` | Sara Idrissi | — |
| LABORATOIRE | `labo@clinique-atlas.ma` | Hassan Tazi | — |
| PATIENT | `patient@clinique-atlas.ma` | Omar Chraibi | — |
| PATIENT | `patient2@clinique-atlas.ma` | Salma Ouazzani | — |
| 40 PATIENTS | `*@email.ma` (ex: ahmed.bouziane@email.ma) | Divers | — |

---

## PHASE 1 : Dashboard Admin & Configuration

### 1.1 Connexion Admin
1. Ouvrir `http://localhost:4200/login`
2. Email : `admin@clinique-atlas.ma`
3. Mot de passe : `Demo@2026LocalOnly!`
4. Cliquer **"Se connecter"**
   - **Attendu :** Redirection vers `/admin/dashboard`. Menu latéral complet : Dashboard, Utilisateurs, Départements, Fabricants, Médicaments, Factures, Configuration Fiscale.

### 1.2 Vérification Dashboard Admin
1. Le dashboard affiche les statistiques globales :
   - Nombre total de médecins (≥ 17)
   - Nombre total de patients (≥ 42)
   - Rendez-vous aujourd'hui (≥ 15)
   - Factures en attente (plusieurs)
2. Le graphique d'activité mensuelle est visible.
3. Les dernières notifications système s'affichent.

### 1.3 Configuration Fiscale (pré-remplie par Flyway V5)
1. Menu > **"Configuration Fiscale"**
2. **Attendu :** Les champs sont pré-remplis avec "Clinique Atlas Santé SARL", ICE `001234567000012`
3. Modifier le préfixe de facture : `FAC` → `FCT`
4. Sauvegarder → Toast "Configuration sauvegardée"

### 1.4 Gestion des Départements (déjà 19)
1. Menu > **"Départements"**
2. **Attendu :** Liste paginée avec 19 départements :
   - Cardiologie, Pédiatrie, Chirurgie générale, Neurologie, Orthopédie, Urgences, Maternité, Laboratoire, Pharmacie
   - Ophtalmologie, Dermatologie, Gastro-entérologie, Pneumologie, Rhumatologie, Psychiatrie, Endocrinologie, Néphrologie, Hématologie, Radiologie
3. Cliquer sur un département → Détails avec la liste des médecins associés.
4. Ajouter un département : `Médecine du Sport` → Sauvegarder → Apparaît dans la liste.

### 1.5 Gestion des Fabricants (15 laboratoires)
1. Menu > **"Fabricants"**
2. **Attendu :** 15 fabricants listés : Sotéria Maroc, Sanofi Maroc, Novartis Maroc, Pfizer Maroc, GSK Maroc, Cooper Maroc, Pharma 5, Steripharma, Bayer Maroc, AstraZeneca Maroc, Mylan Maroc, Biopharma Maroc, Laprophan Maroc, Pharmacie Centrale, Promopharm Maroc.
3. Ajouter un fabricant → Champs : Nom, Adresse, Contact, Email.
4. Modifier un fabricant → Sauvegarder → Toast de confirmation.

### 1.6 Gestion des Médicaments (49 médicaments)
1. Menu > **"Médicaments"**
2. **Attendu :** 49 médicaments listés avec nom, dosage, forme, prix, stock, fabricant :
   - Doliprane 500/1000mg, Efferalgan, Augmentin, Amoxicilline, Ibuprofène, Ventoline, Insuline, etc.
   - Vérifier les prix : Doliprane 500mg = 15 MAD, Augmentin 1g = 65 MAD, etc.
   - Vérifier les stocks : Doliprane 500mg = 500 unités, Aspirine = 700 unités.
3. Filtrer par fabricant : Sélectionner "Sanofi Maroc" → Seuls les médicaments Sanofi apparaissent.
4. Ajouter un médicament : `Vitamine C 1000mg`, comprimé effervescent, prix 35 MAD, stock 200, fabricant Biopharma Maroc → Sauvegarder.
5. Modifier le prix du Doliprane 500mg : 15 → 18 MAD → Sauvegarder.

### 1.7 Gestion des Utilisateurs (≥70 utilisateurs)
1. Menu > **"Utilisateurs"**
2. **Attendu :** Liste paginée, filtrable par rôle et département.
3. Filtrer par rôle = `DOCTOR` → Liste des 17 médecins avec leurs emails, téléphones, départements.
4. Filtrer par rôle = `PATIENT` → Liste des 42 patients avec CIN et numéro AMO.
5. Filtrer par département = `Cardiologie` → 3 médecins : Dr. Amina Benali, Dr. Leila Mansouri, Dr. Hassan Benjelloun.
6. Modifier le téléphone d'un patient : `ahmed.bouziane@email.ma` → `+212 612-000-001` → `+212 600-111-222` → Sauvegarder.
7. Menu > **"Déconnexion"**

---

## PHASE 2 : Workflow Réception — Gestion des Rendez-vous

### 2.1 Connexion Réceptionniste
1. Login : `reception@clinique-atlas.ma` / `Demo@2026LocalOnly!`
2. **Attendu :** Dashboard Réception avec :
   - Widget **"Aujourd'hui"** : Timeline des RDVs du jour, statistiques (total, PENDING, ARRIVED, COMPLETED, LATE).
   - Icône cloche (notifications) avec badge rouge.
   - Chaque RDV dans la timeline : heure, nom patient, statut (badge coloré), médecin.

### 2.2 Vérification Widget Aujourd'hui
1. **Attendu :** La timeline affiche ~15 rendez-vous aujourd'hui avec différents statuts.
2. Les statuts visibles incluent : CONFIRMED (bleu), PENDING (orange), ARRIVED (vert), COMPLETED (gris).
3. Les badges de statut sont corrects :
   - CONFIRMED → fond `#e0f2fe`, texte `#0369a1`
   - ARRIVED → fond `#dcfce7`, texte `#166534`
   - PENDING → fond `#fef3c7`, texte `#92400e`
4. Le compteur "Rendez-vous aujourd'hui" indique `15` ou plus.

### 2.3 Vérification Notifications
1. Cliquer sur l'icône **cloche**.
2. **Attendu :** Le panneau déroulant affiche :
   - `"X nouveau(x) rendez-vous à confirmer"` (compte PENDING du jour)
   - `"X patient(s) en retard aujourd'hui"` (RDV passés non marqués ARRIVED)
   - `"X rendez-vous aujourd'hui · Y terminés"` (résumé journalier)
   - Liste des RDV individuels avec nom, heure, type
3. Cliquer **"Tout marquer lu"** → Le badge rouge disparaît.
4. Cliquer sur un RDV individuel → Redirection vers la page des rendez-vous avec le filtre approprié.

### 2.4 Consultation de l'Agenda du Médecin
1. Menu > **"Agenda du Médecin"**
2. Sélectionner un médecin dans la liste déroulante (ex: Dr. Leila Mansouri).
3. **Attendu :** FullCalendar s'affiche avec :
   - Vue mensuelle par défaut.
   - Les RDV du médecin colorés par statut (bleu = CONFIRMED, vert = ARRIVED, orange = PENDING, gris = COMPLETED, rouge = CANCELLED).
   - Navigation prev/next pour changer de mois.
   - Boutons pour basculer entre vue Mois/Semaine/Jour.
4. Basculer en vue **Semaine** → La grille horaire (08:00-20:00) avec créneaux de 30 min s'affiche.
5. Cliquer sur un RDV → Dialogue de détail avec nom patient, téléphone, statut, motif.
6. Filtrer par statut : Cliquer sur "Arrivés" → Seuls les RDV ARRIVED apparaissent.

### 2.5 Création d'un Rendez-vous Patient
1. Menu > **"Rendez-vous"** > **"Nouveau RDV"**
2. Sélectionner un patient existant : chercher `ahmed.bouziane@email.ma` ou `patient@clinique-atlas.ma`
   - Si le patient n'a pas de compte → option "Nouveau patient" avec formulaire d'inscription rapide.
3. Remplir :
   - Département : `Cardiologie`
   - Médecin : `Dr. Leila Mansouri`
   - Date : `@TODAY` (aujourd'hui)
   - Heure : `11:00`
   - Motif : `Douleur thoracique'
4. Cliquer **"Confirmer"**
   - **Attendu :** RDV créé avec statut `PENDING`. Apparaît dans la liste et dans l'agenda du médecin.

### 2.6 Changement de Statut d'un RDV (Check-in)
1. Dans la liste des rendez-vous, filtrer par statut `PENDING`.
2. Ouvrir le RDV de `Omar Chraibi` (patient@clinique-atlas.ma).
3. Changer le statut `PENDING` → `CONFIRMED`. Sauvegarder.
4. **Attendu :** Le badge passe au bleu. Le RDV est réservé dans l'agenda.
5. Simuler l'arrivée du patient : `CONFIRMED` → `ARRIVED`. Sauvegarder.
6. **Attendu :** Badge vert. Le dashboard docteur montre le patient comme arrivé.
7. **Notification :** La cloche doit maintenant afficher `"Omar Chraibi est arrivé (XX:XX)"`.

---

## PHASE 3 : Dashboard Médecin & Consultation

### 3.1 Connexion Docteur Cardiologue
1. Login : `dr.mansouri@clinique-atlas.ma` / `Demo@2026LocalOnly!`
2. **Attendu :** Dashboard Médecin avec :
   - Widget **"Aujourd'hui"** : TLimeline des RDVs du jour pour Dr. Leila Mansouri UNIQUEMENT.
   - Statistiques personnelles : total patients, arrivés, en retard.
   - Pas de selector de médecin (le docteur voit directement son agenda).

### 3.2 Agenda Médecin (auto-sélectionné)
1. Menu > **"Agenda du Médecin"**
2. **Attendu :** Aucun sélecteur de médecin visible (contrairement à la réception). Le nom "Dr. Leila Mansouri – Mon agenda" s'affiche.
3. FullCalendar montre UNIQUEMENT les RDV de Dr. Mansouri.
4. Les filtres par statut sont fonctionnels.

### 3.3 Consultation d'un Patient Arrivé
1. Menu > **"Mes Rendez-vous"** → Liste filtrée sur Dr. Mansouri.
2. Repérer un patient avec statut `ARRIVED` (ex: Omar Chraibi si check-in fait en phase 2).
3. Cliquer sur l'icône **Dossier/Ouvrir**.
4. **Attendu :** Page de consultation avec onglets :
   - **Informations patient** : nom, email, téléphone, CIN, AMO, adresse.
   - **Diagnostics** : historique des diagnostics précédents.
   - **Prescriptions** : historique des ordonnances.
   - **Tests** : demandes de tests et résultats.
   - **Factures** : historique des factures.

### 3.4 Ajout d'un Diagnostic
1. Onglet **"Diagnostics"** > **"Ajouter un diagnostic"**
2. Remplir :
   - Test Date : aujourd'hui
   - Résultat : `Hypertension artérielle stade 1, TA = 145/95 mmHg`
   - Prix : `250`
3. **Attendu :** Diagnostic créé et visible dans l'historique du patient.

### 3.5 Prescription Médicamenteuse
1. Onglet **"Prescriptions"** > **"Nouvelle Ordonnance"**
2. Ajouter un médicament :
   - Chercher : `Amoxicilline` → Sélectionner `Amoxicilline 500mg`
   - Instructions : `1 gélule 3x/jour pendant 7 jours`
   - Ajouter un deuxième : `Doliprane 1000mg`, `1 comprimé si fièvre > 38°C`
3. Ajouter des notes : `Traitement angine bactérienne`
4. **Attendu :** Ordonnance créée, visible dans l'historiel. Le pharmacien verra la prescription en attente.

### 3.6 Demande de Test Laboratoire
1. Onglet **"Tests"** > **"Demander un test"**
2. Type de test : `NFS (Numération Formule Sanguine)`
3. Instructions : `Urgent — patient fébrile`
4. **Attendu :** Test créé avec statut `PENDING`. Visible dans le module laboratoire.

### 3.7 Facturation de la Consultation
1. Onglet **"Factures"** > **"Générer une facture"**
2. Montant HT : `300` MAD
3. TVA : `20%` → Total TTC = `360` MAD
4. **Attendu :** Facture créée avec statut `PENDING`. Visualisable et imprimable en PDF.

### 3.8 Clôture de la Consultation
1. Revenir à la liste des rendez-vous.
2. Changer le statut du RDV : `ARRIVED` → `COMPLETED`.
3. **Attendu :** Badge gris "Terminé". Le compteur du dashboard s'actualise.

---

## PHASE 4 : Laboratoire — Exécution des Tests

### 4.1 Connexion Laborantin
1. Login : `labo@clinique-atlas.ma` / `Demo@2026LocalOnly!`
2. **Attendu :** Dashboard Laboratoire avec :
   - Demandes de tests en attente (statut PENDING).
   - Tests récents traités.
   - Statistiques : total aujourd'hui, en attente, complétés.

### 4.2 Traitement d'une Demande de Test
1. Menu > **"Demandes de Tests"**
2. **Attendu :** La demande NFS pour le patient (créée en phase 3) apparaît avec statut `PENDING`.
3. Cliquer **"Traiter"**.
4. Remplir :
   - Résultat : `GR: 5.2M/µL, GB: 7800/µL, Hb: 14.2g/dL, Plaquettes: 250000/µL`
   - Interprétation : `Hémogramme normal. Pas de signe d'infection.`
   - Sample ID : `LAB-2026-00042`
5. Changer statut → `COMPLETED`. Sauvegarder.
6. **Attendu :** Le rapport est généré avec la date du jour. Le médecin peut le consulter.

### 4.3 Génération de Rapport
1. Menu > **"Rapports"** (Reports)
2. **Attendu :** La liste des rapports inclut le nouveau rapport NFS.
3. Ouvrir le rapport → Détails complets : résultats, interprétation, date, patient.
4. Les 25 rapports pré-seedés sont également listés avec des patients et tests variés.

---

## PHASE 5 : Pharmacie — Dispensation

### 5.1 Connexion Pharmacien
1. Login : `pharma@clinique-atlas.ma` / `Demo@2026LocalOnly!`
2. **Attendu :** Dashboard Pharmacie avec :
   - Ordonnances en attente.
   - Alertes de stock faible (si stock < 100).
   - Statistiques : ordonnances du jour, médicaments délivrés.

### 5.2 Validation d'une Ordonnance
1. Menu > **"Ordonnances en attente"**
2. **Attendu :** L'ordonnance créée en phase 3 apparaît (Amoxicilline + Doliprane pour patient).
3. Cliquer **"Délivrer"**
4. Vérification du stock :
   - Amoxicilline 500mg : stock actuel (ex: 400) → décrémenté de 21 (3x7) → `379`
   - Doliprane 1000mg : stock actuel (ex: 300) → décrémenté → correct
5. Cliquer **"Facturer"**
6. **Attendu :** Facture de type PHARMACY créée :
   - Amoxicilline 500mg × 21 = 735 MAD
   - Doliprane 1000mg × 1 boîte (20 comprimés) = 22 MAD
   - Total TTC ≈ 757 MAD

### 5.3 Gestion de Stock
1. Menu > **"Médicaments"** (vue pharmacien)
2. **Attendu :** Les stocks sont mis à jour.
3. Identifier un médicament avec stock bas (< 50) → Insuline Rapide = 60, Xarelto = 80.
4. Ajouter du stock : Xarelto → +20 → stock passe à 100.
5. **Attendu :** Historique des mouvements de stock tracé.

---

## PHASE 6 : Paiement & Facturation

### 6.1 Connexion Réceptionniste (Caisse)
1. Login : `reception@clinique-atlas.ma`
2. Menu > **"Factures"** (Billing)

### 6.2 Consultation des Factures
1. **Attendu :** Liste paginée avec 40 factures pré-seedées + nouvelles factures.
2. Filtrer par patient : chercher le patient de la consultation précédente.
3. **Attendu :** Deux factures PENDING visibles :
   - Facture consultation : 360 MAD (300 HT + 60 TVA)
   - Facture pharmacie : montant calculé

### 6.3 Encaissement
1. Ouvrir la facture consultation.
2. Cliquer **"Payer"**
3. Montant payé : `360` MAD.
4. Mode de paiement : `Espèces` (ou `Carte`)
5. **Attendu :** Statut → `PAID`. La date de paiement est enregistrée.
6. Ouvrir la facture pharmacie. Payer de la même façon.

### 6.4 Génération PDF Fiscal
1. Cliquer sur l'icône **PDF** sur une facture PAYÉE.
2. **Attendu :** Le document PDF téléchargé contient :
   - En-tête : "Clinique Atlas Santé SARL"
   - ICE : `001234567000012`
   - Numéro de facture unique (format FAC-YYYY-NNNNN)
   - Nom du patient, date
   - Détail : Montant HT, TVA (20%), Montant TTC
   - Bas de page : mentions légales configurées
3. Vérifier que le PDF s'ouvre correctement dans le navigateur.

### 6.5 Note de Crédit
1. Sélectionner une facture PAYÉE.
2. Cliquer **"Note de crédit"**
3. **Attendu :** Une facture de type `CREDIT_NOTE` est créée avec le montant en négatif.
4. La facture originale reste PAYÉE mais avec une référence à la note de crédit.

---

## PHASE 7 : Tests Multi-Docteurs & Filtres Avancés

### 7.1 Vérification Isolation par Médecin
1. Login `dr.alaoui@clinique-atlas.ma` (Dr. Karim Alaoui, Neurologie)
2. Menu > **"Agenda du Médecin"**
3. **Attendu :** Seuls les RDV de Neurologie apparaissent. Aucun RDV de Cardiologie visible.
4. Menu > **"Mes Rendez-vous"** → Liste filtrée sur Dr. Alaoui uniquement.
5. Déconnexion.

### 7.2 Login Dr. Pédiatre
1. Login `dr.fassi@clinique-atlas.ma` (Dr. Nadia Fassi, Pédiatrie)
2. **Attendu :** Dashboard avec ses propres statistiques.
3. Agenda : RDV pédiatrie uniquement.

### 7.3 Test Filtres Agenda
1. Login `reception@clinique-atlas.ma`
2. Menu > **"Agenda du Médecin"**
3. Sélectionner `Dr. Hassan Benjelloun` (Cardiologie)
4. Tester chaque filtre de statut :
   - `Tous` → Tous les RDV visibles
   - `Confirmés` → Uniquement les bleus
   - `En attente` → Uniquement les oranges
   - `Arrivés` → Uniquement les verts
   - `Terminés` → Uniquement les gris
   - `Annulés` → Uniquement les rouges
5. **Attendu :** Le compteur `"X rendez-vous"` se met à jour à chaque filtre.
6. Basculer entre vues Mois / Semaine / Jour :
   - Mois : vue globale du mois
   - Semaine : créneaux 08:00-20:00
   - Jour : vue détaillée heure par heure

---

## PHASE 8 : Notifications Temps Réel

### 8.1 Vérification Polling Notifications
1. Login `reception@clinique-atlas.ma`
2. Ouvrir le panneau de notifications (icône cloche).
3. Noter le nombre de notifications non lues.
4. Créer un nouveau RDV (étape 2.5).
5. Attendre ~60 secondes (ou rafraîchir).
6. **Attendu :** Le badge rouge s'incrémente. La nouvelle notification `"[Patient] — demande de RDV en attente (HH:MM)"` apparaît.

### 8.2 Marquer comme Lu / Dismiss
1. Cliquer sur une notification individuelle → `[Dismiss]`
2. **Attendu :** La notification disparaît du panneau. Le compteur décrémente.
3. Cliquer **"Tout marquer lu"** → Toutes les notifications disparaissent. Badge rouge à zéro.

### 8.3 Notification Arrivée Patient
1. Login `dr.mansouri@clinique-atlas.ma`
2. Vérifier la cloche → Notifications de type `"[Patient] est arrivé (HH:MM)"` ou `"Patient arrivé : [Nom] (HH:MM)"`.
3. **Attendu :** Le médecin voit en temps réel (polling 60s) quand un patient est marqué ARRIVED.

---

## PHASE 9 : Tests Multi-Langue (i18n)

### 9.1 Bascule Anglais
1. Login `admin@clinique-atlas.ma`
2. Menu utilisateur > Changer la langue en **English**
3. **Attendu :** L'ensemble de l'interface passe en anglais :
   - Menu : Dashboard, Users, Departments, Appointments, Billing, etc.
   - Boutons : "Save", "Cancel", "Delete", "Add"
   - Calendrier : "Today", "Month", "Week", "Day"
   - Notifications : texte en anglais
   - Factures : PDF avec mentions en anglais (si configuré)

### 9.2 Vérification Cohérence
1. Naviguer dans chaque module.
2. **Attendu :** Pas de texte français résiduel (sauf données utilisateur).
3. Les dates sont formatées en anglais (Monday, January...).
4. Les messages de validation (toasts) sont en anglais.
5. Revenir en français → Tout repasse en français instantanément.

---

## PHASE 10 : Tests Sécurité & Intégrité

### 10.1 Contrôle d'Accès par Rôle
1. Login `patient@clinique-atlas.ma` (Omar Chraibi)
2. **Attendu :** Menu limité :
   - Dashboard patient
   - Prendre RDV
   - Mes Rendez-vous
   - Mes Factures
   - Mes Ordonnances (lecture seule)
3. Tenter d'accéder à `/admin/dashboard` → **Forbidden** (redirection ou 403).
4. Tenter d'accéder à `/appointment-list` → **Forbidden**.
5. Déconnexion.

### 10.2 Prise de RDV Patient
1. Login `patient@clinique-atlas.ma` (Omar Chraibi)
2. Menu > **"Prendre un Rendez-vous"**
3. Sélectionner :
   - Département : `Neurologie`
   - Médecin : `Dr. Karim Alaoui`
   - Date : demain
   - Heure : `14:30`
   - Motif : `Maux de tête chroniques`
4. Confirmer → Statut `PENDING`. Visible dans "Mes Rendez-vous".

### 10.3 Unicité Email
1. Menu > **"S'inscrire"** (Register)
2. Email : `admin@clinique-atlas.ma` (déjà existant)
3. **Attendu :** Message d'erreur : "Cet email est déjà utilisé."

### 10.4 Authentification Invalide
1. Login avec email inexistant : `inconnu@test.com` / n'importe quel mot de passe
2. **Attendu :** Message "Email ou mot de passe incorrect"
3. Login avec mauvais mot de passe : `reception@clinique-atlas.ma` / `wrongpassword`
4. **Attendu :** Message d'erreur identique (pas de fuite d'information).

### 10.5 Vérification Loisirs (Admin)
1. Login `admin@clinique-atlas.ma`
2. Menu > **"Utilisateurs"**
3. Supprimer un patient qui n'a pas de RDV → Confirmation → Supprimé.
4. **Attendu :** Le patient disparaît de la liste. Les profils associés (patient_profiles) sont supprimés en cascade.
5. Tenter de supprimer un docteur qui a des RDV → **Attendu :** Soit refus (contrainte FK), soit confirmation avec avertissement.

---

## PHASE 11 : Tests de Données Pré-seedées (Validation du Seed)

### 11.1 Vérification Nombre d'Enregistrements
Exécuter les requêtes suivantes (ou via l'interface admin) :

| Table | Attendu |
|-------|---------|
| departments | ≥ 19 |
| users | ≥ 70 |
| patients | ≥ 42 |
| doctors | ≥ 17 |
| nurses | ≥ 5 |
| pharmacists | ≥ 4 |
| lab_staff | ≥ 3 |
| receptionists | ≥ 4 |
| appointments | ≥ 132 |
| bills | ≥ 40 |
| medicines | ≥ 49 |
| manufacturers | ≥ 15 |
| prescriptions | ≥ 30 |
| diagnostics | ≥ 30 |
| tests | 20 |
| reports | ≥ 25 |

### 11.2 Vérification Relations
1. Un médecin (`dr.benjelloun@clinique-atlas.ma`) a un `DoctorProfile` avec degree et speciality.
2. Un patient (`ahmed.bouziane@email.ma`) a un `PatientProfile` avec CIN et AMO.
3. Une prescription a au moins un médicament lié.
4. Une facture a au moins un médicament lié (via `bills_medicine_list`).
5. Un rapport est lié à un patient et un test existants.

### 11.3 Vérification Dates Rendez-vous
1. Filtrer RDV par date = aujourd'hui → Au moins 15 RDV visibles.
2. Filtrer RDV par date = demain → Au moins 12 RDV.
3. Filtrer RDV par statut = COMPLETED → Nombre significatif (RDV des jours passés).
4. Filtrer RDV par statut = CANCELLED → Au moins quelques RDV annulés.
5. Filtrer RDV par médecin = `Dr. Amina Benali` → Ses RDV répartis sur plusieurs dates.

---

## PHASE 12 : Responsive & UI/UX

### 12.1 Test Mobile (480px)
1. Ouvrir les DevTools > Mode responsive > 375×812 (iPhone).
2. Vérifier que le menu latéral se rétracte en hamburger.
3. **Attendu :**
   - La page agenda empile les éléments verticalement.
   - Les filtres chips passent sur plusieurs lignes.
   - Le calendrier est scrollable.
   - Les dialogues sont en pleine largeur (`90vw`).
   - Les tableaux sont scrollables horizontalement.
   - La cloche de notification reste accessible.

### 12.2 Test Tablette (768px)
1. Basculer en 768×1024.
2. **Attendu :** Mise en page adaptative, pas de débordement.
3. Tous les boutons et formulaires restent utilisables.

### 12.3 Animations
1. Naviguer entre les pages → Les transitions `fade-in` sont fluides.
2. Ouvrir le dialogue RDV → Animation d'ouverture/fermeture.
3. Survoller un événement FullCalendar → Légère élévation (`translateY(-2px)`).
4. Cliquer sur un chip de filtre → Transition de couleur instantanée.

---

## PHASE 13 : Tests de Charge et Performance

### 13.1 Temps de Chargement
1. Mesurer le temps de chargement du dashboard admin (< 2s).
2. Mesurer le temps de chargement de l'agenda avec 132 RDV (< 3s).
3. Mesurer le temps de chargement de la liste des 49 médicaments (< 2s).

### 13.2 Pagination
1. Menu > **"Factures"** (40 factures) → Pagination active.
2. Naviguer page 1 → 2 → Retour page 1.
3. **Attendu :** Les données se chargent rapidement, pas de double appel API.

### 13.3 Recherche/Filtres
1. Dans la liste des médicaments, filtrer par nom : `Doli` → Autocomplétion fonctionnelle, résultats filtrés en temps réel.
2. Dans la liste des utilisateurs, filtrer par rôle + département combinés.

---

## PHASE 14 : Tests de Résilience Backend

### 14.1 Validation des Endpoints API
Ouvrir le Swagger UI (`http://localhost:8080/swagger-ui.html`) ou Postman :

1. `GET /api/appointments/count` → Retourne le nombre total de RDV (≥ 132).
2. `GET /api/appointments/getAppointmentsByDoctorId?doctorId=X` → Retourne les RDV du médecin X.
3. `GET /api/bills/stats` → Retourne les statistiques de facturation.
4. `GET /api/medicines/low-stock?threshold=100` → Retourne les médicaments avec stock < 100.

### 14.2 Contrainte d'Intégrité
1. Tenter `DELETE /api/departments/1` (Cardiologie, avec médecins associés).
   - **Attendu :** Erreur 409 Conflict ou message "Impossible de supprimer : département non vide".

### 14.3 Validation des Données
1. `POST /api/users` avec email invalide → Erreur 400 Bad Request.
2. `POST /api/appointments` avec date passée → Erreur 400 ou validation côté frontend.
3. `POST /api/bills` avec montant négatif → Erreur 400.

---

## PHASE 15 : Parcours Complet de Bout en Bout (Golden Path)

Ce test valide un parcours utilisateur complet et réaliste :

### Étape 1 — Nouveau patient s'inscrit
1. Déconnecté > **"S'inscrire"**
2. Nom : `Ibrahim El Mansour`, Email : `ibrahim@test.ma`, Tél : `0600000123`
3. Mot de passe : `Test@1234`
4. → Redirigé vers login.

### Étape 2 — Patient prend un RDV
1. Login `ibrahim@test.ma` / `Test@1234`
2. Prendre RDV : Dr. Leila Mansouri, Demain 09:00, "Bilan cardiaque"
3. → Statut PENDING. Déconnexion.

### Étape 3 — Réception confirme le RDV
1. Login `reception@clinique-atlas.ma`
2. Notification cloche → badge > 0.
3. Liste RDV → Confirmer Ibrahim → CONFIRMED.

### Étape 4 — Patient arrive à la clinique
1. Marquer Ibrahim comme ARRIVED.
2. Notification → Dr. Mansouri voit l'arrivée.

### Étape 5 — Docteur consulte
1. Login `dr.mansouri@clinique-atlas.ma`
2. Ouvrir dossier Ibrahim.
3. Diagnostic : `Bilan cardiaque normal. TA 12/8.`
4. Prescription : `Aspirine 100mg, 1/jour à vie`
5. Test : `ECG de contrôle dans 6 mois`
6. Facture : 350 MAD
7. RDV → COMPLETED. Déconnexion.

### Étape 6 — Labo traite le test
1. Login `labo@clinique-atlas.ma`
2. Traiter la demande ECG → Résultat : `Normal`.
3. Rapport généré. Déconnexion.

### Étape 7 — Pharmacie délivre
1. Login `pharma@clinique-atlas.ma`
2. Ordonnance Ibrahim → Délivrer Aspirine.
3. Stock Aspirine : 700 → 699.
4. Facture pharmacie générée. Déconnexion.

### Étape 8 — Paiement final
1. Login `reception@clinique-atlas.ma`
2. Factures Ibrahim → Payer consultation (350) + pharmacie.
3. PDF généré → Vérifier ICE, TVA, Total.
4. → Tout est PAYÉ. FIN.

---

## Résumé des Critères de Succès

- **100% des étapes** exécutables sans erreur.
- **Tous les comptes** se connectent avec `Demo@2026LocalOnly!`.
- **Aucune erreur 500** dans la console navigateur ou les logs backend.
- **Aucune fuite de données** inter-utilisateurs (isolation par tenant et par médecin).
- **Aucune faille de sécurité** (IDOR, bypass de rôle, injection).
- **PDF fiscaux** conformes à la législation marocaine (ICE, TVA, numérotation).
- **Internationalisation** complète FR/EN sans texte dur codé.
- **Temps de réponse** < 3s pour toutes les pages avec les données seedées.
- **Responsive** : navigation possible sur mobile et tablette.

---

## Annexes

### A. Commandes Utiles

```bash
# Lancer le seed
docker exec -i hms-mysql mysql -uroot hms < docs/SEED-TEST-DATA-MASSIVE.sql

# Voir les logs backend
docker logs hms-backend -f

# Voir les logs frontend
docker logs hms-frontend -f

# Accéder MySQL
docker exec -it hms-mysql mysql -uroot hms

# Compter les enregistrements
SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'appointments', COUNT(*) FROM appointments
UNION ALL SELECT 'bills', COUNT(*) FROM bills;
```

### B. Mots de Passe par Rôle

| Rôle | Email | Mot de passe |
|------|-------|-------------|
| ADMIN | admin@clinique-atlas.ma | Demo@2026LocalOnly! |
| ADMIN | admin@gmail.com | Demo@2026LocalOnly! |
| DOCTEUR | dr.benali@clinique-atlas.ma | Demo@2026LocalOnly! |
| RÉCEPTION | reception@clinique-atlas.ma | Demo@2026LocalOnly! |
| PHARMACIEN | pharma@clinique-atlas.ma | Demo@2026LocalOnly! |
| LABORATOIRE | labo@clinique-atlas.ma | Demo@2026LocalOnly! |
| PATIENT | patient@clinique-atlas.ma | Demo@2026LocalOnly! |
| PATIENT | Tous les *@email.ma | Demo@2026LocalOnly! |

### C. Tables du Seed et Volumes Attendus

```
departments    ≥ 19
users          ≥ 70
doctor_profiles ≥ 17
patient_profiles ≥ 42
nurse_profiles ≥ 5
manufacturers  ≥ 15
medicines      ≥ 49
appointments   ≥ 132
bills          ≥ 40
prescriptions  ≥ 30
diagnostics    ≥ 30
tests          = 20
reports        ≥ 25
bills_medicine_list ≥ 90
```

---

**FIN DU CAHIER DE TEST E2E**
*Document généré pour le projet HMS — Clinique Atlas Santé*
