# Cahier de Test E2E (End-to-End) Ultra-Détaillé : Projet HMS
**Niveau de détail : QA (Quality Assurance) - Pas à pas.**

Ce document est le guide définitif pour valider **100% de l'application (Frontend + Backend)**. Suivez chaque étape exactement comme décrit. Si le comportement attendu ne se produit pas, cela indique un bug à corriger.

---

## 🛠️ PHASE 1 : Initialisation par l'Administrateur (Setup)
*Validation du module Admin, gestion des rôles et configuration fiscale.*

### Étape 1.1 : Connexion Admin
1. Naviguer sur `http://localhost:4200/login` (ou l'URL de production).
2. Saisir l'Email : `admin@demo.com`.
3. Saisir le Mot de passe : Le mot de passe par défaut.
4. Cliquer sur **"Se connecter"**.
   - *Attendu :* Redirection vers le Dashboard Admin (`/admin/dashboard`). Le menu latéral affiche toutes les options (Users, Departments, Fiscal, etc.).

### Étape 1.2 : Configuration de la Clinique
1. Dans le menu, cliquer sur **"Configuration Fiscale"** (ou Fiscal/Settings).
2. Saisir les informations légales :
   - Nom : `Clinique Atlas Santé`
   - ICE : `001122334455667`
   - IF (Identifiant Fiscal) : `99887766`
   - TVA par défaut : `20`
3. Cliquer sur **"Sauvegarder"**.
   - *Attendu :* Toast "Configuration sauvegardée". Ces données apparaîtront sur les factures PDF.

### Étape 1.3 : Création de la structure médicale
1. Cliquer sur **"Départements"** > **"Ajouter un département"**.
   - Nom : `Cardiologie`
   - Description : `Maladies du cœur et des vaisseaux`.
   - Cliquer sur **"Sauvegarder"**.
2. Cliquer sur **"Fabricants"** (Manufacturers) > **"Ajouter"**.
   - Nom : `Sanofi Maroc`.
3. Cliquer sur **"Médicaments"** (Medicines) > **"Ajouter"**.
   - Nom : `Doliprane 1000mg`
   - Fabricant : Sélectionner `Sanofi Maroc` dans la liste déroulante.
   - Prix Unitaire : `50`
   - Quantité en stock : `100`.
   - Cliquer sur **"Sauvegarder"**.

### Étape 1.4 : Recrutement de l'équipe (Création d'utilisateurs)
1. Aller dans **"Utilisateurs"** (Users/Staff) > **"Ajouter un utilisateur"**.
   - *Créer le Médecin :* Nom=`Dr. Youssef`, Email=`doctor@demo.com`, Role=`DOCTOR`, Département=`Cardiologie`.
   - *Créer la Réceptionniste :* Nom=`Fatima`, Email=`reception@demo.com`, Role=`RECEPTIONIST`.
   - *Créer le Labo :* Nom=`Karim`, Email=`lab@demo.com`, Role=`LAB`.
   - *Créer le Pharmacien :* Nom=`Sara`, Email=`pharma@demo.com`, Role=`PHARMACIST`.
2. Déconnexion (Bouton **Logout** en haut à droite).

---

## 📱 PHASE 2 : Expérience Patient & Prise de RDV
*Validation de l'inscription publique, sécurité JWT et module de RDV.*

### Étape 2.1 : Inscription d'un nouveau patient
1. Depuis la page d'accueil (déconnecté), cliquer sur **"S'inscrire"** (Register).
2. Remplir le formulaire :
   - Prénom/Nom : `Jean Dupont`
   - Email : `jean@patient.com`
   - Mot de passe : `Password123!`
   - Téléphone : `0600000000`
3. Cliquer sur **"Créer un compte"**.
   - *Attendu :* Redirection vers la page de login. Le backend a forcé le rôle `PATIENT`.

### Étape 2.2 : Prise de Rendez-vous
1. Se connecter avec `jean@patient.com`.
2. Sur le tableau de bord patient, cliquer sur **"Prendre un Rendez-vous"** (Book Appointment).
3. Remplir le formulaire de RDV :
   - Département : Sélectionner `Cardiologie`.
   - Médecin : La liste doit afficher `Dr. Youssef`. Le sélectionner.
   - Date : Choisir la date de demain.
   - Heure : `10:00`.
   - Motif : `Douleur thoracique récurrente`.
4. Cliquer sur **"Confirmer le RDV"**.
   - *Attendu :* Le RDV apparaît dans la liste "Mes Rendez-vous" avec le statut **PENDING** (En attente).
5. Déconnexion.

---

## 🏥 PHASE 3 : Le Triage (Accueil Réceptionniste)
*Validation du workflow d'accueil.*

### Étape 3.1 : Confirmation du RDV
1. Se connecter avec `reception@demo.com`.
2. Aller dans **"Gestion des Rendez-vous"** (Appointments).
3. Dans la liste, repérer le RDV de Jean Dupont (Statut `PENDING`).
4. Cliquer sur l'icône **Éditer** (Crayon).
5. Changer le statut pour **CONFIRMED** (Le patient a répondu au téléphone).
6. Le lendemain (simulé), changer le statut pour **ARRIVED** (Le patient est physiquement dans la salle d'attente).
   - *Attendu :* La ligne du tableau passe en vert ou affiche le badge "Arrivé".
7. Déconnexion.

---

## 🩺 PHASE 4 : Le Cœur Médical (Docteur)
*Validation du dossier patient, ordonnance, demande de test et facturation d'acte.*

### Étape 4.1 : La Consultation
1. Se connecter avec `doctor@demo.com`.
2. Dans le Dashboard, la carte "Rendez-vous du jour" doit afficher `1`.
3. Aller dans **"Mes Rendez-vous"**. Seuls les RDV assignés au Dr. Youssef doivent apparaître.
4. Cliquer sur l'icône **Dossier/Ouvrir** sur la ligne de Jean Dupont (Statut ARRIVED).
   - *Attendu :* La page de consultation s'ouvre avec l'historique du patient.

### Étape 4.2 : Le Diagnostic
1. Dans l'onglet **Diagnostics**, cliquer sur "Ajouter".
2. Remplir : Maladie = `Angine de poitrine légère`, Symptômes = `Palpitations et douleur au bras`, Tension = `14/9`. Sauvegarder.

### Étape 4.3 : L'Ordonnance (Prescription)
1. Passer à l'onglet **Prescriptions**. Cliquer sur "Nouvelle Ordonnance".
2. Ajouter un médicament : Taper "Doli..." et sélectionner `Doliprane 1000mg` dans l'autocomplétion.
3. Posologie : `1 comprimé matin et soir pendant 5 jours`. Sauvegarder.

### Étape 4.4 : Demande de Test Laboratoire
1. Passer à l'onglet **Tests/Labo**. Cliquer sur "Demander un test".
2. Type de test : `Prise de sang complète (NFS)`. Urgence : `Normale`. Sauvegarder.

### Étape 4.5 : Facturation de la consultation
1. Passer à l'onglet **Facturation** (Billing). Cliquer sur "Générer une facture de consultation".
2. Saisir le montant HT des honoraires : `300`.
3. Le système applique la TVA (20%) -> Total TTC = `360 MAD`.
4. Cliquer sur **Générer**.
   - *Attendu :* Une facture de type `CONSULTATION` est créée, statut = `PENDING`.
5. Changer le statut du RDV à **COMPLETED**. Déconnexion.

---

## 🩸 PHASE 5 : Le Laboratoire (Exécution du Test)
*Validation de la gestion des rapports médicaux.*

1. Se connecter avec `lab@demo.com`.
2. Aller dans **"Demandes de Tests"** (Reports/Tests).
3. Repérer la demande "Prise de sang complète" pour Jean Dupont. Statut : `PENDING`.
4. Cliquer sur **Traiter**.
5. Remplir le champ Résultat : `Cholestérol légèrement élevé. Reste normal.`
6. *(Test)* : Uploader un fichier PDF fictif en pièce jointe.
7. Changer le statut en **COMPLETED** (ou DELIVERED) et Sauvegarder.
8. Déconnexion.

---

## 💊 PHASE 6 : La Pharmacie
*Validation de l'inventaire et des factures pharmacie.*

1. Se connecter avec `pharma@demo.com`.
2. Aller dans **"Ordonnances en attente"**.
3. Ouvrir l'ordonnance de Jean Dupont. Elle indique "Doliprane 1000mg".
4. Cliquer sur **"Délivrer et Facturer"**.
5. Le système crée automatiquement une facture de type `PHARMACY`.
   - *Vérification mathématique :* Prix unitaire (50) + TVA (si applicable) = `50 MAD`.
6. Le stock de Doliprane doit passer de `100` à `99`.
7. Déconnexion.

---

## 💳 PHASE 7 : Le Paiement (Caisse / Réception)
*Validation de la consolidation fiscale.*

1. Se connecter avec `reception@demo.com`.
2. Aller dans **"Factures"** (Billing).
3. Filtrer par le nom du patient `Jean Dupont` et le statut `PENDING`.
4. Deux factures doivent apparaître :
   - Facture Consultation : `360 MAD`
   - Facture Pharmacie : `50 MAD`
5. **Encaisser la consultation** :
   - Cliquer sur Payer. Entrer `360` dans "Montant payé" (Amount Paid).
   - Cliquer sur Valider. Le statut passe à **PAID**.
6. **Encaisser la pharmacie** :
   - Cliquer sur Payer. Entrer `50` dans "Montant payé".
   - Cliquer sur Valider. Le statut passe à **PAID**.
7. *(Validation du PDF)* : Cliquer sur l'icône **Imprimer** (PDF) de la facture consultation.
   - *Attendu :* Le PDF téléchargé contient l'en-tête "Clinique Atlas Santé", l'ICE `001122334455667`, le numéro de facture (ex: `FAC-2026-00001`), et la TVA correctement calculée.

---

## 🛡️ PHASE 8 : Tests Avancés de Sécurité & d'Architecture (QA Technique)
*Ces tests simulent le comportement d'un attaquant ou d'une panne.*

### Test 8.1 : Bypassing du Rôle (Sécurité API)
1. Ouvrir Postman ou le terminal.
2. S'authentifier en tant que Patient (`jean@patient.com`) pour récupérer le Token JWT.
3. Faire une requête `DELETE /api/users/2` (Tenter de supprimer un utilisateur) avec ce token dans le Header `Authorization: Bearer <token>`.
4. *Attendu :* Le serveur doit renvoyer **403 Forbidden**. Le patient n'a pas les droits administratifs (`@PreAuthorize("hasAuthority('ADMIN')")`).

### Test 8.2 : IDOR (Insecure Direct Object Reference)
1. Toujours avec le Token de Jean, faire une requête `GET /api/bill/1` (Sa propre facture). Cela devrait fonctionner (Status 200 OK).
2. Faire une requête `GET /api/bill/999` (Une facture n'appartenant pas à Jean, simulée).
3. *Attendu :* Le serveur renvoie **403 Forbidden** ou **401 Unauthorized**. `SecurityUtils` empêche de lire l'ID de quelqu'un d'autre.

### Test 8.3 : Isolation Multi-Tenant (Données cloisonnées)
1. Aller dans la base de données (MySQL) via DBeaver ou PHPMyAdmin.
2. Modifier la ligne de la table utilisateur pour le Dr. Youssef : `UPDATE users SET tenant_id = 'clinique_b' WHERE email = 'doctor@demo.com';`
3. Retourner sur l'interface web et se connecter en tant qu'Admin (`admin@demo.com`, qui est sur le tenant `main`).
4. Aller dans "Utilisateurs".
5. *Attendu :* Le Dr. Youssef a totalement **disparu** de la liste. Le `TenantFilterAspect` d'Hibernate filtre automatiquement la requête SQL sans modifier le code de l'application. Remettez le `tenant_id` à la normale après le test.

### Test 8.4 : Résilience K8s (Haute Disponibilité - Si déployé)
1. Ouvrir le terminal du cluster Kubernetes.
2. Lancer : `kubectl get pods`. Repérer un pod du backend, ex: `hms-backend-56f849d...`
3. Exécuter : `kubectl delete pod hms-backend-56f849d...` (Simuler un crash serveur).
4. Immédiatement après, depuis le navigateur, recharger la page du Dashboard Patient.
5. *Attendu :* La page se charge normalement et instantanément. L'Ingress Nginx a routé la requête vers l'un des 2 pods backend restants (réplicas). 

---
**FIN DU TEST E2E.**
*Si toutes ces étapes passent avec succès, le système est certifié Production-Ready (P0).*
