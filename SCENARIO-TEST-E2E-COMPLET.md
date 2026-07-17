# SCENARIO-TEST-E2E-COMPLET
## MediCare Management System — Tests End-to-End

> Date: 2026-07-18
> Couvre: Login/Register, 7 rôles, tous les dashboards, toutes les pages CRUD,
> les 4 pages workflow (Encounter, Vitals, Rx Review, Result Entry),
> le wizard de RDV, notifications, paramètres, navigation/guards, responsive.

---

## COMPTES DE TEST (Seed Data)

> **Mot de passe commun** pour tous les comptes : `Demo@2026LocalOnly!`
> (configurable via variable d'env `DEMO_PASSWORD`, min 8 car.)
>
> Les comptes sont créés automatiquement au démarrage par `DataSeeder` + `DemoDataSeeder`
> quand `security.seed.enabled=true` (défaut en dev, désactivé en prod).

### Comptes principaux (DataSeeder)

| # | Rôle | Email | Nom | Spécialité / Département | Langue |
|---|------|-------|-----|--------------------------|--------|
| 1 | **Admin** | `admin@clinique-atlas.ma` | Youssef El Amrani | Administration | fr |
| 2 | **Doctor** | `dr.benali@clinique-atlas.ma` | Dr. Amina Benali | Cardiologie | fr |
| 3 | **Doctor** | `dr.alaoui@clinique-atlas.ma` | Dr. Karim Alaoui | Neurologie | fr |
| 4 | **Pharmacist** | `pharma@clinique-atlas.ma` | Sara Idrissi | Pharmacie | fr |
| 5 | **Laboratorist** | `labo@clinique-atlas.ma` | Hassan Tazi | Laboratoire | fr |
| 6 | **Receptionist** | `reception@clinique-atlas.ma` | Nadia Bennani | Réception | fr |
| 7 | **Nurse** | `infirmiere@clinique-atlas.ma` | Fatima Zahra | Soins infirmiers | fr |
| 8 | **Patient** | `patient@clinique-atlas.ma` | Omar Chraibi | CIN: CH880008, AMO: AMO-2026-001 | fr |
| 9 | **Patient** | `patient2@clinique-atlas.ma` | Salma Ouazzani | CIN: OU990009, AMO: AMO-2026-002 | en |

### Comptes supplémentaires (DemoDataSeeder)

**Médecins :**

| # | Email | Nom | Spécialité |
|---|-------|-----|------------|
| 10 | `dr.khoury@clinique-atlas.ma` | Dr. Imane El Khoury | Pédiatrie |
| 11 | `dr.mansouri@clinique-atlas.ma` | Dr. Reda Mansouri | Chirurgie générale |
| 12 | `dr.nidrissi@clinique-atlas.ma` | Dr. Noura Idrissi | Orthopédie |
| 13 | `dr.benjelloun@clinique-atlas.ma` | Dr. Samir Benjelloun | Urgences |
| 14 | `dr.fassi@clinique-atlas.ma` | Dr. Meryem Fassi | Cardiologie |

**Personnel :**

| # | Email | Nom | Rôle |
|---|-------|-----|------|
| 15 | `pharma2@clinique-atlas.ma` | Ahmed Benjelloun | Pharmacien |
| 16 | `infirmiere2@clinique-atlas.ma` | Samira Fassi | Infirmière en Chef |
| 17 | `reception2@clinique-atlas.ma` | Yasmine Alami | Réceptionniste |
| 18 | `labo2@clinique-atlas.ma` | Khalid Ouazzani | Technicien Labo |
| 19 | `infirmiere3@clinique-atlas.ma` | Fatiha Rouissi | Infirmière Urgences |

**Patients (26 comptes) :**

| # | Email | Nom | Genre |
|---|-------|-----|-------|
| 20 | `ft.benali@clinique-atlas.ma` | Fatima Benali | Femme |
| 21 | `mhd.alaoui@clinique-atlas.ma` | Mohamed Alaoui | Homme |
| 22 | `amina.bouziane@clinique-atlas.ma` | Amina Bouziane | Femme |
| 23 | `h.elfassi@clinique-atlas.ma` | Hassan El Fassi | Homme |
| 24 | `l.mansouri@clinique-atlas.ma` | Latifa Mansouri | Femme |
| 25 | `said.oulhaj@clinique-atlas.ma` | Said Oulhaj | Homme |
| 26 | `k.bennis@clinique-atlas.ma` | Khadija Bennis | Femme |
| 27 | `b.bennani@clinique-atlas.ma` | Brahim Bennani | Homme |
| 28 | `z.elamrani@clinique-atlas.ma` | Zineb El Amrani | Femme |
| 29 | `r.ouahabi@clinique-atlas.ma` | Rachid Ouahabi | Homme |
| 30 | `m.sakhi@clinique-atlas.ma` | Meryem Sakhi | Femme |
| 31 | `n.rafiq@clinique-atlas.ma` | Nabil Rafiq | Homme |
| 32 | `s.lamrani@clinique-atlas.ma` | Souad Lamrani | Femme |
| 33 | `d.benjelloun@clinique-atlas.ma` | Driss Benjelloun | Homme |
| 34 | `h.kabbaj@clinique-atlas.ma` | Hafsa Kabbaj | Femme |
| 35 | `f.bakkali@clinique-atlas.ma` | Farid Bakkali | Homme |
| 36 | `s.aitali@clinique-atlas.ma` | Selma Aït Ali | Femme |
| 37 | `f.belmahi@clinique-atlas.ma` | Fouad Belmahi | Homme |
| 38 | `m.rifi@clinique-atlas.ma` | Malika Rifi | Femme |
| 39 | `a.fakhri@clinique-atlas.ma` | Adil Fakhri | Homme |
| 40 | `n.touzani@clinique-atlas.ma` | Naima Touzani | Femme |
| 41 | `y.elbakkali@clinique-atlas.ma` | Younes El Bakkali | Homme |
| 42 | `l.berrada@clinique-atlas.ma` | Laila Berrada | Femme |
| 43 | `m.ghazi@clinique-atlas.ma` | Mustapha Ghazi | Homme |
| 44 | `h.elkhayat@clinique-atlas.ma` | Hayat El Khayat | Femme |
| 45 | `rachida.bennis@clinique-atlas.ma` | Rachida Bennis | Femme |

### Comptes legacy (aliases rétrocompatibles)

> Créés uniquement quand `security.seed.include-legacy-aliases=true` (défaut en dev).

| Email | Nom | Rôle | Remplace |
|-------|-----|------|----------|
| `admin@gmail.com` | Admin (legacy) | ADMIN | admin@clinique-atlas.ma |
| `raju@gmail.com` | Dr. Amina Benali | DOCTOR | dr.benali@clinique-atlas.ma |
| `doctor@gmail.com` | Dr. Karim Alaoui | DOCTOR | dr.alaoui@clinique-atlas.ma |
| `pha@gmail.com` | Sara Idrissi | PHARMACIST | pharma@clinique-atlas.ma |
| `rblannk@gmail.com` | Hassan Tazi | LAB | labo@clinique-atlas.ma |
| `recep@gmail.com` | Nadia Bennani | RECEPTIONIST | reception@clinique-atlas.ma |
| `child@gmail.com` | Omar Chraibi | PATIENT | patient@clinique-atlas.ma |
| `patient@gmail.com` | Omar Chraibi | PATIENT | patient@clinique-atlas.ma |

### Données de seed supplémentaires

- **9 départements** : Cardiologie, Pédiatrie, Chirurgie générale, Neurologie, Orthopédie, Urgences, Maternité, Laboratoire, Pharmacie
- **8 fabricants** : Sothema, Cooper Pharma, Sanofi Maroc, Pfizer Maroc, GSK Maroc, Novartis Maroc, Bayer Maroc, AstraZeneca Maroc
- **30 médicaments** avec lots, prix, stock
- **RDV, prescriptions, tests labo, diagnostics, rapports, factures** générés aléatoirement (seed=42)

---

## TABLE DES MATIÈRES

0. [Comptes de test (Seed Data)](#comptes-de-test-seed-data)
1. [Authentification (Login / Register / Logout)](#1-authentification)
2. [Navigation & Guards (route protection)](#2-navigation--guards)
3. [Admin Dashboard](#3-admin-dashboard)
4. [Admin — User Management](#4-admin--user-management)
5. [Admin — Department Management](#5-admin--department-management)
6. [Admin — Manufacturer Management](#6-admin--manufacturer-management)
7. [Doctor Dashboard](#7-doctor-dashboard)
8. [Doctor — Patient Encounter](#8-doctor--patient-encounter)
9. [Doctor — Prescriptions](#9-doctor--prescriptions)
10. [Nurse Dashboard](#10-nurse-dashboard)
11. [Nurse — Quick Vitals Entry](#11-nurse--quick-vitals-entry)
12. [Receptionist Dashboard](#12-receptionist-dashboard)
13. [Receptionist — Appointment List & Wizard](#13-receptionist--appointment-list--wizard)
14. [Pharmacist Dashboard](#14-pharmacist-dashboard)
15. [Pharmacist — Medicine Management](#15-pharmacist--medicine-management)
16. [Pharmacist — Rx Review (Dispense/Reject/Hold)](#16-pharmacist--rx-review)
17. [Pharmacist — Billing Dashboard](#17-pharmacist--billing-dashboard)
18. [Pharmacist — Medicine Bill List & Invoice](#18-pharmacist--medicine-bill-list--invoice)
19. [Laboratorist Dashboard](#19-laboratorist-dashboard)
20. [Laboratorist — Test Management](#20-laboratorist--test-management)
21. [Laboratorist — Result Entry](#21-laboratorist--result-entry)
22. [Laboratorist — Report List & View](#22-laboratorist--report-list--view)
23. [Patient Dashboard](#23-patient-dashboard)
24. [Patient — Profile & Portal](#24-patient--profile--portal)
25. [Patient — Appointment Booking Wizard](#25-patient--appointment-booking-wizard)
26. [Settings (Langue, Apparence, Mot de passe)](#26-settings)
27. [Notifications](#27-notifications)
28. [Responsive & Mobile](#28-responsive--mobile)
29. [Dark Mode](#29-dark-mode)
30. [i18n (FR / EN)](#30-i18n)

---

## 1. AUTHENTICATION

### TC-1.1 Login — Succès (email + password)
**Prérequis:** Compte `admin@clinique-atlas.ma` / `Demo@2026LocalOnly!` (voir section [Comptes de test](#comptes-de-test-seed-data)).
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/login` | Page de login affichée, GuestGuard actif |
| 2 | Saisir email: `admin@clinique-atlas.ma` | Input email rempli |
| 3 | Saisir password: `Demo@2026LocalOnly!` | Input password rempli (masqué) |
| 4 | Cliquer "Se connecter" | Spinner "Submitting…" affiché, button disabled |
| 5 | Attendre réponse 200 | Redirection vers `/dashboard` |
| 6 | Vérifier cookie HttpOnly | Cookie `access_token` présent (non accessible via JS) |
| 7 | Vérifier localStorage | `sessionUser` et `sessionActive = 'true'` |

### TC-1.2 Login — Échec (mauvais mot de passe)
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/login` | Page de login |
| 2 | Saisir email: `admin@clinique-atlas.ma`, password: `wrong` | — |
| 3 | Cliquer "Se connecter" | Spinner puis erreur |
| 4 | Vérifier message d'erreur | Banner rouge avec message d'erreur affiché |
| 5 | Vérifier URL | Reste sur `/login` |

### TC-1.3 Login — Validation formulaire (champs vides)
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/login` | — |
| 2 | Cliquer "Se connecter" sans remplir | `submitted = true` |
| 3 | Vérifier erreurs email | "Email is required" affiché |
| 4 | Vérifier erreurs password | "Password is required" affiché |
| 5 | Vérifier button disabled | Pas de requête envoyée |

### TC-1.4 Login — Toggle mot de passe visible/masqué
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/login` | — |
| 2 | Saisir password | Texte masqué (type=password) |
| 3 | Cliquer l'icone oeil | Password visible (type=text) |
| 4 | Re-cliquer l'icone oeil | Password masqué (type=password) |

### TC-1.5 Login — Switch langue FR/EN
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/login` (langue FR) | Textes en français |
| 2 | Cliquer bouton "EN" | Textes switchent en anglais |
| 3 | Cliquer bouton "FR" | Textes reviennent en français |
| 4 | Vérifier `localStorage('lang')` | Valeur mise à jour |

### TC-1.6 Login — 2FA TOTP
**Prérequis:** Utilisateur avec `mfaEnabled = true`.
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/login` | — |
| 2 | Saisir email + password corrects | — |
| 3 | Cliquer "Se connecter" | Champ TOTP apparaît |
| 4 | Saisir code TOTP à 6 chiffres | — |
| 5 | Cliquer "Se connecter" | Redirection vers `/dashboard` |

### TC-1.7 Register — Succès (nouveau patient)
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/register` | Formulaire d'inscription affiché |
| 2 | Saisir name: `Test Patient` | — |
| 3 | Saisir email: `testpatient@test.com` | — |
| 4 | Saisir password: `test123` (≥6 car.) | — |
| 5 | Saisir cell: `+212 60000000` | — |
| 6 | Saisir cin: `AB123456` | — |
| 7 | Saisir age: `30` | — |
| 8 | Sélectionner gender: `MALE` | — |
| 9 | Cliquer "S'inscrire" | Spinner, puis message de succès |
| 10 | Attendre 900ms | Redirection vers `/login` |
| 11 | Se connecter avec les nouvelles credentials | Accès au dashboard Patient |

### TC-1.8 Register — Échec (email déjà existant)
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/register` | — |
| 2 | Saisir email existant (`admin@clinique-atlas.ma`) | — |
| 3 | Remplir tous les champs obligatoires | — |
| 4 | Cliquer "S'inscrire" | Message d'erreur affiché |
| 5 | Vérifier URL | Reste sur `/register` |

### TC-1.9 Register — Validation formulaire
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer vers `/register` | — |
| 2 | Cliquer submit sans rien remplir | Erreurs de validation affichées |
| 3 | Vérifier: name requis, email requis+format, password ≥6, cell requis, cin requis, age requis+0-120, gender requis | Toutes les erreurs visibles |

### TC-1.10 Logout
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter en tant que admin | Dashboard affiché |
| 2 | Ouvrir menu Settings sidebar | Options visibles |
| 3 | Cliquer "Déconnexion" | Appel API `/api/auth/logout` |
| 4 | Vérifier localStorage vidé | `sessionUser` supprimé, `sessionActive` absent |
| 5 | Vérifier redirection | Redirection vers `/login` |
| 6 | Tenter accéder à `/dashboard` | Redirect vers `/login` (AuthGuard) |

### TC-1.11 GuestGuard — Redirection si déjà connecté
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter en tant qu'admin | Dashboard affiché |
| 2 | Tenter naviguer vers `/login` | Redirect vers `/dashboard` |
| 3 | Tenter naviguer vers `/register` | Redirect vers `/dashboard` |
| 4 | Tenter naviguer vers `/home` | Redirect vers `/dashboard` |

---

## 2. NAVIGATION & GUARDS

### TC-2.1 AuthGuard — Redirection si non connecté
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Supprimer cookies et localStorage | Session inactive |
| 2 | Tenter accéder à `/dashboard` | Redirect vers `/login` |
| 3 | Tenter accéder à `/user-list` | Redirect vers `/login` |
| 4 | Tenter accéder à `/prescriptions` | Redirect vers `/login` |
| 5 | Tenter accéder à `/medicines` | Redirect vers `/login` |
| 6 | Tenter accéder à `/vitals` | Redirect vers `/login` |

### TC-2.2 RoleGuard — Admin ne peut pas accéder aux pages Nurse
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter en tant qu'admin | Dashboard admin affiché |
| 2 | Naviguer vers `/vitals` | Redirect vers `/dashboard` (RoleGuard rejette NURSE-only) |
| 3 | Naviguer vers `/encounter/1` | Redirect vers `/dashboard` (RoleGuard rejette DOCTOR-only) |

### TC-2.3 RoleGuard — Patient ne peut pas accéder aux pages Admin
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter en tant que patient | Dashboard patient affiché |
| 2 | Naviguer vers `/user-list` | Redirect vers `/dashboard` |
| 3 | Naviguer vers `/medicines` | Redirect vers `/dashboard` |

### TC-2.4 Sidebar Navigation — Rôle Admin
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter en tant qu'admin | Dashboard admin |
| 2 | Vérifier sidebar items | Dashboard, Utilisateurs, Départements, Fabricants, RDV, Prescriptions, Médicaments, Rapports, Facturation, Activités |
| 3 | Cliquer chaque lien | Navigation vers la bonne route |

### TC-2.5 Sidebar Navigation — Rôle Doctor
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter en tant que doctor | Dashboard doctor |
| 2 | Vérifier sidebar items | Dashboard, Agenda, Patients, Prescriptions, Tests, Rapports |
| 3 | Cliquer chaque lien | Navigation correcte |

### TC-2.6 Sidebar Navigation — Tous les 7 rôles
Pour chaque rôle (Admin, Doctor, Nurse, Receptionist, Pharmacist, Lab, Patient):
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter avec le rôle | Dashboard spécifique au rôle affiché |
| 2 | Vérifier les items sidebar correspondent au ROLE_NAV | Chaque rôle voit ses menus |
| 3 | Vérifier badge counts sur les items | Compteurs de notifications visibles |

### TC-2.7 Sidebar — Tooltips au hover
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter | Sidebar affichée |
| 2 | Hover sur un icône sidebar | Tooltip avec le label du menu affiché |

### TC-2.8 Sidebar — Toggle collapse
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Sidebar ouverte | Labels visibles |
| 2 | Cliquer toggle sidebar | Sidebar réduite (icônes seules) |
| 3 | Re-cliquer toggle | Sidebar étendue (labels + icônes) |

---

## 3. ADMIN DASHBOARD

### TC-3.1 Admin Dashboard — Affichage initial
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter en admin | Dashboard admin chargé |
| 2 | Vérifier skeleton loading | Skeleton cards visibles pendant chargement |
| 3 | Vérifier Health Cards (4) | Total Patients, Doctors, Appointments, Revenue |
| 4 | Vérifier Pending Actions | Liste des actions en attente |
| 5 | Vérifier Activity Feed | Dernières activités |
| 6 | Vérifier Quick Actions | Boutons d'accès rapide |
| 7 | Vérifier Notifications | Liste de notifications |

### TC-3.2 Admin Dashboard — KPI Charts
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Dashboard admin chargé | — |
| 2 | Vérifier charts | Au moins 1 chart rendu (line/bar/doughnut) |
| 3 | Vérifier données chart | Données non vides |

### TC-3.3 Admin Dashboard — Quick Actions navigation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Dashboard admin chargé | — |
| 2 | Cliquer "Nouvel Utilisateur" | Redirect vers `/user-list` |
| 3 | Revenir dashboard | — |
| 4 | Cliquer "Nouveau RDV" | Redirect vers `/doappointment` |

---

## 4. ADMIN — USER MANAGEMENT

### TC-4.1 User List — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Admin → `/user-list` | Table users affichée |
| 2 | Vérifier colonnes | Name, Email, Role, Status, Phone, Actions |
| 3 | Vérifier pagination | 10 lignes par défaut, options [5,10,20,50] |
| 4 | Vérifier rôle tabs | ALL, ADMIN, DOCTOR, NURSE, PHARMACIST, LAB, RECEPTIONIST, PATIENT |

### TC-4.2 User List — Filtrage par rôle
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer tab "DOCTOR" | Seuls les doctors affichés |
| 2 | Cliquer tab "NURSE" | Seuls les nurses affichés |
| 3 | Cliquer tab "ALL" | Tous les users réaffichés |
| 4 | Vérifier Clear Filters | Réinitialise tous les filtres |

### TC-4.3 User List — Recherche globale
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir `admin` dans la recherche | Résultats filtrés contenant "admin" |
| 2 | Saisir un email partiel | Résultats correspondants |
| 3 | Vider la recherche | Tous les users réaffichés |

### TC-4.4 User List — Tri
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer header "Name" | Tri alphabétique ascendant |
| 2 | Re-cliquer header "Name" | Tri alphabétique descendant |
| 3 | Cliquer header "Email" | Tri par email |

### TC-4.5 Create User — Succès
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Ajouter Utilisateur" | Drawer ouvert avec formulaire |
| 2 | Saisir name: `Dr. Test` | — |
| 3 | Saisir email: `dr.test@clinique-atlas.ma` | — |
| 4 | Saisir password: `test123` | — |
| 5 | Saisir phone: `+212 60011122` | — |
| 6 | Saisir cin: `CD123456` | — |
| 7 | Sélectionner role: `DOCTOR` | — |
| 8 | Cliquer "Enregistrer" | Spinner, 201 Created |
| 9 | Vérifier toast succès | Notification verte affichée |
| 10 | Vérifier drawer fermé | Drawer se ferme automatiquement |
| 11 | Vérifier user dans la table | Nouvel user en haut de la liste |

### TC-4.6 Edit User — Succès
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer icône Edit sur un user | Drawer ouvert avec données pré-remplies |
| 2 | Modifier name: `Dr. Test Updated` | — |
| 3 | Cliquer "Enregistrer" | 200 OK |
| 4 | Vérifier toast succès | — |
| 5 | Vérifier nom mis à jour dans table | — |

### TC-4.7 Delete User — Confirmation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer icône Delete sur un user | ConfirmDialog affiché |
| 2 | Cliquer "Annuler" | Dialog fermé, user toujours présent |
| 3 | Re-cliquer Delete | ConfirmDialog réaffiché |
| 4 | Cliquer "Confirmer" | 200 OK, user supprimé |
| 5 | Vérifier toast succès | — |
| 6 | Vérifier user absent de la table | — |

### TC-4.8 User List — Empty State
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Filtrer pour n'avoir aucun résultat | Recherche inexistant |
| 2 | Vérifier empty state | Icône + message + bouton "Ajouter" |

---

## 5. ADMIN — DEPARTMENT MANAGEMENT

### TC-5.1 Department List — CRUD
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Admin → `/departments` | Table departments |
| 2 | Vérifier colonnes | Name, Description, Staff, Actions |
| 3 | Cliquer "Ajouter" | Drawer avec formulaire |
| 4 | Saisir departmentName: `Cardiologie` | — |
| 5 | Saisir description: `Service cardiaque` | — |
| 6 | Enregistrer | Department créé, toast succès |
| 7 | Modifier le department | Drawer avec données pré-remplies |
| 8 | Enregistrer | Mis à jour |
| 9 | Supprimer (sans staff) | ConfirmDialog → suppression |
| 10 | Supprimer (avec staff) | Message d'erreur "X staff members" |

---

## 6. ADMIN — MANUFACTURER MANAGEMENT

### TC-6.1 Manufacturer List — CRUD
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Admin → `/manufacturers` | Table fabricants |
| 2 | Vérifier colonnes | Name, Address, Contact, Email, Actions |
| 3 | Ajouter un fabricant | Drawer → formulaire → Enregistrer |
| 4 | Vérifier toast succès | — |
| 5 | Modifier | Drawer → modifier → Enregistrer |
| 6 | Supprimer | ConfirmDialog → suppression |
| 7 | Pharmacist readonly | Pas de bouton Ajouter, actions "---" |

---

## 7. DOCTOR DASHBOARD

### TC-7.1 Doctor Dashboard — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter doctor | Dashboard doctor |
| 2 | Vérifier skeleton | Loading states visibles |
| 3 | Vérifier greeting | "Bonjour, Dr. {nom}" |
| 4 | Vérifier Next Patient Hero | Carte gradient avec prochain patient |
| 5 | Vérifier Patient Queue | File d'attente |
| 6 | Vérifier Pending Actions | Actions en attente |
| 7 | Vérifier Quick Actions | Accès rapide |

### TC-7.2 Doctor Dashboard — Quick Actions
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Nouvelle Prescription" | Redirect vers `/prescriptions/create` |
| 2 | Revenir dashboard | — |
| 3 | Cliquer "Voir RDV" | Redirect vers `/doctor-agenda` |

---

## 8. DOCTOR — PATIENT ENCOUNTER

### TC-8.1 Encounter — Chargement données patient
**Prérequis:** Un appointment patient en status IN_CONSULTATION existe.
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Doctor → `/encounter/{patientId}` | Skeleton loading affiché |
| 2 | Attendre chargement | Split layout affiché |
| 3 | Vérifier sidebar patient | Nom, genre, age, téléphone, email |
| 4 | Vérifier demographics | CIN, AMO, birthday, address |
| 5 | Vérifier allergies section | Liste ou empty state "No allergies" |
| 6 | Vérifier medications section | Prescription récentes ou empty state |
| 7 | Vérifier lab results | Résultats récents ou empty state |
| 8 | Vérifier visit history | Historique ou empty state |

### TC-8.2 Encounter — Clinical Notes
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Encounter page chargée | Zone de texte clinical notes visible |
| 2 | Saisir notes: `Patient complains of persistent headache` | Texte affiché dans la textarea |
| 3 | Vérifier textarea rows=12 | Zone de texte grande |

### TC-8.3 Encounter — New Prescription navigation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Nouvelle Prescription" | Redirect vers `/prescriptions` |

### TC-8.4 Encounter — Order Labs navigation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Commander Labs" | Redirect vers `/tests` |

### TC-8.5 Encounter — Complete Encounter
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Terminer la consultation" | Button loading spinner |
| 2 | Appel API `completeConsultation()` | 200 OK |
| 3 | Vérifier redirection | Redirect vers `/doctor-agenda` |

### TC-8.6 Encounter — Back navigation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer bouton Retour (flèche) | Redirect vers `/doctor-agenda` |

### TC-8.7 Encounter — Patient not found
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Naviguer `/encounter/99999` | Empty state "Patient not found" |
| 2 | Vérifier icône `fa-user-times` | Icône affichée |
| 3 | Cliquer Back | Redirect vers `/doctor-agenda` |

---

## 9. DOCTOR — PRESCRIPTIONS

### TC-9.1 Prescription List — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Doctor → `/prescriptions` | Table prescriptions |
| 2 | Vérifier colonnes | Patient Name, Doctor, Medicines, Notes, Action |
| 3 | Vérifier pagination | 10 lignes |
| 4 | Vérifier bouton "Ajouter" visible | Doctor peut créer |

### TC-9.2 Prescription List — View Details
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer icône View (oeil) | Redirect vers `/prescriptions/{id}` |
| 2 | Vérifier détails prescription | Date, notes, medicines list |

### TC-9.3 Prescription List — Delete
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Delete | ConfirmDialog |
| 2 | Confirmer | Prescription supprimée |

### TC-9.4 Create Prescription — Succès
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Ajouter" | Redirect ou drawer vers formulaire création |
| 2 | Sélectionner patient | — |
| 3 | Ajouter medicines | Formulaire medicines |
| 4 | Saisir notes | — |
| 5 | Enregistrer | Prescription créée |

---

## 10. NURSE DASHBOARD

### TC-10.1 Nurse Dashboard — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter nurse | Dashboard nurse |
| 2 | Vérifier summary strip | Arrived, Waiting, In Consultation, Completed |
| 3 | Vérifier Assigned Patients | Liste des patients assignés |
| 4 | Vérifier Task Board | Tâches en attente |
| 5 | Vérifier Quick Actions | — |

---

## 11. NURSE — QUICK VITALS ENTRY

### TC-11.1 Vitals — Chargement patient automatique
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Nurse → `/vitals` | Skeleton loading affiché |
| 2 | Attendre chargement | Premier patient ARRIVED/WAITING chargé |
| 3 | Vérifier patient name | Nom affiché sous le titre |
| 4 | Vérifier previous vitals | Anciennes vitales chargées (si existantes) |

### TC-11.2 Vitals — Saisie toutes les valeurs normales
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir Systolic: `120` | Pas de classe abnormal |
| 2 | Saisir Diastolic: `80` | Pas de classe abnormal |
| 3 | Saisir Temperature: `36.8` | Pas de classe abnormal |
| 4 | Saisir Weight: `72` | Pas de classe abnormal |
| 5 | Saisir Heart Rate: `75` | Pas de classe abnormal |
| 6 | Saisir O2 Saturation: `98` | Pas de classe abnormal |
| 7 | Saisir Respiratory Rate: `16` | Pas de classe abnormal |
| 8 | Vérifier aucune bordure rouge | Toutes les valeurs dans les normes |

### TC-11.3 Vitals — Détection valeurs anormales
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir Systolic: `160` | Classe `abnormal` appliquée (bordure rouge) |
| 2 | Saisir Temperature: `39.5` | Classe `abnormal` |
| 3 | Saisir O2 Saturation: `88` | Classe `abnormal` |
| 4 | Vérifier range hint text | "Normal range: 95-100%" visible |

### TC-11.4 Vitals — Comparison delta
**Prérequis:** Previous vitals existantes.
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Voir previous vitals section | 7 valeurs précédentes affichées |
| 2 | Saisir Systolic: `125` (précédent: `120`) | Delta "+5" affiché |
| 3 | Saisir Temperature: `36.5` (précédent: `36.8`) | Delta "-0.3" affiché |
| 4 | Saisir Heart Rate: `75` (précédent: `75`) | Delta "=" affiché |

### TC-11.5 Vitals — Sauvegarde réussie
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Remplir tous les champs | — |
| 2 | Cliquer "Enregistrer" | Button loading spinner |
| 3 | Appel POST `/api/vitals` | 200 OK |
| 4 | Vérifier message succès | "Vitals saved" affiché |
| 5 | Vérifier auto-redirect | Redirect vers `/dashboard` après 1.5s |

### TC-11.6 Vitals — Annuler
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Annuler" | Redirect vers `/dashboard` |

### TC-11.7 Vitals — Notes optionnelles
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir notes: `Patient reports mild dizziness` | Texte affiché |
| 2 | Enregistrer | Notes incluses dans le POST body |

---

## 12. RECEPTIONIST DASHBOARD

### TC-12.1 Receptionist Dashboard — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter receptionist | Dashboard réceptionniste |
| 2 | Vérifier stats strip | Pending, Confirmed, Arrived, Completed |
| 3 | Vérifier Check-In Queue | File d'attente |
| 4 | Vérifier Today's Agenda | Timeline du jour |
| 5 | Vérifier Quick Actions | — |
| 6 | Vérifier Notifications | — |

---

## 13. RECEPTIONIST — APPOINTMENT LIST & WIZARD

### TC-13.1 Appointment List — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/appointment-list` | Table RDV |
| 2 | Vérifier colonnes | Patient Name, Email, Phone, Date, Time, Notes, Status, Doctor, Actions |
| 3 | Vérifier status filter | Dropdown avec tous les statuts |
| 4 | Vérifier pagination | 10 lignes |

### TC-13.2 Appointment List — Filtrage par statut
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Sélectionner "ARRIVED" | Seuls les RDV ARRIVED affichés |
| 2 | Sélectionner "PENDING" | Seuls les RDV PENDING |
| 3 | Sélectionner "ALL" | Tous réaffichés |

### TC-13.3 Appointment List — Search
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir nom patient | Résultats filtrés |
| 2 | Saisir date | Résultats filtrés |
| 3 | Saisir doctor name | Résultats filtrés |

### TC-13.4 Appointment Create Wizard — 4-Step Flow Complet
**Scénario: Créer un RDV complet**
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/doappointment` | Skeleton loading, puis Step 1 affiché |
| 2 | **Step 1** — Sélectionner département | Départements chargés depuis API |
| 3 | Sélectionner département `Cardiologie` | Doctors disponibles chargés |
| 4 | Sélectionner un doctor | Doctor sélectionné, bouton Next enabled |
| 5 | Cliquer "Suivant" | → Step 2 |
| 6 | **Step 2** — Sélectionner date | Dates (14 prochains jours ouvrables) affichées |
| 7 | Cliquer une date | Créneaux horaires chargés |
| 8 | Sélectionner créneau `10:00` | Créneau sélectionné |
| 9 | Cliquer "Suivant" | → Step 3 |
| 10 | **Step 3** — Saisir name: `Ahmed Test` | — |
| 11 | Saisir email: `ahmed@test.com` | — |
| 12 | Saisir phone: `+212 60000001` | — |
| 13 | Sélectionner gender: `MALE` | — |
| 14 | Cliquer "Suivant" | → Step 4 (Review) |
| 15 | **Step 4** — Vérifier résumé | Toutes les données affichées |
| 16 | Vérifier boutons "Modifier" pour chaque section | 3 boutons retour vers Step 1/2/3 |
| 17 | Cliquer "Modifier" sur Step 1 | Retour au Step 1 |
| 18 | Cliquer "Suivant" pour revenir Step 4 | — |
| 19 | Cliquer "Confirmer" | Button loading, POST appointment |
| 20 | Vérifier message succès | "Appointment booked" |
| 21 | Vérifier "Book Another" button | Réinitialise le formulaire |

### TC-13.5 Appointment Create Wizard — Validation Step 1
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Step 1 sans sélectionner doctor | Next button disabled |
| 2 | Sélectionner doctor | Next button enabled |

### TC-13.6 Appointment Create Wizard — Validation Step 2
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Step 2 sans sélectionner créneau | Next button disabled |
| 2 | Sélectionner créneau | Next button enabled |

### TC-13.7 Appointment Create Wizard — Validation Step 3
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Step 3 sans name | Next disabled |
| 2 | Saisir name < 2 caractères | Validation error |
| 3 | Saisir email invalide | Validation error "email format" |
| 4 | Saisir phone vide | Next disabled |
| 5 | Remplir tous correctement | Next enabled |

### TC-13.8 Appointment Create Wizard — Step navigation par header
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Être au Step 3 | Steps 1,2 cliquables dans header |
| 2 | Cliquer Step 1 dans header | Retour au Step 1 |
| 3 | Cliquer Step 2 | Avance au Step 2 |

### TC-13.9 Appointment List — Edit via Drawer
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Edit sur un RDV | Drawer ouvert avec formulaire pré-rempli |
| 2 | Modifier statut | Select avec 9 options |
| 3 | Modifier priorité | NORMAL, URGENT, VERY_URGENT |
| 4 | Enregistrer | RDV mis à jour, toast succès |

### TC-13.10 Appointment List — Patient role restricted
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter patient | — |
| 2 | → `/appointment-list` | Table visible mais boutons Edit/Delete masqués |
| 3 | Cliquer "Ajouter" | Redirect vers `/doappointment` (pas drawer) |

---

## 14. PHARMACIST DASHBOARD

### TC-14.1 Pharmacist Dashboard — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter pharmacist | Dashboard pharmacist |
| 2 | Vérifier stats strip | Pending Rx, Low Stock, Dispensed Today, Bills |
| 3 | Vérifier Stock Alerts | Médicaments en rupture |
| 4 | Vérifier Bills Summary | Résumé facturation |
| 5 | Vérifier Quick Actions | Accès rapide |

---

## 15. PHARMACIST — MEDICINE MANAGEMENT

### TC-15.1 Medicine List — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/medicines` | Table médicaments |
| 2 | Vérifier colonnes | Name, Dosage Form, Strength, Price, Stock, Status, Manufacturer, Actions |
| 3 | Vérifier stock filter | ALL, OK (stock > 10), LOW (stock ≤ 10) |

### TC-15.2 Medicine List — Filtrage stock
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Sélectionner "LOW" | Seuls les médicaments en stock bas |
| 2 | Sélectionner "OK" | Stock normal |
| 3 | Sélectionner "ALL" | Tous |

### TC-15.3 Medicine — Add Stock Dialog
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer icône "Add Stock" (box) | Dialog ouvert |
| 2 | Saisir quantité: `50` | — |
| 3 | Cliquer "Add" | Stock augmenté de 50 |
| 4 | Vérifier toast succès | — |
| 5 | Vérifier nouveau stock dans table | Stock mis à jour |

### TC-15.4 Medicine — Subtract Stock Dialog
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Add Stock" | Dialog ouvert |
| 2 | Saisir quantité: `10` | — |
| 3 | Cliquer "Subtract" (danger) | Stock diminué de 10 |
| 4 | Vérifier toast succès | — |

### TC-15.5 Medicine — Create/Edit/Delete
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Ajouter" | Drawer avec formulaire |
| 2 | Remplir tous les champs | name, form, strength, price, stock, manufacturer |
| 3 | Enregistrer | Médicament créé |
| 4 | Modifier | Drawer pré-rempli → modifier → Enregistrer |
| 5 | Supprimer | ConfirmDialog → suppression |

---

## 16. PHARMACIST — RX REVIEW

### TC-16.1 Rx Review — Chargement prescription
**Prérequis:** Prescription ID valide existe.
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/prescription-review/{id}` | Skeleton loading |
| 2 | Attendre chargement | Split layout: sidebar patient + workspace |
| 3 | Vérifier patient info sidebar | Nom, birthday, phone, gender |
| 4 | Vérifier allergies section | Liste ou "No allergies" |
| 5 | Vérifier interaction check | "No interactions" |
| 6 | Vérifier medicine table | Drug, Strength, Form, Stock, Price |
| 7 | Vérifier total | Somme des prix |

### TC-16.2 Rx Review — Verification checklist
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Vérifier 6 items checklist | Patient, Drug, Dose, Allergies, Stock, Interactions |
| 2 | 5 premiers cochés required | Astérisque (*) visible |
| 3 | 6ème non-required | Pas d'astérisque |
| 4 | Cocher les 5 required | Dispense button enabled |
| 5 | Décocher 1 required | Dispense button disabled |

### TC-16.3 Rx Review — Dispense & Bill
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cocher tous les 5 required | Dispense button enabled |
| 2 | Cliquer "Dispense & Bill" | Button loading spinner |
| 3 | Appel API `updatePrescriptionStatus(id, 'DISPENSED')` | 200 OK |
| 4 | Vérifier message succès | "Dispense success" |
| 5 | Vérifier auto-redirect | Redirect vers `/medicine-bill-list` après 2s |

### TC-16.4 Rx Review — Reject
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Reject" | Button disabled pendant processing |
| 2 | Appel API `updatePrescriptionStatus(id, 'REJECTED')` | 200 OK |
| 3 | Vérifier message erreur | "Rejected" (severity: error) |
| 4 | Vérifier auto-redirect | Redirect vers `/prescriptions` après 2s |

### TC-16.5 Rx Review — Hold
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Hold" | Button disabled pendant processing |
| 2 | Appel API `updatePrescriptionStatus(id, 'ON_HOLD')` | 200 OK |
| 3 | Vérifier message | "On hold" (severity: success) |
| 4 | Vérifier auto-redirect | Redirect vers `/prescriptions` après 2s |

### TC-16.6 Rx Review — Stock Alert
**Prérequis:** Médicament avec stock ≤ 0.
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Prescription avec médicament stock=0 | — |
| 2 | Vérifier row warning | Classe `rx-stock-warning` + `rx-stock-out` badge |
| 3 | Vérifier Stock Alert card | Carte d'alerte jaune affichée |

### TC-16.7 Rx Review — Empty State
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/prescription-review/99999` | Empty state affiché |
| 2 | Vérifier icône + message | "Prescription not found" |
| 3 | Cliquer Back | Redirect vers `/prescriptions` |

---

## 17. PHARMACIST — BILLING DASHBOARD

### TC-17.1 Billing Dashboard — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/billing-dashboard` | Skeleton loading |
| 2 | Vérifier 4 stat cards | Today's Bills, Paid Today, Pending, Pending Amount |
| 3 | Vérifier Today's Bills table | Invoice#, Patient, Time, Amount, Paid, Status, View |
| 4 | Vérifier Recent Bills table | Invoice#, Patient, Date, Amount, Status, View |

### TC-17.2 Billing Dashboard — Navigation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "New Bill" | Redirect vers `/medicine-bill-list` |
| 2 | Cliquer "View All" | Redirect vers `/medicine-bill-list` |
| 3 | Cliquer "View Invoice" sur une facture | Redirect vers `/medicine-bill/invoice/{id}` |

### TC-17.3 Billing Dashboard — Status colors
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Vérifier status PAID | Badge vert (success) |
| 2 | Vérifier status PENDING | Badge jaune (warn) |
| 3 | Vérifier status DRAFT | Badge gris (secondary) |
| 4 | Vérifier status ISSUED | Badge bleu (info) |

### TC-17.4 Billing Dashboard — Empty State
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Pas de factures aujourd'hui | Empty state "No today bills" |
| 2 | Pas de factures du tout | Empty state "No bills" |

---

## 18. PHARMACIST — MEDICINE BILL LIST & INVOICE

### TC-18.1 Medicine Bill List — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/medicine-bill-list` | Table factures |
| 2 | Vérifier colonnes | Patient Name, Phone, Date, Total, Paid, Balance, Status, Actions |
| 3 | Vérifier status filter | ALL, PAID, PENDING |
| 4 | Vérifier balance styling | Balance > 0 → rouge |

### TC-18.2 Medicine Bill — Print Invoice
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Print (imprimante) | `window.print()` invoqué |
| 2 | Vérifier print dialog | Dialog d'impression du navigateur |

### TC-18.3 Medicine Bill — Export PDF
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Export PDF | Redirect vers `/medicine-bill/invoice/{id}` |
| 2 | Vérifier page facture | Facture détaillée affichée |

### TC-18.4 Medicine Bill — Edit/Delete (Admin/Pharmacist)
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Edit | Drawer avec formulaire pré-rempli |
| 2 | Modifier montant | Montant mis à jour |
| 3 | Enregistrer | Facture mise à jour |
| 4 | Supprimer | ConfirmDialog → suppression |

---

## 19. LABORATORIST DASHBOARD

### TC-19.1 Lab Dashboard — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter lab | Dashboard lab |
| 2 | Vérifier stats strip | STAT Orders, Pending Tests, Completed Today, Total Reports |
| 3 | Vérifier Test Queue | File de tests en attente |
| 4 | Vérifier Quality Control | Panel QC |
| 5 | Vérifier Quick Actions | — |

### TC-19.2 Lab Dashboard — STAT Orders prominent
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Vérifier stat card STAT | Style rouge prominent |
| 2 | Vérifier commande urgente | Priorité rouge dans la queue |

---

## 20. LABORATORIST — TEST MANAGEMENT

### TC-20.1 Test List — CRUD
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/tests` | Table tests |
| 2 | Vérifier colonnes | Name, Description, Result, Instructions, Actions |
| 3 | Ajouter test | Drawer → formulaire → Enregistrer |
| 4 | Modifier test | Drawer pré-rempli → modifier → Enregistrer |
| 5 | Supprimer test | ConfirmDialog → suppression |
| 6 | Doctor readonly | Actions "---" |

---

## 21. LABORATORIST — RESULT ENTRY

### TC-21.1 Result Entry — Chargement
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/result-entry/{testId}` | Skeleton loading (10 table rows) |
| 2 | Attendre chargement | Table de 10 paramètres affichée |
| 3 | Vérifier header | Nom du rapport + nom du test |
| 4 | Vérifier stats badges | Filled count, Abnormal count, Borderline count |

### TC-21.2 Result Entry — Saisie valeurs normales
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir Hemoglobin: `14.5` | Status: normal (check-circle vert) |
| 2 | Saisir WBC: `7.2` | Status: normal |
| 3 | Saisir Glucose: `95` | Status: normal |
| 4 | Vérifier filled count | Mis à jour |
| 5 | Vérifier aucun badge abnormal | Aucun |

### TC-21.3 Result Entry — Détection anormal/borderline
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir Glucose: `150` (> 110 max) | Status: abnormal, icône times-circle rouge |
| 2 | Saisir TSH: `3.8` (proche max 4.0) | Status: borderline, icône exclamation-triangle orange |
| 3 | Vérifier abnormal count badge | Badge rouge "1 Abnormal" |
| 4 | Vérifier borderline count badge | Badge orange "1 Borderline" |
| 5 | Vérifier row styling | Classe `re-row-abnormal` / `re-row-borderline` |

### TC-21.4 Result Entry — Trend arrows
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir Hemoglobin: `15.0` (précédent: `14.2`) | Trend: up (arrow-up) |
| 2 | Saisir Creatinine: `0.7` (précédent: `0.9`) | Trend: down (arrow-down) |
| 3 | Saisir WBC: `7.8` (précédent: `7.8`) | Trend: stable (minus) |

### TC-21.5 Result Entry — Save Draft
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir quelques valeurs | — |
| 2 | Saisir notes: `Partial results, follow-up needed` | — |
| 3 | Cliquer "Save Draft" | Button loading |
| 4 | Appel API `updateReport(id)` + `updateReportStatus(id, 'DRAFT')` | 200 OK |
| 5 | Vérifier message succès | "Draft saved" |
| 6 | Vérifier rester sur la page | Pas de redirection |

### TC-21.6 Result Entry — Verify & Release
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Saisir toutes les valeurs | — |
| 2 | Saisir notes interprétation | — |
| 3 | Cliquer "Verify & Release" | Button loading |
| 4 | Appel API `updateReport(id)` + `updateReportStatus(id, 'RELEASED')` | 200 OK |
| 5 | Vérifier released state | `released=true`: table masquée, icône check-circle |
| 6 | Vérifier message | "Released" affiché |
| 7 | Vérifier auto-redirect | Redirect vers `/reports` après 2s |

### TC-21.7 Result Entry — Back navigation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Back | Redirect vers `/reports` |

---

## 22. LABORATORIST — REPORT LIST & VIEW

### TC-22.1 Report List — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | → `/reports` | Table rapports |
| 2 | Vérifier colonnes | Report Name, Patient, Sample ID, Result, Test Date, Actions |
| 3 | Vérifier actions | View (tous), Edit (LAB/Admin), Delete (LAB/Admin) |

### TC-22.2 Report List — View Details
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer View (oeil) | Redirect vers `/reports/{id}` |
| 2 | Vérifier rapport détaillé | Données du rapport affichées |

---

## 23. PATIENT DASHBOARD

### TC-23.1 Patient Dashboard — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Se connecter patient | Dashboard patient |
| 2 | Vérifier greeting | Bonjour message |
| 3 | Vérifier Next Appointment Hero | Prochain RDV en carte gradient |
| 4 | Vérifier Recent Appointments | Liste des RDV récents |
| 5 | Vérifier Quick Actions | — |

### TC-23.2 Patient Dashboard — Empty State (no appointments)
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Patient sans RDV | Hero card absent ou vide |
| 2 | Vérifier empty state | Message indiquant aucun RDV |

---

## 24. PATIENT — PROFILE & PORTAL

### TC-24.1 Patient Profile — Affichage
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Patient → `/patientprofile` | Skeleton loading |
| 2 | Vérifier hero header | Avatar, name, role tag, email |
| 3 | Vérifier 4 tabs | Profile, Health, Appointments, Messages |

### TC-24.2 Patient Profile — Tab Profile
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Tab "Profile" actif | — |
| 2 | Vérifier champs | Email, Phone, CIN, AMO, Age, Gender, Address, Language |
| 3 | Tous avec fallback "—" si vide | — |

### TC-24.3 Patient Profile — Tab Health
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Tab "Health" actif | — |
| 2 | Vérifier Allergies | Liste ou empty state |
| 3 | Vérifier Medical History | Liste ou empty state |
| 4 | Vérifier Medications | Liste prescriptions ou empty state |

### TC-24.4 Patient Profile — Tab Appointments
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Tab "Appointments" actif | — |
| 2 | Vérifier Upcoming | RDV futurs ou empty |
| 3 | Vérifier Recent | RDV passés ou empty |

### TC-24.5 Patient Profile — Edit via Drawer
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Edit (pencil) | Drawer ouvert avec formulaire |
| 2 | Modifier name | Champ modifié |
| 3 | Modifier phone | Champ modifié |
| 4 | Modifier address | Champ modifié |
| 5 | Cliquer Save | Appel API updateUser, toast succès |
| 6 | Vérifier drawer fermé | — |
| 7 | Vérifier profil mis à jour | Nouvelles valeurs affichées |

### TC-24.6 Patient Profile — Edit Validation
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Vider le champ name | Erreur "Name is required" |
| 2 | Vider le champ email | Erreur "Email is required" |
| 3 | Saisir email invalide | Erreur "Email format" |
| 4 | Cliquer Save | Pas d'appel API |

---

## 25. PATIENT — APPOINTMENT BOOKING WIZARD

### TC-25.1 Booking Wizard — From Patient Dashboard
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer "Book Appointment" depuis dashboard patient | Redirect vers `/doappointment` |
| 2 | Wizard affiché en mode non-embedded | 4 steps |

### TC-25.2 Booking Wizard — Dates disponibles
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Sélectionner département | Doctors chargés |
| 2 | Sélectionner doctor | Avancer au Step 2 |
| 3 | Vérifier dates | 14 prochains jours ouvrables (Mon-Fri) |
| 4 | Vérifier week-end exclus | Pas de samedi/dimanche |
| 5 | Cliquer date d'aujourd'hui | Créneaux futurs uniquement (pas les heures passées) |
| 6 | Cliquer une date future | Tous les créneaux affichés |

### TC-25.3 Booking Wizard — Time slots exclus
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Sélectionner date + doctor | — |
| 2 | Vérifier créneaux booked exclus | Heures déjà réservées non affichées |
| 3 | Vérifier créneaux disponibles | Matin 09:00-11:30, Après-midi 15:00-17:30 |

---

## 26. SETTINGS

### TC-26.1 Language Settings — Switch FR→EN
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Settings → Language | Page settings langue |
| 2 | Sélectionner English | — |
| 3 | Vérifier interface | Tous les textes switchent en anglais |
| 4 | Vérifier localStorage | `lang: 'en'` |

### TC-26.2 Language Settings — Switch EN→FR
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Sélectionner Français | — |
| 2 | Vérifier interface | Tous les textes en français |
| 3 | Vérifier localStorage | `lang: 'fr'` |

### TC-26.3 Appearance Settings — Dark Mode
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Settings → Appearance | Page thème |
| 2 | Activer Dark Mode | — |
| 3 | Vérifier body class | `document.body.classList.contains('dark-mode')` |
| 4 | Vérifier sidebar | Fond sombre `#0f172a` |
| 5 | Vérifier tokens CSS | Variables dark mode actives |
| 6 | Désactiver Dark Mode | Revert au light |

### TC-26.4 Appearance Settings — Persistence
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Activer Dark Mode | — |
| 2 | Recharger la page | Dark mode toujours actif |
| 3 | Vérifier localStorage | `theme: 'dark'` |

### TC-26.5 Change Password
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer Settings → Change Password | Formulaire |
| 2 | Saisir current password | — |
| 3 | Saisir new password | — |
| 4 | Saisir confirmation | — |
| 5 | Cliquer Enregistrer | Appel API |
| 6 | Vérifier toast succès | — |

---

## 27. NOTIFICATIONS

### TC-27.1 Notification Dropdown — Open/Close
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Cliquer icône cloche | Dropdown ouvert |
| 2 | Vérifier header | "Notifications" + "Mark All Read" + "Refresh" |
| 3 | Vérifier badge count | Nombre de non-lues |
| 4 | Cliquer en dehors du dropdown | Dropdown fermé |

### TC-27.2 Notification Dropdown — Mark All Read
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Ouvrir dropdown | Non-lues présentes |
| 2 | Cliquer "Mark All Read" | Toutes marquées comme lues |
| 3 | Vérifier badge | Disparu ou à 0 |

### TC-27.3 Notification Dropdown — Dismiss
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Ouvrir dropdown | — |
| 2 | Cliquer X sur une notification | Notification supprimée de la liste |

### TC-27.4 Notification Types — Icons
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Vérifier notification "pending" | Icône pi-clock, classe tone-warning |
| 2 | Vérifier notification "late" | Icône exclamation-triangle, tone-danger |
| 3 | Vérifier notification "arrived" | Icône user-check, tone-success |
| 4 | Vérifier notification "upcoming" | Icône hourglass, tone-info |

### TC-27.5 Notifications — Empty state
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Pas de notifications | Icône bell-slash + "No notifications" |

---

## 28. RESPONSIVE & MOBILE

### TC-28.1 Sidebar — Mobile drawer
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Réduire viewport à 768px | Layout responsive |
| 2 | Vérifier sidebar | Masquée, remplacement par icône hamburger |
| 3 | Cliquer hamburger | Drawer sidebar ouvert |
| 4 | Cliquer lien | Navigation + drawer fermé |

### TC-28.2 Tables — Responsive cards
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Réduire viewport à 768px | Tables en mode card |
| 2 | Vérifier chaque cellule | `data-label` affiché comme titre |
| 3 | Vérifier `@media (hover: none)` | Fallback tactiles |

### TC-28.3 Buttons — Touch targets
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Mode mobile (touch) | — |
| 2 | Vérifier buttons | `min-height: 44px`, `min-width: 44px` |

### TC-28.4 Wizard — Mobile
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Booking wizard en 768px | Formulaire pleine largeur |
| 2 | Vérifier navigation steps | Steps visibles, scroll si besoin |

---

## 29. DARK MODE

### TC-29.1 Dark Mode — Dashboard tokens
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Activer dark mode | — |
| 2 | Vérifier sidebar background | `#0f172a` |
| 3 | Vérifier card backgrounds | `--atlas-surface-*` dark values |
| 4 | Vérifier text colors | `--atlas-text-*` adaptés au dark |
| 5 | Vérifier status badges | 18 propriétés `--atlas-status-*-bg/text` dark mode |

### TC-29.2 Dark Mode — All status badge colors
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Dark mode activé | — |
| 2 | Vérifier badge ARRIVED | `--atlas-status-success-bg/text` dark |
| 3 | Vérifier badge PENDING | `--atlas-status-warning-bg/text` dark |
| 4 | Vérifier badge CANCELLED | `--atlas-status-danger-bg/text` dark |
| 5 | Vérifier badge COMPLETED | `--atlas-status-secondary-bg/text` dark |

### TC-29.3 Dark Mode — Tables
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Dark mode + page avec tableau | — |
| 2 | Vérifier row hover | Couleur adaptée dark |
| 3 | Vérifier striped rows | Zebra dark |

---

## 30. i18n

### TC-30.1 i18n — All pages switch language
Pour CHAQUE page listée ci-dessous, tester le switch FR↔EN:
| Page | Route | Vérifier textes traduits |
|------|-------|-------------------------|
| Login | `/login` | Titre, labels, boutons |
| Register | `/register` | Titre, labels, boutons |
| Dashboard Admin | `/dashboard` | KPI labels, quick actions |
| Dashboard Doctor | `/dashboard` | Greeting, next patient |
| Dashboard Nurse | `/dashboard` | Summary labels |
| User List | `/user-list` | Headers, boutons, filtres |
| Medicine List | `/medicines` | Headers, filtres |
| Appointment List | `/appointment-list` | Headers, filtres |
| Vitals | `/vitals` | Labels, placeholders, messages |
| Rx Review | `/prescription-review/1` | Checklist labels, boutons |
| Result Entry | `/result-entry/1` | Parameter names, boutons |
| Billing Dashboard | `/billing-dashboard` | Stat labels |
| Patient Profile | `/patientprofile` | Tab labels, field labels |

### TC-30.2 i18n — Language persistence
| Étape | Action | Résultat attendu |
|-------|--------|-----------------|
| 1 | Switcher en EN | Interface anglaise |
| 2 | Recharger la page | Reste en EN |
| 3 | Se déconnecter puis reconnexion | Reste en EN |
| 4 | Vérifier localStorage | `lang: 'en'` persisté |

---

## MATRICE DE COUVERTURE PAR RÔLE

| Rôle | Login | Dashboard | CRUD Pages | Workflow Pages | Total Scénarios |
|------|-------|-----------|------------|----------------|-----------------|
| Admin | TC-1.1–1.11 | TC-3.1–3.3 | TC-4,5,6 | — | ~25 |
| Doctor | TC-1.1 | TC-7.1–7.2 | TC-9 | TC-8 | ~15 |
| Nurse | TC-1.1 | TC-10.1 | — | TC-11 | ~10 |
| Receptionist | TC-1.1 | TC-12.1 | TC-13 | — | ~15 |
| Pharmacist | TC-1.1 | TC-14.1 | TC-15,18 | TC-16,17 | ~20 |
| Lab | TC-1.1 | TC-19.1–19.2 | TC-20,22 | TC-21 | ~12 |
| Patient | TC-1.1 | TC-23.1–23.2 | TC-24 | TC-25 | ~10 |
| **Shared** | — | — | — | TC-27,28,29,30 | ~20 |
| **TOTAL** | | | | | **~130** |
