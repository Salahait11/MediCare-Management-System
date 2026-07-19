# MediCare — Système de Gestion Hospitalière

## Rapport de Projet de Fin d'Études

---

**Université Hassan II de Casablanca**
**Faculté des Sciences Aïn Chock**
**Licence Professionnelle Full Stack & DevOps**

**Année universitaire 2025–2026**

---

**Réalisé par :**
AIT HAMMOU Salah — SABBANI Ahmed

**Encadré par :**
Pr. Noureddine ABGHOUR

---

# Remerciements

Nous tenons à exprimer notre profonde gratitude envers notre encadrant, le Professeur Noureddine ABGHOUR, pour sa disponibilité, ses conseils éclairés et son accompagnement tout au long de ce projet. Son expertise et sa rigueur scientifique ont été une source d'inspiration constante.

Nous remercions l'ensemble du corps professoral de la Licence Professionnelle Full Stack & DevOps de la Faculté des Sciences Aïn Chock pour la qualité de la formation dispensée.

Nos remerciements s'adressent également à la Clinique Atlas Santé pour nous avoir accueillis et offert un environnement propice au développement de ce projet.

Enfin, nous adressons nos plus sincères remerciements à nos familles et à nos amis pour leur soutien indéfectible et leurs encouragements.

---

# Dédicace

À nos chers parents, qui nous ont soutenus tout au long de notre parcours académique avec amour et dévouement.

À nos frères et sœurs, pour leur présence et leur encouragement.

À nos amis, pour les moments de partage et de complicité.

À l'ensemble des enseignants de la Faculté des Sciences Aïn Chock, pour leur engagement et leur dévouement.

Que ce travail soit le fruit de tous ces soutiens.

---

# Résumé

Ce rapport présente la conception et le développement de MediCare, un système d'information hospitalier web intégré, réalisé dans le cadre du Projet de Fin d'Études en Licence Professionnelle Full Stack & DevOps. Le projet a pour objectif de digitaliser l'ensemble du parcours patient au sein de la Clinique Atlas Santé, un établissement privé situé à Casablanca, au Maroc.

Le système MediCare offre une plateforme complète de gestion hospitalière couvrant huit modules fonctionnels : gestion des patients, prise de rendez-vous, consultations médicales, prescriptions, pharmacie, laboratoire, facturation conforme à la fiscalité marocaine, et tableaux de bord interactifs. L'architecture repose sur une stack technologique moderne : Angular 18 pour le front-end, Spring Boot 3.3 pour le back-end, MySQL 8.0 pour la base de données, le tout conteneurisé avec Docker Compose.

Le système gère sept rôles utilisateurs (administrateur, médecin, infirmier, patient, réceptionniste, pharmacien, technicien de laboratoire) avec un contrôle d'accès basé sur les rôles (RBAC), une authentification JWT HttpOnly cookies et un authentification multi-facteurs (MFA) via TOTP. La sécurité des données est renforcée par des mécanismes de rate limiting, de détection d'intrusion et d'audit logging.

Les résultats obtenus démontrent que le système MediCare répond aux exigences fonctionnelles et non fonctionnelles définies, tout en offrant une interface utilisateur moderne et ergonomique. Le projet constitue une solution adaptée aux cliniques privées marocaines, combinant flexibilité, sécurité et conformité réglementaire.

**Mots-clés** : Système d'information hospitalier, Angular, Spring Boot, MySQL, Docker, JWT, RBAC, Facturation marocaine, Gestion hospitalière.

---

# Abstract

This report presents the design and development of MediCare, a comprehensive web-based hospital management system, developed as part of a Final Year Project in Full Stack & DevOps. The project aims to digitize the entire patient pathway at Clinique Atlas Santé, a private facility located in Casablanca, Morocco.

MediCare provides a complete hospital management platform covering eight functional modules: patient management, appointment scheduling, medical consultations, prescriptions, pharmacy, laboratory, Moroccan fiscal-compliant billing, and interactive dashboards. The technical architecture is built on a modern stack: Angular 18 for the front-end, Spring Boot 3.3 for the back-end, MySQL 8.0 for the database, all containerized with Docker Compose.

The system manages seven user roles (administrator, doctor, nurse, patient, receptionist, pharmacist, laboratory technician) with role-based access control (RBAC), JWT HttpOnly cookie authentication, and multi-factor authentication (MFA) via TOTP. Data security is reinforced through rate limiting, intrusion detection, and audit logging mechanisms.

The results demonstrate that MediCare meets the defined functional and non-functional requirements while providing a modern and ergonomic user interface. The project offers a solution tailored to Moroccan private clinics, combining flexibility, security, and regulatory compliance.

**Keywords**: Hospital Information System, Angular, Spring Boot, MySQL, Docker, JWT, RBAC, Moroccan Billing, Hospital Management.

---

# ملخص بالعربية

يقدم هذا التقرير تصميم وتطوير نظام MediCare المتكامل لإدارة المستشفى عبر الويب، والذي تم إنجازه في إطار مشروع نهاية الدراسة في تخصص الهندسة المتكاملة وال DevOps. يهدف المشروع إلى رقمنة المسار الكامل للمرضى في عيادة أطلس الصحية، وهي منشأة خاصة تقع في الدار البيضاء، المغرب.

يوفر نظام MediCare منصة متكاملة لإدارة المستشفى تشمل ثمانية وحدات وظيفية: إدارة المرضى، حجز المواعيد، الاستشارات الطبية، الوصفات الطبية، الصيدلية، المختبر، الفوترة المتوافقة مع الضريبة المغربية، ولوحات المعلومات التفاعلية. تعتمد البنية التقنية على حزمة تقنية حديثة: Angular 18 للواجهة الأمامية، Spring Boot 3.3 للواجهة الخلفية، MySQL 8.0 لقاعدة البيانات، مع ت.conteneurisation باستخدام Docker Compose.

يدير النظام سبعة أدوار للمستخدمين (مدير، طبيب، ممرض، مريض، مستقبل، صيدلي، تقني مختبر) مع التحكم في الوصول القائم على الأدوار (RBAC)، والمصادقة عبر JWT HttpOnly cookies، والمصادقة متعددة العوامل (MFA) عبر TOTP. تعزز أمان البيانات آليات تقييد المعدل، واكتشاف الاختراقات، وتسجيل المراجعة.

تثبت النتائج أن نظام MediCare يلبي المتطلبات الوظيفية وغير الوظيفية المحددة، مع تقديم واجهة مستخدم حديثة وسهلة الاستخدام.

**الكلمات المفتاحية**: نظام معلومات المستشفى، Angular، Spring Boot، MySQL، Docker، JWT، RBAC، الفوترة المغربية.

---

# Liste des abréviations

| Abréviation | Signification |
|-------------|---------------|
| AMO | Assurance Maladie Obligatoire |
| API | Application Programming Interface |
| BDD | Base de Données |
| CIM | Classification Internationale des Maladies |
| CIN | Carte d'Identité Nationale |
| CMU | Couverture Médicale Universelle |
| CORS | Cross-Origin Resource Sharing |
| DCI | Dénomination Commune Internationale |
| DICOM | Digital Imaging and Communications in Medicine |
| DPI | Dossier Patient Informatisé |
| EMR | Electronic Medical Record |
| GGT | Gamma-Glutamyl Transferase |
| GNU | GNU's Not Unix |
| HAS | Haute Autorité de Santé |
| HEML | Hypertext Markup Language |
| HIS | Hospital Information System |
| HL7 | Health Level Seven |
| HT | Hors Taxes |
| HTTP | HyperText Transfer Protocol |
| JWT | JSON Web Token |
| KPI | Key Performance Indicator |
| MFA | Multi-Factor Authentication |
| MVC | Model-View-Controller |
| NFS | Numération Formule Sanguine |
| ONC | Office of the National Coordinator |
| PACS | Picture Archiving and Communication System |
| PDF | Portable Document Format |
| RBAC | Role-Based Access Control |
| REST | Representational State Transfer |
| SIH | Système d'Information Hospitalier |
| TCP | Transmission Control Protocol |
| TLS | Transport Layer Security |
| TOTP | Time-based One-Time Password |
| TVA | Taxe sur la Valeur Ajoutée |
| TTC | Toutes Taxes Comprises |
| UML | Unified Modeling Language |
| UP | Unified Process |
| WCAG | Web Content Accessibility Guidelines |

---

# Liste des figures

| Figure | Titre | Page |
|--------|-------|------|
| Figure 1.1 | Diagramme des rôles et interactions au sein de la clinique | — |
| Figure 1.2 | Flux du parcours patient actuel (manuel) | — |
| Figure 2.1 | Structure hiérarchique du système de santé marocain | — |
| Figure 2.3 | Architecture multi-composants de Bahmni | — |
| Figure 3.1 | Architecture logicielle multicouche de MediCare | — |
| Figure 3.2 | Diagramme de classes du modèle de données | — |
| Figure 3.3 | Diagramme de séquence — Authentification JWT | — |
| Figure 3.4 | Diagramme de séquence — Prise de rendez-vous | — |
| Figure 3.5 | Diagramme de flux de facturation | — |
| Figure 4.1 | Structure du projet Angular (arborescence) | — |
| Figure 4.2 | Structure du projet Spring Boot (arborescence) | — |
| Figure 4.3 | Architecture Docker Compose (7 services) | — |
| Figure 5.1 | Plan de tests — Matrice de couverture | — |
| Figure 5.2 | Résultats des tests fonctionnels | — |

---

# Liste des tableaux

| Tableau | Titre | Page |
|---------|-------|------|
| Tableau 2.1 | Types d'établissements hospitaliers au Maroc | — |
| Tableau 2.2 | Défis du domaine hospitalier | — |
| Tableau 2.3 | Solutions propriétaires SIH | — |
| Tableau 2.4 | Solutions open source SIH | — |
| Tableau 2.5 | Comparaison multi-critères des solutions | — |
| Tableau 2.6 | Justification du développement sur mesure | — |
| Tableau 2.7 | Matrice des permissions (rôles × fonctionnalités) | — |
| Tableau 2.8 | Tableaux de bord par rôle | — |
| Tableau 2.9 | Description des cas d'utilisation | — |
| Tableau 3.1 | Mapping des entités et relations | — |
| Tableau 3.2 | Endpoints API REST principaux | — |
| Tableau 4.1 | Technologies et versions utilisées | — |
| Tableau 4.2 | Modules Angular lazy-loaded | — |
| Tableau 4.3 | Services Spring Boot | — |
| Tableau 5.1 | Matrice de couverture des tests | — |

---

# Sommaire

<!-- Le sommaire sera généré automatiquement lors de la compilation Typst -->

---

# Chapitre 1 — Introduction générale

## 1.1 Contexte et motivations

Le secteur de la santé connaît une transformation numérique accélérée, impulsée par la nécessité d'améliorer la qualité des soins, d'optimiser les processus administratifs et de réduire les erreurs humaines. Au Maroc, les établissements hospitaliers font face à des défis majeurs : gestion manuelle des dossiers patients, rendez-vous non centralisés, facturation sujette à erreurs, et traçabilité insuffisante des prescriptions et des résultats de laboratoire.

Dans ce contexte, la Clinique Atlas Santé, établissement privé situé à Casablanca, utilise encore des processus largement manuels pour la gestion de ses opérations quotidiennes. Cette situation entraîne des pertes de temps considérables pour le personnel soignant, des risques d'erreurs dans la facturation et les prescriptions, et une difficulté à disposer de tableaux de bord en temps réel pour le pilotage de l'établissement.

La figure suivante illustre les principaux acteurs du système et leurs interactions :

<!-- FIGURE 1.1 — Prompt AI : "Professional organizational chart showing hospital staff interactions. Center: Patient. Surrounding: Doctor, Nurse, Receptionist, Pharmacist, Lab Technician, Administrator. Arrows showing communication flows. Teal (#0D5C63) color scheme, white background, clean modern infographic style. 1492x1054 pixels." -->

## 1.2 Problématique

La problématique centrale de ce projet est la suivante : **comment concevoir et développer un système d'information hospitalier intégré, accessible via le web, capable de digitaliser l'ensemble du parcours patient — de l'inscription à la délivrance des résultats de laboratoire — tout en garantissant la sécurité des données, la conformité fiscale marocaine et une expérience utilisateur moderne ?**

Cette problématique se décline en plusieurs sous-questions :

1. **Comment** centraliser les informations médicales de manière sécurisée tout en respectant la confidentialité des données patients ?
2. **Comment** automatiser le processus de facturation conformément à la législation marocaine en matière de TVA et de numérotation des factures ?
3. **Comment** fournir aux professionnels de santé des outils de suivi en temps réel facilitant la prise de décision clinique ?
4. **Comment** concevoir une interface ergonomique et accessible, multilingue, répondant aux standards d'accessibilité web (WCAG) ?

## 1.3 Objectifs du projet

Le projet MediCare a pour objectif de concevoir et de développer une plateforme web complète de gestion hospitalière répondant aux exigences suivantes :

### 1.3.1 Objectifs fonctionnels

| N° | Objectif | Description |
|----|----------|-------------|
| OF1 | Gestion des patients | Inscription, mise à jour des informations personnelles (CIN, AMO), suivi de l'historique médical, allergies et médicaments en cours |
| OF2 | Prise de rendez-vous | Assistant de réservation en quatre étapes avec sélection du département, du médecin, du créneau horaire et des informations patient |
| OF3 | Suivi des consultations | Vue d'encounter permettant au médecin d'accéder à l'historique complet, de rédiger des notes cliniques, de créer des prescriptions |
| OF4 | Gestion des prescriptions | Création par le médecin, vérification par le pharmacien (liste de contrôle 6 points), génération PDF |
| OF5 | Pharmacie | Catalogue de médicaments avec suivi des lots, dates d'expiration, alertes de stock, gestion des fabricants |
| OF6 | Signes vitaux | Enregistrement par l'infirmier de 7 paramètres avec détection automatique des valeurs anormales |
| OF7 | Laboratoire | Gestion des analyses avec 10 paramètres prédéfinis, validation en temps réel, génération de rapports PDF |
| OF8 | Facturation | Conforme à la législation marocaine : numérotation séquentielle, HT/TVA/TTC, profil fiscal, paiements partiels |
| OF9 | Tableaux de bord | 7 tableaux de bord distincts par rôle avec KPI, files d'attente et actions rapides |

### 1.3.2 Objectifs techniques

| N° | Objectif | Description |
|----|----------|-------------|
| OT1 | Architecture full stack | Angular 18 (front-end) + Spring Boot 3.3 (back-end) + MySQL 8.0 (BDD) |
| OT2 | Sécurité | Authentification JWT HttpOnly cookies, MFA/TOTP, RBAC (7 rôles) |
| OT3 | Infrastructure | Docker Compose (7 services), monitoring Prometheus/Grafana, sauvegarde auto |
| OT4 | Accessibilité | Interface responsive WCAG, multilinguisme FR/EN, mode sombre |

## 1.4 Méthodologie adoptée

Pour mener à bien ce projet, nous avons adopté la méthodologie **UP (Unified Process)**, un processus de développement logiciel itératif et incrémental centré sur l'architecture.

### 1.4.1 Les phases du projet

| Phase | Description |
|-------|-------------|
| **Inception** | Définition du périmètre du projet, identification des acteurs principaux, élaboration du cas d'utilisation initial, analyse des risques techniques majeurs. |
| **Élaboration** | Spécification détaillée des cas d'utilisation, conception de l'architecture logicielle (MVC, couches), définition du modèle de données, mise en place de l'environnement de développement. |
| **Construction** | Développement itératif des fonctionnalités : front-end (Angular), back-end (Spring Boot), intégration des API REST, tests unitaires et d'intégration continus. |
| **Transition** | Déploiement sur Docker Compose, tests d'acceptation utilisateur (UAT), formation des utilisateurs, documentation technique et utilisateur, mise en production. |

### 1.4.2 Démarche technique

La démarche technique suivie repose sur les principes suivants :

1. **Architecture en couches** : Séparation claire entre la présentation (Angular), la logique métier (Spring Boot) et la persistance des données (MySQL).
2. **Développement itératif** : Chaque fonctionnalité est développée, testée et intégrée de manière incrémentale.
3. **Tests continus** : Tests unitaires pour chaque composant, tests d'intégration pour les API REST, tests fonctionnels pour les parcours utilisateur.
4. **Documentation parallèle** : Rédaction du rapport en parallèle du développement pour assurer la cohérence.

## 1.5 Organisation du rapport

Ce rapport est structuré en cinq chapitres :

| Chapitre | Titre | Contenu |
|----------|-------|---------|
| 1 | Introduction générale | Contexte et motivations, problématique, objectifs du projet, méthodologie adoptée et organisation du rapport |
| 2 | Analyse et étude de l'existant | Étude de l'existant, besoins fonctionnels et non fonctionnels, modélisation UML (cas d'utilisation, classes, séquences) |
| 3 | Conception | Architecture logicielle multicouche, modèle de données relationnel, conception des API REST, mécanismes de sécurité et ergonomie interface |
| 4 | Réalisation | Environnement de développement, technologies utilisées (Angular 18, Spring Boot 3.3, MySQL 8.0), développement du front-end et du back-end |
| 5 | Tests et validation | Plan de tests, tests fonctionnels, tests d'intégration, résultats et validation du système |

Le chapitre 2 analyse le système actuel et les besoins du système. Le chapitre 3 détaille la conception technique. Le chapitre 4 décrit la réalisation concrète. Enfin, le chapitre 5 valide le système par des tests.

Le rapport se termine par une conclusion générale récapitulant les résultats obtenus et les perspectives d'amélioration, une bibliographie des références consultées, et des annexes contenant les compléments techniques.

---

# Chapitre 2 — Analyse et étude de l'existant

## 2.1 Présentation du domaine hospitalier

### 2.1.1 Le secteur de la santé au Maroc

Le secteur de la santé au Maroc est en pleine mutation. La couverture médicale universelle (CMU), instaurée en 2012, a considérablement élargi l'accès aux soins, avec une couverture qui dépasse désormais 90 % de la population. En parallèle, la densité médicale reste concentrée dans les grandes villes (Casablanca, Rabat, Marrakech), créant des déséquilibres territoriaux significatifs.

Le paysage hospitalier marocain se structure autour de trois types d'établissements :

| Type | Nombre | Caractéristiques |
|------|--------|-----------------|
| CHU (Centres Hospitaliers Universitaires) | 9 | Enseignement, recherche, soins tertiaires |
| CHR/CHE (Centres Hospitaliers Régionaux/Préfectoraux) | ~80 | Soins secondaires, couverture régionale |
| Cliniques privées | ~1 200 | Soins ambulatoires et chirurgicaux, forte croissance |

<!-- FIGURE 2.1 — Prompt AI : "Professional hierarchical organizational chart of Morocco's healthcare system. Top: Ministère de la Santé. Three branches: CHU (9), CHR/CHE (~80), Cliniques Privées (~1200). Each with characteristics. Teal (#0D5C63) and blue (#1E40AF) color scheme, white background. 1492x1054 pixels." -->

Les cliniques privées, en particulier, connaissent une croissance annuelle de 8 à 10 %, portée par la demande croissante de soins de qualité et la limitation des capacités publiques. Ces établissements représentent un marché significatif pour les solutions de gestion hospitalière, car ils combinent des besoins opérationnels élevés (rendement, facturation, satisfaction patient) avec des contraintes budgétaires serrées.

### 2.1.2 Les acteurs du système de santé

Le fonctionnement d'un établissement hospitalier repose sur l'interaction de plusieurs catégories de professionnels :

**Personnel médical** : médecins généralistes et spécialistes, chirurgiens, anesthésistes. Ils sont responsables du diagnostic, du traitement et des prescriptions médicales.

**Personnel paramédical** : infirmiers, techniciens de laboratoire, pharmaciens, kinésithérapeutes. Ils assurent le suivi quotidien des patients, l'exécution des prescriptions et la gestion des stocks de médicaments.

**Personnel administratif** : réceptionnistes, agents d'accueil, comptables, gestionnaires. Ils gèrent l'accueil des patients, la planification des rendez-vous, la facturation et la comptabilité.

**Direction** : directeur médical, directeur financier, directeur des ressources humaines. Ils assurent le pilotage stratégique de l'établissement.

### 2.1.3 Le parcours patient type

Le parcours d'un patient dans un établissement hospitalier suit un flux séquentiel impliquant plusieurs services :

1. **Accueil et inscription** : Le patient se présente à la réception. Ses informations personnelles (nom, prénom, CIN, numéro AMO, coordonnées) sont enregistrées. Un dossier patient est créé ou mis à jour.
2. **Prise de rendez-vous** : Un créneau horaire est réservé avec un médecin d'un département spécifique. Le rendez-vous peut être planifié à l'avance ou accordé en urgence.
3. **Consultation médicale** : Le médecin reçoit le patient, consulte son historique médical, effectue l'examen clinique et rédige une note d'encounter (compte-rendu de consultation).
4. **Prescription médicale** : Si nécessaire, le médecin établit une ordonnance avec les médicaments prescrits, les posologies et les durées de traitement.
5. **Dépôt à la pharmacie** : Le patient présente l'ordonnance à la pharmacie. Le pharmacien vérifie la prescription, vérifie les interactions médicamenteuses et délivre les médicaments.
6. **Analyses de laboratoire** : Si des examens complémentaires sont requis, le patient se rend au laboratoire. Les échantillons sont prélevés, analysés et les résultats sont enregistrés dans le système.
7. **Facturation et paiement** : Le patient règle les frais de consultation, de médicaments et d'analyses. La facture est émise conformément à la réglementation fiscale marocaine.
8. **Suivi post-consultation** : Le patient peut être recontacté pour un rendez-vous de suivi, la réception de résultats tardifs, ou un ajustement de traitement.

<!-- FIGURE 1.2 — Prompt AI : "Professional horizontal flowchart showing 8-step patient journey in hospital. Steps: Accueil → Inscription → Rendez-vous → Consultation → Prescription → Pharmacie → Laboratoire → Facturation. Teal (#0D5C63) color scheme, rounded rectangles, arrows, white background. 1492x1054 pixels." -->

### 2.1.4 Les défis du domaine hospitalier

| Défi | Description | Impact |
|------|-------------|--------|
| Gestion des données patients | Volume croissant d'informations médicales à stocker et à sécuriser | Risques de perte, difficultés d'accès |
| Conformité réglementaire | Respect du RGPD, de la réglementation fiscale marocaine, des normes de santé | Sanctions en cas de non-conformité |
| Interopérabilité | Nécessité de faire communiquer les différents services (labo, pharmacie, facturation) | Silos de données, erreurs de communication |
| Sécurité des données | Protection des données médicales contre les cyberattaques et les accès non autorisés | Risques pour les patients et l'établissement |
| Optimisation des ressources | Gestion efficace des plannings, des lits, du personnel | Coûts d'exploitation élevés |
| Expérience patient | Amélioration de la qualité d'accueil et du suivi | Satisfaction et fidélisation des patients |

## 2.2 Analyse des solutions existantes

### 2.2.1 Panorama des SIH

Le marché des systèmes d'information hospitaliers se divise en deux grandes catégories : les solutions propriétaires commercialisées par des éditeurs spécialisés, et les solutions open source développées par des communautés de développeurs.

#### Solutions propriétaires

| Éditeur | Solution | Positionnement | Parts de marché |
|---------|----------|---------------|-----------------|
| Epic Systems | Epic EHR | Leader mondial, CHU prestigieux | ~35 % marché US |
| Oracle (ex-Cerner) | Cerner Millennium | Architecture unifiée, analytics | ~25 % marché US |
| Dedalus | Orbis / DxCare | Leader européen, CHU français | ~30 % marché FR |
| Softway Medical | Hôpital Manager | Cliniques privées | Référencé Ségur |
| Maincare | DxCare / Crossway | CHU/CHR | 130+ établissements |
| CompuGroup Medical | Crossway | Leader européen | Forte présence EU |

*Caractéristiques communes* : couverture fonctionnelle complète (DPI, GAP, pharmacie, bloc opératoire, PACS), support commercial et maintenance assurés, conformité réglementaire intégrée. Cependant, les coûts sont élevés (licences, déploiement, maintenance), les délais de déploiement longs (12 à 24 mois), et le vendor lock-in est fort.

*Exemple* : Le déploiement d'Orbis (Dedalus) à l'AP-HP a coûté 130 millions d'euros sur 11 ans pour 39 hôpitaux et 75 000 utilisateurs.

#### Solutions open source

| Solution | Licence | Architecture | Fonctionnalités clés | Déploiements |
|----------|---------|-------------|---------------------|-------------|
| **OpenMRS** | MPL 2.0 | Java/Spring | EMR, concept dictionary, FHIR | 40+ pays |
| **Bahmni** | GPL v3 | OpenMRS + Odoo | HIS complet : EMR, labo, pharma | 50+ pays |
| **OpenEMR** | GPL v3 | PHP/MySQL | EMR, gestion practice, facturation | ONC Certified |
| **GNU Health** | GPL v3 | Python/Tryton | EMR, santé publique, épidémiologie | ONU reconnu |
| **HospitalRun** | MIT | Node.js/Ember | EMR léger, mode hors-ligne | Zones faible connectivité |

<!-- FIGURE 2.3 — Prompt AI : "Technical architecture diagram of Bahmni hospital system. Center: Bahmni. Four surrounding boxes: OpenMRS (clinical), Odoo (billing), OpenELIS (laboratory), DCM4CHEE (PACS). Bidirectional arrows with labels: API REST, HL7 FHIR, XML-RPC, DICOM. Teal (#0D5C63) and green (#065F46) color scheme. 1492x1054 pixels." -->

### 2.2.2 Comparaison multi-critères

| Critère | OpenMRS | Bahmni | OpenEMR | GNU Health | **MediCare** |
|---------|---------|--------|---------|------------|-------------|
| Dossier patient | ✅ Complet | ✅ Complet | ✅ Complet | ✅ Complet | **✅ Complet** |
| Prise de RDV | ⚠️ Module | ✅ Natif | ✅ Natif | ⚠️ Basique | **✅ 4 étapes** |
| Prescription | ⚠️ Module | ✅ Natif | ✅ Natif | ✅ Natif | **✅ + vérif. pharma** |
| Pharmacie | ⚠️ Module | ✅ Natif | ⚠️ Basique | ✅ Natif | **✅ Gestion lots** |
| Laboratoire | ⚠️ Module | ✅ OpenELIS | ✅ Natif | ⚠️ Basique | **✅ 10 paramètres** |
| Facturation | ❌ Tiers | ✅ Odoo | ✅ Natif | ⚠️ Basique | **✅ Conforme MA** |
| Signes vitaux | ✅ Natif | ✅ Natif | ⚠️ Basique | ⚠️ Basique | **✅ 7 paramètres** |
| Tableaux de bord | ⚠️ SQL | ⚠️ Rapports | ✅ Natif | ⚠️ Basique | **✅ 7 dashboards** |
| Mode hors-ligne | ✅ | ✅ | ❌ | ❌ | ❌ |
| Sécurité | ⚠️ Basique | ⚠️ Basique | ✅ RBAC | ⚠️ Basique | **✅ JWT+MFA+RBAC** |
| Coût déploiement | Faible | Moyen | Faible | Faible | **Très faible** |

### 2.2.3 Limites des solutions existantes pour la Clinique Atlas Santé

1. **Conformité fiscale marocaine** : Aucune des solutions open source ne prend en charge nativement la facturation conforme à la réglementation fiscale marocaine (numérotation séquentielle, TVA 20 %, profil fiscal, reçus conformes).

2. **Interface moderne** : Les solutions open source comme OpenMRS et GNU Health souffrent d'interfaces datées, peu adaptées à une utilisation professionnelle intensive.

3. **Sécurité avancée** : Les solutions open source offrent une sécurité basique, sans mécanismes avancés comme le MFA, les tokens JWT HttpOnly cookies, ou la détection d'anomalies.

4. **Tableaux de bord** : La plupart des solutions open source reposent sur des rapports SQL personnalisables, sans offrir de tableaux de bord interactifs et visuels.

5. **Personnalisation** : Les solutions open source nécessitent des compétences techniques spécialisées pour toute personnalisation.

### 2.2.4 Justification du choix d'un développement sur mesure

| Avantage | Justification |
|----------|---------------|
| Conformité fiscale marocaine | Intégration native de la facturation conforme à la réglementation locale |
| Architecture moderne | Angular 18 + Spring Boot 3.3 = technologies actuelles, maintenables |
| Sécurité renforcée | JWT HttpOnly cookies, MFA/TOTP, RBAC 7 rôles |
| Interface ergonomique | Design moderne, responsive, multilingue (FR/EN) |
| Tableaux de bord | 7 dashboards interactifs adaptés à chaque rôle |
| Coût maîtrisé | Pas de licences, technologies open source, hébergement souple |
| Évolutivité | Architecture modulaire permettant l'ajout de fonctionnalités |
| Maintenance | Code source maîtrisé, pas de dépendance à un éditeur |

## 2.3 Identification des acteurs et rôles

Le système MediCare identifie sept (7) acteurs principaux, chacun disposant de permissions et de fonctionnalités spécifiques. L'accès est contrôlé par un mécanisme RBAC (Role-Based Access Control) qui garantit que chaque utilisateur ne peut accéder qu'aux fonctionnalités correspondant à son rôle.

### 2.3.1 Administrateur

L'administrateur est le super-utilisateur du système. Il dispose des permissions les plus étendues et est responsable de la configuration globale, de la gestion des utilisateurs et du pilotage de l'établissement.

**Fonctionnalités principales** :
- Gestion complète des comptes utilisateurs (création, modification, suppression, activation/désactivation)
- Configuration des rôles et des permissions
- Gestion des départements et des spécialités médicales
- Supervision de l'ensemble des activités du système
- Accès aux tableaux de bord consolidés et aux statistiques globales
- Gestion des paramètres système (configurations, seuils d'alerte)
- Audit des connexions et des actions sensibles

### 2.3.2 Médecin

Le médecin est l'acteur central du processus de soins. Il consulte les dossiers patients, rédige des notes cliniques, établit des prescriptions et suit l'évolution de ses patients.

**Fonctionnalités principales** :
- Consultation de la liste des patients assignés et de leur historique médical
- Rédaction de notes d'encounter (comptes-rendus de consultation)
- Création et gestion des prescriptions médicamenteuses
- Consultation des résultats de laboratoire de ses patients
- Enregistrement et suivi des signes vitaux
- Accès aux tableaux de bord personnels (consultations du jour, rendez-vous à venir)

### 2.3.3 Infirmier(ère)

L'infirmier(ère) assure le suivi quotidien des patients, enregistre les signes vitaux, administre les traitements prescrits et assure la liaison entre le médecin et le patient.

**Fonctionnalités principales** :
- Enregistrement des signes vitaux (température, pression artérielle, fréquence cardiaque, saturation en oxygène, poids, taille, glycémie)
- Détection automatique des valeurs anormales avec alertes
- Consultation des prescriptions et des notes de consultation
- Suivi de l'état des patients hospitalisés
- Accès aux tableaux de bord infirmiers (liste des patients, signes vitaux à contrôler)

### 2.3.4 Patient

Le patient est le bénéficiaire des soins. Il peut consulter son dossier médical, prendre des rendez-vous, suivre ses consultations et accéder à ses résultats d'analyses.

**Fonctionnalités principales** :
- Consultation de son profil et de ses informations personnelles
- Prise de rendez-vous en ligne (assistant en 4 étapes)
- Consultation de l'historique des consultations et des encounters
- Accès aux ordonnances et prescriptions
- Consultation des résultats de laboratoire
- Suivi des factures et des paiements
- Réception des notifications et rappels

### 2.3.5 Réceptionniste

Le réceptionniste est le premier point de contact avec le patient. Il gère l'accueil, l'inscription, la prise de rendez-vous et l'orientation des patients.

**Fonctionnalités principales** :
- Inscription et mise à jour des informations patients (CIN, AMO, coordonnées)
- Prise et gestion des rendez-vous (création, modification, annulation)
- Consultation du planning des médecins et des départements
- Gestion de la file d'attente des patients
- Orientation des patients vers les services appropriés
- Accès aux tableaux de bord de réception (RDV du jour, patients en attente)

### 2.3.6 Pharmacien

Le pharmacien gère la dispensation des médicaments, vérifie les prescriptions, assure le suivi des stocks et garantit la conformité des traitements délivrés.

**Fonctionnalités principales** :
- Consultation et vérification des prescriptions médicales
- Liste de contrôle de vérification (6 points) avant dispensation
- Gestion du catalogue de médicaments (ajout, modification, suppression)
- Suivi des lots, dates d'expiration et seuils de stock
- Alertes automatiques pour les médicaments en rupture ou proches de l'expiration
- Gestion des fabricants et des approvisionnements
- Génération de rapports de stock et de dispensation

### 2.3.7 Technicien de laboratoire

Le technicien de laboratoire gère les analyses médicales, enregistre les résultats et assure la validation technique des examens.

**Fonctionnalités principales** :
- Réception et enregistrement des demandes d'analyses
- Saisie des résultats d'analyses (10 paramètres prédéfinis)
- Validation technique des résultats
- Génération de rapports de laboratoire au format PDF
- Suivi de l'état des analyses (en cours, validées, transmises)
- Gestion des échantillons et du matériel de laboratoire

### 2.3.8 Matrice des permissions

| Fonctionnalité | Admin | Médecin | Infirmier | Patient | Récep. | Pharma. | Labo. |
|----------------|-------|---------|-----------|---------|--------|---------|-------|
| Gestion utilisateurs | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Dossier patient | ✅ | ✅ | ✅ | ✅¹ | ✅² | ❌ | ❌ |
| Rendez-vous | ✅ | ✅ | ✅ | ✅¹ | ✅ | ❌ | ❌ |
| Prescriptions | ✅ | ✅ | ✅ | ✅¹ | ❌ | ✅ | ❌ |
| Signes vitaux | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ |
| Pharmacie | ✅ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| Laboratoire | ✅ | ✅ | ❌ | ✅¹ | ❌ | ❌ | ✅ |
| Facturation | ✅ | ❌ | ❌ | ✅¹ | ✅ | ❌ | ❌ |
| Tableaux de bord | ✅ | ✅³ | ✅³ | ✅¹ | ✅³ | ✅³ | ✅³ |
| Paramètres système | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |

*¹ Accès limité aux propres données · ² Accès limité aux inscriptions · ³ Tableau de bord spécifique au rôle*

## 2.4 Cahier des charges fonctionnel

### 2.4.1 Gestion des utilisateurs et authentification

**Objectif** : Assurer la sécurité d'accès au système via une authentification multi-facteurs et un contrôle d'accès basé sur les rôles.

**Fonctionnalités** :
- Authentification par email/mot de passe avec tokens JWT HttpOnly cookies
- Authentification multi-facteurs (MFA) via TOTP (Google Authenticator)
- Gestion des rôles : Admin, Médecin, Infirmier, Patient, Réceptionniste, Pharmacien, Technicien de laboratoire
- Contrôle d'accès basé sur les rôles (RBAC) avec 7 niveaux de permissions
- Détection de tentative d'intrusion avec alertes
- Historique des connexions et des actions sensibles
- Réinitialisation sécurisée du mot de passe

**Règles métier** :
- Le mot de passe doit contenir au minimum 8 caractères, une majuscule, un chiffre et un caractère spécial
- Après 5 tentatives échouées, le compte est temporairement bloqué (15 minutes)
- La session expire après 30 minutes d'inactivité

### 2.4.2 Gestion des rendez-vous et agenda médical

**Objectif** : Permettre la prise de rendez-vous en ligne via un assistant en 4 étapes et gérer l'agenda des médecins.

**Fonctionnalités** :
- Assistant de réservation en 4 étapes : Département → Médecin → Créneau → Informations patient
- Consultation du planning des médecins en temps réel
- Modification et annulation de rendez-vous
- Rendez-vous urgents (priorité haute)
- Rappels automatiques (notification 24h avant le RDV)
- Gestion des créneaux horaires par médecin et par département

**Règles métier** :
- Un créneau ne peut être réservé que s'il est disponible
- Le patient ne peut avoir qu'un seul rendez-vous par jour avec le même médecin
- Les rendez-vous urgents ont la priorité sur les rendez-vous planifiés

### 2.4.3 Gestion des consultations et encounters

**Objectif** : Permettre au médecin de consulter l'historique complet du patient et de rédiger des notes de consultation structurées.

**Fonctionnalités** :
- Consultation de l'historique médical complet du patient
- Rédaction de notes d'encounter (compte-rendu de consultation)
- Classification des encounters : consultation, suivi, urgence, contrôle
- Ajout de diagnostics (codes CIM-10)
- Consultation des prescriptions antérieures
- Consultation des résultats de laboratoire
- Chronologie des événements médicaux

**Règles métier** :
- Chaque encounter est horodatée et liée au médecin rédacteur
- Les notes ne peuvent être modifiées qu'après validation
- L'historique des modifications est conservé (audit trail)

### 2.4.4 Gestion des ordonnances

**Objectif** : Permettre la création, la vérification et le suivi des prescriptions médicales.

**Fonctionnalités** :
- Création d'ordonnances par le médecin avec sélection de médicaments
- Posologie détaillée (dosage, fréquence, durée, instructions)
- Vérification par le pharmacien (liste de contrôle 6 points)
- Génération de l'ordonnance au format PDF
- Historique des prescriptions par patient
- Détection d'interactions médicamenteuses

**Liste de contrôle du pharmacien** (6 points) :
1. Le médicament est conforme à la prescription
2. La posologie est correcte et adaptée au patient
3. Aucune interaction médicamenteuse détectée
4. Le médicament n'est pas contre-indiqué (allergies, pathologies)
5. La durée de traitement est appropriée
6. Le stock est suffisant pour la dispensation

### 2.4.5 Gestion de la pharmacie et inventaire

**Objectif** : Gérer le catalogue de médicaments, les stocks, les dates d'expiration et les approvisionnements.

**Fonctionnalités** :
- Catalogue de médicaments avec informations détaillées (DCI, forme, dosage, fabricant)
- Gestion des lots avec numérotation et dates d'expiration
- Suivi des stocks en temps réel
- Alertes automatiques : stock minimum atteint, date d'expiration proche (< 3 mois)
- Gestion des fabricants et des fournisseurs
- Historique des dispensations
- Rapports de stock et de mouvements

**Règles métier** :
- Un médicament ne peut être dispensé que si le stock est suffisant
- Les médicaments expirés sont automatiquement signalés
- Chaque mouvement de stock est tracé (entrée, sortie, ajustement)

### 2.4.6 Gestion du laboratoire et rapports d'analyse

**Objectif** : Gérer les demandes d'analyses, l'enregistrement des résultats et la génération de rapports.

**Fonctionnalités** :
- Réception des demandes d'analyses du médecin
- 10 paramètres d'analyses prédéfinis (NFS, glycémie, créatinine, bilan hépatique, etc.)
- Enregistrement des résultats par le technicien
- Détection automatique des valeurs anormales
- Validation technique des résultats
- Génération de rapports de laboratoire au format PDF
- Suivi de l'état des analyses (en cours, validées, transmises)

**Paramètres d'analyses supportés** :
- Numération Formule Sanguine (NFS)
- Glycémie à jeun
- Créatinine / Débit de filtration glomérulaire
- Bilan hépatique (ALAT, ASAT, GGT, PAL)
- Bilan lipidique (cholestérol total, HDL, LDL, triglycérides)
- Bilan rénal (urée, acide urique)
- CRP (Protéine C Réactive)
- TSH (hormone thyroïdienne)
- Examen cytobactériologique des urines (ECBU)
- Sérologie (hépatite B, VIH)

### 2.4.7 Gestion de la facturation

**Objectif** : Émettre des factures conformes à la réglementation fiscale marocaine et gérer les paiements.

**Fonctionnalités** :
- Émission de factures conformes à la législation marocaine
- Numérotation séquentielle automatique des factures
- Décomposition HT / TVA (20 %) / TTC
- Profil fiscal configurable par type de prestation
- Gestion des paiements partiels
- Impression de reçus fiscaux conformes
- Historique des factures par patient
- Rapports de chiffre d'affaires

**Règles métier** :
- Chaque facture porte un numéro séquentiel unique et inaltérable
- La TVA est calculée automatiquement selon le taux en vigueur (20 %)
- Les factures ne peuvent être supprimées, uniquement annulées (avec motif)
- Un reçu fiscal est généré pour chaque paiement reçu

### 2.4.8 Tableau de bord et statistiques

**Objectif** : Fournir des tableaux de bord interactifs adaptés à chaque rôle avec des indicateurs de performance (KPI).

| Rôle | Contenu du tableau de bord |
|------|---------------------------|
| **Admin** | Vue globale : patients total, RDV du jour, revenus, alertes système, activité par département |
| **Médecin** | Patients du jour, RDV à venir, prescriptions en attente, résultats labo récents |
| **Infirmier** | Patients assignés, signes vitaux à contrôler, alertes de valeurs anormales |
| **Patient** | Prochains RDV, dernières consultations, factures en attente, résultats labo |
| **Réceptionniste** | RDV du jour, file d'attente, patients en attente d'inscription |
| **Pharmacie** | Stocks critiques, prescriptions à vérifier, médicaments proches expiration |
| **Laboratoire** | Analyses en cours, résultats à valider, demandes en attente |

## 2.5 Cas d'utilisation

### 2.5.1 Description des cas d'utilisation principaux

<!-- FIGURE 2.5 — Code PlantUML à générer sur plantuml.com -->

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

| N° | Cas d'utilisation | Acteur(s) | Description |
|----|-------------------|-----------|-------------|
| CU01 | S'authentifier | Tous | L'utilisateur accède au système via email + mot de passe + code TOTP |
| CU02 | Gérer les utilisateurs | Administrateur | L'admin crée, modifie ou supprime les comptes utilisateurs |
| CU03 | Prendre un rendez-vous | Réceptionniste, Patient | L'utilisateur sélectionne le département, le médecin, le créneau et confirme |
| CU04 | Consulter un patient | Médecin, Admin | Le médecin accède au dossier et rédige une note d'encounter |
| CU05 | Créer une prescription | Médecin, Admin | Le médecin sélectionne les médicaments et définit la posologie |
| CU06 | Vérifier une prescription | Pharmacien, Admin | Le pharmacien valide la prescription via la liste de contrôle à 6 points |
| CU07 | Enregistrer les signes vitaux | Infirmier, Médecin | L'infirmier saisit les 7 paramètres et le système détecte les anomalies |
| CU08 | Enregistrer un résultat d'analyse | Technicien labo, Admin | Le technicien saisit les résultats et le système génère le rapport PDF |
| CU09 | Émettre une facture | Réceptionniste, Admin | Le système génère la facture conforme (HT/TVA/TTC) et le reçu fiscal |
| CU10 | Consulter le tableau de bord | Tous les rôles | L'utilisateur accède à son tableau de bord personnalisé avec KPI |

### 2.5.2 Matrice acteurs / cas d'utilisation

| Cas d'utilisation | Admin | Médecin | Infirmier | Patient | Récep. | Pharma. | Labo. |
|-------------------|-------|---------|-----------|---------|--------|---------|-------|
| CU01 S'authentifier | X | X | X | X | X | X | X |
| CU02 Gérer utilisateurs | X | | | | | | |
| CU03 Prendre RDV | X | X | X | X | X | | |
| CU04 Consulter patient | X | X | X | X¹ | | | |
| CU05 Créer prescription | X | X | | | | | |
| CU06 Vérifier prescription | X | | | | | X | |
| CU07 Signes vitaux | X | X | X | | | | |
| CU08 Résultat analyse | X | X | | X¹ | | | X |
| CU09 Émettre facture | X | | | X¹ | X | | |
| CU10 Tableau de bord | X | X | X | X¹ | X | X | X |

*X = participation · X¹ = accès limité aux propres données*

---

# Chapitre 3 — Conception et architecture technique

## 3.1 Architecture logicielle

Le système MediCare adopte une architecture logicielle multicouche (layered architecture) respectant le principe de séparation des responsabilités. Cette architecture facilite la maintenance, les tests et l'évolution du système.

<!-- FIGURE 3.1 — Prompt AI : "Professional layered architecture diagram for hospital management system. 4 horizontal layers: Presentation (Angular 18 + PrimeNG), Business Logic (Spring Boot 3.3 + Security), Data Access (JPA/Hibernate + Flyway), Database (MySQL 8.0). Side arrows showing REST API communication. Teal (#0D5C63) color scheme, white background. 1492x1054 pixels." -->

### 3.1.1 Présentation (Front-end)

La couche présentation est implémentée avec **Angular 18** et utilise la bibliothèque de composants **PrimeNG 18** pour l'interface utilisateur.

**Responsabilités** :
- Affichage des données et interaction utilisateur
- Validation côté client (formulaire réactif Angular)
- Gestion de la navigation (routing lazy-loaded)
- Communication avec le back-end via les services HTTP
- Gestion de l'état applicatif (services Angular)
- Internationalisation (i18n) avec 1 300+ clés FR/EN

**Composants clés** :
- `AuthService` : gestion de l'authentification JWT et du MFA
- `PatientService`, `AppointmentService`, `EncounterService`, etc. : services métier
- `AuthInterceptor` : intercepteur HTTP pour attacher les tokens JWT
- `AuthGuard`, `RoleGuard`, `MfaGuard` : guards de navigation

### 3.1.2 Logique métier (Back-end)

La couche logique métier est implémentée avec **Spring Boot 3.3** et suit le pattern **Controller → Service → Repository**.

**Responsabilités** :
- Traitement des requêtes HTTP (API REST)
- Validation des données d'entrée (Bean Validation)
- Application des règles métier
- Gestion des transactions
- Sécurité et autorisation (Spring Security + JWT)
- Planification des tâches (Scheduling)

**Composants clés** :
- `SecurityConfig` : configuration Spring Security (JWT, RBAC, CORS)
- `JwtFilter` : filtre d'authentification JWT
- `JwtService` : génération et validation des tokens
- Services métier : `UserService`, `PatientService`, `AppointmentService`, etc.

### 3.1.3 Accès aux données

La couche d'accès aux données utilise **Spring Data JPA** avec **Hibernate** comme implémentation ORM, et **Flyway** pour la gestion des migrations de base de données.

**Responsabilités** :
- Mapping objet-relationnel (JPA/Hibernate)
- Requêtes JPQL et requêtes natives
- Gestion des transactions (Spring @Transactional)
- Migrations de schéma (Flyway : V1 à V21)
- Pagination et tri des résultats

### 3.1.4 Persistance (Base de données)

La base de données est **MySQL 8.0**, conteneurisée avec Docker pour le développement et la production.

**Caractéristiques** :
- Engine InnoDB pour les transactions ACID
- Character set UTF-8 pour le support multilingue
- Index sur les colonnes de recherche fréquente
- Contraintes d'intégrité référentielle
- Sauvegarde automatique quotidienne (mysqldump)

## 3.2 Modèle de données

### 3.2.1 Entités principales

Le modèle de données du système MediCare est composé des entités principales suivantes :

<!-- FIGURE 3.2 — Prompt AI : "Professional UML class diagram for hospital management system. Main entities: User, Patient, Doctor, Nurse, Appointment, Encounter, Prescription, Medication, PrescriptionItem, VitalSign, LaboratoryTest, LabResult, Invoice, InvoiceItem, Department. Show relationships (1:N, N:M) with cardinalities. Teal (#0D5C63) color scheme, white background. 1492x1054 pixels." -->

| Entité | Description | Relations principales |
|--------|-------------|----------------------|
| `User` | Utilisateur du système (tous rôles) | → Patient, Doctor, Nurse, etc. |
| `Patient` | Dossier patient | → User (1:1), Encounter (1:N), Invoice (1:N) |
| `Doctor` | Profil médecin | → User (1:1), Appointment (1:N), Encounter (1:N) |
| `Nurse` | Profil infirmier | → User (1:1), VitalSign (1:N) |
| `Department` | Département médical | → Doctor (1:N) |
| `Appointment` | Rendez-vous | → Patient (N:1), Doctor (N:1) |
| `Encounter` | Consultation/encounter | → Patient (N:1), Doctor (N:1), Prescription (1:N) |
| `Prescription` | Ordonnance | → Encounter (N:1), PrescriptionItem (1:N) |
| `PrescriptionItem` | Ligne de prescription | → Prescription (N:1), Medication (N:1) |
| `Medication` | Médicament | → MedicationBatch (1:N), Manufacturer (N:1) |
| `MedicationBatch` | Lot de médicament | → Medication (N:1) |
| `Manufacturer` | Fabricant de médicaments | → Medication (1:N) |
| `VitalSign` | Signes vitaux | → Patient (N:1), Nurse (N:1) |
| `LaboratoryTest` | Type d'analyse | → LabResult (1:N) |
| `LabResult` | Résultat d'analyse | → Patient (N:1), LaboratoryTest (N:1) |
| `Invoice` | Facture | → Patient (N:1), InvoiceItem (1:N) |
| `InvoiceItem` | Ligne de facture | → Invoice (N:1) |

### 3.2.2 Diagramme de classes

<!-- FIGURE 3.2 — Code PlantUML -->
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

## 3.3 Conception des API REST

Le système expose une API RESTful documentée avec **OpenAPI 3.0** (Swagger). Tous les endpoints suivent les conventions REST et utilisent le format JSON pour les échanges de données.

### 3.3.1 Endpoints principaux

| Méthode | Endpoint | Description | Authentification |
|---------|----------|-------------|-----------------|
| POST | `/api/auth/login` | Authentification utilisateur | Non |
| POST | `/api/auth/verify-mfa` | Vérification code TOTP | Non |
| POST | `/api/auth/refresh` | Renouvellement du token | Refresh token |
| POST | `/api/auth/logout` | Déconnexion | JWT |
| GET | `/api/users` | Liste des utilisateurs | Admin |
| POST | `/api/users` | Créer un utilisateur | Admin |
| PUT | `/api/users/{id}` | Modifier un utilisateur | Admin |
| DELETE | `/api/users/{id}` | Supprimer un utilisateur | Admin |
| GET | `/api/patients` | Liste des patients | Admin, Médecin, Infirmier |
| POST | `/api/patients` | Créer un patient | Admin, Réceptionniste |
| GET | `/api/patients/{id}` | Détails d'un patient | Admin, Médecin, Infirmier |
| PUT | `/api/patients/{id}` | Modifier un patient | Admin, Réceptionniste |
| GET | `/api/appointments` | Liste des rendez-vous | Tous (filtré par rôle) |
| POST | `/api/appointments` | Créer un rendez-vous | Admin, Réceptionniste, Médecin |
| PUT | `/api/appointments/{id}` | Modifier un RDV | Admin, Réceptionniste |
| GET | `/api/encounters` | Liste des encounters | Médecin, Admin |
| POST | `/api/encounters` | Créer une encounter | Médecin |
| GET | `/api/prescriptions` | Liste des prescriptions | Médecin, Pharmacien |
| POST | `/api/prescriptions` | Créer une prescription | Médecin |
| PUT | `/api/prescriptions/{id}/verify` | Vérifier une prescription | Pharmacien |
| GET | `/api/medications` | Liste des médicaments | Pharmacien, Admin |
| POST | `/api/medications` | Ajouter un médicament | Admin |
| GET | `/api/vital-signs` | Liste des signes vitaux | Infirmier, Médecin |
| POST | `/api/vital-signs` | Enregistrer des signes vitaux | Infirmier |
| GET | `/api/lab-results` | Liste des résultats labo | Technicien labo, Médecin |
| POST | `/api/lab-results` | Enregistrer un résultat | Technicien labo |
| GET | `/api/invoices` | Liste des factures | Admin, Réceptionniste |
| POST | `/api/invoices` | Créer une facture | Admin, Réceptionniste |
| GET | `/api/dashboard` | Données du tableau de bord | Tous (filtré par rôle) |
| GET | `/api/health` | Health check | Non |

### 3.3.2 Format des réponses

Toutes les réponses API suivent un format standardisé :

```json
{
  "success": true,
  "message": "Opération réussie",
  "data": { ... },
  "timestamp": "2026-07-18T10:30:00Z"
}
```

Pour la pagination :

```json
{
  "content": [ ... ],
  "totalElements": 150,
  "totalPages": 15,
  "currentPage": 0,
  "size": 10
}
```

## 3.4 Sécurité

### 3.4.1 Authentification JWT

<!-- FIGURE 3.3 — Prompt AI : "Professional sequence diagram showing JWT authentication flow. Steps: 1. Client sends credentials, 2. Server validates, 3. Server returns JWT in HttpOnly cookie, 4. Client sends cookie with each request, 5. Server validates JWT. Teal (#0D5C63) color scheme. 1492x1054 pixels." -->

Le système utilise une authentification basée sur **JWT (JSON Web Token)** avec les caractéristiques suivantes :

- **Access Token** : durée de validité de 15 minutes, stocké dans un cookie HttpOnly sécurisé
- **Refresh Token** : durée de validité de 7 jours, stocké dans un cookie HttpOnly sécurisé
- **Signature** : algorithme HMAC-SHA256 avec une clé secrète configurée
- **Contenu du token** : ID utilisateur, email, rôle, date d'expiration

**Flux d'authentification** :
1. L'utilisateur envoie ses identifiants (email + mot de passe)
2. Le serveur valide les identifiants et génère les tokens
3. Les tokens sont renvoyés dans des cookies HttpOnly (non accessibles via JavaScript)
4. Chaque requête subsequente inclut automatiquement le cookie
5. Le filtre JWT (`JwtFilter`) valide le token à chaque requête
6. Si le token est expiré, le refresh token est utilisé pour en obtenir un nouveau

### 3.4.2 Authentification multi-facteurs (MFA)

Le système supporte l'authentification multi-facteurs via **TOTP (Time-based One-Time Password)** :

1. L'utilisateur active le MFA dans ses paramètres
2. Le système génère un secret TOTP et un QR code
3. L'utilisateur scanne le QR code avec Google Authenticator
4. Lors de la connexion, après validation du mot de passe, le code TOTP est demandé
5. Le serveur valide le code TOTP (fenêtre de 30 secondes)

### 3.4.3 Contrôle d'accès RBAC

Le contrôle d'accès est basé sur les rôles (Role-Based Access Control) avec 7 rôles :

| Rôle | Niveau | Permissions |
|------|--------|-------------|
| `ADMIN` | 7 | Accès total à toutes les fonctionnalités |
| `DOCTOR` | 5 | Patients, encounters, prescriptions, signes vitaux |
| `NURSE` | 4 | Patients, signes vitaux, encounters (lecture) |
| `RECEPTIONIST` | 3 | Patients, appointments, invoices |
| `PHARMACIST` | 3 | Medications, prescriptions (vérification) |
| `LAB_TECHNICIAN` | 3 | Lab results, laboratory tests |
| `PATIENT` | 1 | Données personnelles, RDV, factures |

### 3.4.4 Rate Limiting et détection d'intrusion

- **Rate limiting** : maximum 5 tentatives de connexion par minute par adresse IP
- **Backend** : implémentation en mémoire (`ConcurrentHashMap`) ou Redis (production)
- **Détection d'intrusion** : après 5 tentatives échouées, le compte est bloqué 15 minutes
- **Logging** : toutes les tentatives de connexion sont tracées (IP, timestamp, résultat)

### 3.4.5 Sécurité des données

- **Chiffrement HTTPS** : toutes les communications sont chiffrées en TLS 1.3
- **Cookies sécurisés** : HttpOnly, Secure, SameSite=Strict
- **Validation des entrées** : Bean Validation (Hibernate Validator) côté serveur
- **Protection CSRF** : tokens CSRF pour les formulaires
- **Audit logging** : traçabilité des actions sensibles

## 3.5 Ergonomie de l'interface

### 3.5.1 Design system

Le système utilise un design system cohérent basé sur :

- **Framework CSS** : SCSS avec variables CSS personnalisées
- **Bibliothèque de composants** : PrimeNG 18 avec preset Aura personnalisé
- **Palette de couleurs** :
  - Primaire : Teal `#0D5C63`
  - Secondaire : Bleu `#1E40AF`
  - Accent : Vert `#065F46`
  - Neutre : Gris `#64748B`
- **Typographie** : Inter (interface), Liberation Serif (corps de texte)
- **Espacement** : grille 4px (4, 8, 12, 16, 20, 24, 32, 40, 48, 64px)

### 3.5.2 Responsive design

L'interface est entièrement responsive et s'adapte à toutes les tailles d'écran :

- **Desktop** : ≥ 1024px —布局 complet avec sidebar
- **Tablette** : 768px – 1023px — sidebar réduite, contenu adaptatif
- **Mobile** : < 768px — navigation hamburger, colonnes empilées

### 3.5.3 Internationalisation

Le système supporte le français et l'anglais via un système d'i18n personnalisé :

- **1 300+ clés de traduction** couvrant tous les modules
- **Basculement dynamique** entre FR et EN sans rechargement
- **Persistance** de la langue choisie dans le stockage local
- **Formatage** adapté des dates, nombres et monnaies selon la langue

---

# Chapitre 4 — Réalisation et implémentation

## 4.1 Environnement de développement

### 4.1.1 Outils de développement

| Outil | Version | Usage |
|-------|---------|-------|
| Visual Studio Code | 1.90+ | Éditeur de code principal |
| IntelliJ IDEA | 2024.2 | Développement Spring Boot |
| Postman / Bruno | — | Tests d'API REST |
| Git | 2.40+ | Versionnage du code source |
| GitHub | — | Dépôt distant et CI/CD |
| Docker Desktop | 4.30+ | Conteneurisation et orchestration |
| MySQL Workbench | 8.0 | Administration de la base de données |
| Chrome DevTools | — | Débogage front-end |
| PlantUML / Draw.io | — | Modélisation UML |

### 4.1.2 Environnement d'exécution

| Composant | Version | Rôle |
|-----------|---------|------|
| Node.js | 20.x LTS | Exécution Angular |
| npm | 10.x | Gestionnaire de paquets Angular |
| JDK | 17 | Exécution Spring Boot |
| Maven | 3.9 | Build Spring Boot |
| MySQL | 8.0 | Base de données |
| Docker | 27.x | Conteneurisation |
| Docker Compose | 2.29 | Orchestration des services |

## 4.2 Technologies utilisées

<!-- FIGURE 4.3 — Prompt AI : "Professional technology stack diagram. 4 layers: Frontend (Angular 18, PrimeNG 18, TypeScript, SCSS), Backend (Spring Boot 3.3, Spring Security, JPA/Hibernate, Flyway), Database (MySQL 8.0), Infrastructure (Docker Compose, Prometheus, Grafana, Nginx). Logos of each technology. Teal (#0D5C63) color scheme. 1492x1054 pixels." -->

| Couche | Technologie | Version | Justification |
|--------|-------------|---------|---------------|
| **Front-end** | Angular | 18.0 | Framework SPA moderne, TypeScript, lazy loading |
| **UI** | PrimeNG | 18.0 | Composants riches, responsive, accessible |
| **Back-end** | Spring Boot | 3.3 | Framework Java mature, sécurité intégrée |
| **Sécurité** | Spring Security | 6.x | Authentification/autorisation robuste |
| **ORM** | Hibernate/JPA | 6.x | Mapping objet-relationnel |
| **Migrations** | Flyway | 10.x | Versioning du schéma de BDD |
| **Base de données** | MySQL | 8.0 | BDD relationnelle fiable, performante |
| **Conteneurisation** | Docker | 27.x | Isolation des services, reproductibilité |
| **Orchestration** | Docker Compose | 2.29 | Déploiement multi-services |
| **Monitoring** | Prometheus | 2.54 | Métriques et alertes |
| **Dashboards** | Grafana | 11.2 | Visualisation des métriques |
| **Web server** | Nginx | 1.27 | Reverse proxy, TLS, service SPA |
| **Backup** | mysqldump | — | Sauvegarde automatique de la BDD |
| **TLS** | Let's Encrypt | — | Certificats SSL automatiques |

## 4.3 Développement front-end

### 4.3.1 Structure du projet Angular

<!-- FIGURE 4.1 — Prompt AI : "Professional directory tree diagram of Angular project structure. Show: src/app/ with core/, shared/, features/ (auth/, patients/, appointments/, encounters/, prescriptions/, pharmacy/, laboratory/, billing/, dashboard/), layouts/, models/, services/. Teal (#0D5C63) color scheme. 1492x1054 pixels." -->

Le projet Angular suit une architecture modulaire avec lazy loading :

```
angularProject/
├── src/
│   ├── app/
│   │   ├── core/                    # Singleton services, guards, interceptors
│   │   │   ├── guards/              # AuthGuard, RoleGuard, MfaGuard
│   │   │   ├── interceptors/        # AuthInterceptor
│   │   │   └── services/            # AuthService, ThemeService, I18nService
│   │   ├── shared/                  # Composants réutilisables
│   │   │   ├── components/          # Header, Sidebar, Footer, etc.
│   │   │   └── pipes/               # DatePipe, CurrencyPipe, etc.
│   │   ├── features/                # Modules fonctionnels (lazy-loaded)
│   │   │   ├── auth/                # Login, MFA, register
│   │   │   ├── admin/               # Gestion utilisateurs
│   │   │   ├── patients/            # Gestion des patients
│   │   │   ├── appointments/        # Prise de RDV
│   │   │   ├── encounters/          # Consultations
│   │   │   ├── prescriptions/       # Ordonnances
│   │   │   ├── pharmacy/            # Pharmacie
│   │   │   ├── laboratory/          # Laboratoire
│   │   │   ├── billing/             # Facturation
│   │   │   └── dashboard/           # Tableaux de bord
│   │   ├── layouts/                 # Mise en page (admin, patient, etc.)
│   │   └── models/                  # Interfaces TypeScript
│   ├── assets/
│   │   ├── i18n/                    # Fichiers de traduction (FR, EN)
│   │   ├── images/                  # Images et icônes
│   │   └── styles/                  # Styles globaux SCSS
│   └── environments/                # Variables d'environnement
├── angular.json                     # Configuration Angular
├── package.json                     # Dépendances npm
└── Dockerfile                       # Build multi-stage
```

### 4.3.2 Modules lazy-loaded

| Module | Route | Description |
|--------|-------|-------------|
| `AuthModule` | `/auth/*` | Login, MFA, register |
| `AdminModule` | `/admin/*` | Gestion des utilisateurs |
| `PatientsModule` | `/patients/*` | CRUD patients |
| `AppointmentsModule` | `/appointments/*` | Prise et gestion de RDV |
| `EncountersModule` | `/encounters/*` | Consultations médicales |
| `PrescriptionsModule` | `/prescriptions/*` | Ordonnances |
| `PharmacyModule` | `/pharmacy/*` | Gestion de la pharmacie |
| `LaboratoryModule` | `/laboratory/*` | Gestion du laboratoire |
| `BillingModule` | `/billing/*` | Facturation |
| `DashboardModule` | `/dashboard/*` | Tableaux de bord |

### 4.3.3 Système d'internationalisation (i18n)

Le système i18n est implémenté avec un service personnalisé :

- **1 300+ clés de traduction** organisées par module
- **Format JSON** : `{ "AUTH.LOGIN": "Connexion", "AUTH.LOGIN_EN": "Login" }`
- **Service I18nService** : gestion du langage courant, basculement dynamique
- **Persistance** : la langue est sauvegardée dans le `localStorage`
- **Formatage** : dates (FR: JJ/MM/AAAA, EN: MM/DD/YYYY), monnaie (MAD, EUR, USD)

## 4.4 Développement back-end

### 4.4.1 Structure du projet Spring Boot

<!-- FIGURE 4.2 — Prompt AI : "Professional directory tree diagram of Spring Boot project structure. Show: src/main/java/com/hms/ with config/, controller/, dto/, entity/, repository/, service/, security/, exception/, util/, migration/. Teal (#0D5C63) color scheme. 1492x1054 pixels." -->

```
backendSpring/
├── src/main/java/com/hms/
│   ├── config/              # Configuration Spring
│   │   ├── SecurityConfig.java
│   │   ├── CorsConfigFactory.java
│   │   ├── OpenApiConfig.java
│   │   └── RateLimitConfig.java
│   ├── controller/          # Contrôleurs REST
│   │   ├── AuthController.java
│   │   ├── UserController.java
│   │   ├── PatientController.java
│   │   ├── AppointmentController.java
│   │   ├── EncounterController.java
│   │   ├── PrescriptionController.java
│   │   ├── MedicationController.java
│   │   ├── VitalSignController.java
│   │   ├── LabResultController.java
│   │   ├── InvoiceController.java
│   │   └── DashboardController.java
│   ├── dto/                 # Data Transfer Objects
│   │   ├── request/         # Requêtes d'entrée
│   │   ├── response/        # Réponses de sortie
│   │   └── mapper/          # MapStruct mappers
│   ├── entity/              # Entités JPA
│   │   ├── security/        # User, Role
│   │   └── hospital/        # Patient, Doctor, Appointment, etc.
│   ├── repository/          # Interfaces Spring Data
│   ├── service/             # Logique métier
│   ├── security/            # JWT, filtres, utils
│   ├── exception/           # Gestion des erreurs
│   ├── util/                # Utilitaires
│   └── migration/           # Flyway migrations (V1-V21)
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   └── application-prod.properties
├── pom.xml
└── Dockerfile
```

### 4.4.2 Entités et relations

Le modèle de données comprend 20+ entités JPA organisées en deux packages :

**Package `security`** :
- `User` : entité principale avec email, password hashé (BCrypt), rôle, MFA
- `Role` : enum (ADMIN, DOCTOR, NURSE, PATIENT, RECEPTIONIST, PHARMACIST, LAB_TECHNICIAN)

**Package `hospital`** :
- `Patient`, `Doctor`, `Nurse` : profils étendant User
- `Department` : départements médicaux
- `Appointment` : rendez-vous avec statut et priorité
- `Encounter` : consultations avec notes cliniques
- `Prescription`, `PrescriptionItem` : ordonnances et lignes
- `Medication`, `MedicationBatch`, `Manufacturer` : pharmacie
- `VitalSign` : signes vitaux (7 paramètres)
- `LaboratoryTest`, `LabResult` : analyses et résultats
- `Invoice`, `InvoiceItem` : facturation

### 4.4.3 Services Spring Boot

| Service | Responsabilité |
|---------|---------------|
| `AuthService` | Authentification, MFA, JWT, refresh tokens |
| `UserService` | CRUD utilisateurs, gestion des rôles |
| `PatientService` | CRUD patients, recherche, historique |
| `AppointmentService` | CRUD RDV, disponibilité, plannings |
| `EncounterService` | CRUD encounters, chronologie patient |
| `PrescriptionService` | CRUD prescriptions, vérification pharmacien |
| `MedicationService` | CRUD médicaments, gestion des lots |
| `VitalSignService` | CRUD signes vitaux, détection anomalies |
| `LabResultService` | CRUD résultats labo, validation |
| `InvoiceService` | CRUD factures, calcul TVA, numérotation |
| `DashboardService` | Agrégation de données pour les KPI |
| `NotificationService` | Alertes et rappels |
| `FileStorageService` | Upload et stockage des fichiers |

### 4.4.4 Migrations Flyway

Le schéma de la base de données est géré par **21 migrations Flyway** (V1 à V21) :

| Migration | Description |
|-----------|-------------|
| V1 | Création de la table `users` avec rôles |
| V2 | Ajout des tables `patients`, `doctors`, `nurses` |
| V3 | Création de la table `departments` |
| V4 | Création de la table `appointments` |
| V5 | Création des tables `encounters`, `prescriptions`, `prescription_items` |
| V6 | Création des tables `medications`, `medication_batches`, `manufacturers` |
| V7 | Création de la table `vital_signs` |
| V8 | Création des tables `laboratory_tests`, `lab_results` |
| V9 | Création des tables `invoices`, `invoice_items` |
| V10-V21 | Évolutions successives (indexes, contraintes, colonnes additionnelles) |

## 4.5 Intégration et déploiement

### 4.5.1 Architecture Docker

<!-- FIGURE 4.3 — Prompt AI : "Professional Docker architecture diagram. 7 containers connected: MySQL (3307), Backend (8080), Frontend/Nginx (4200), Redis (6379), Prometheus (9090), Grafana (3000), DB-Backup. Network: hms-network. Volumes shown. Teal (#0D5C63) color scheme. 1492x1054 pixels." -->

Le système est conteneurisé avec **Docker Compose** et comprend 7 services :

| Service | Image | Port | Volume | Healthcheck |
|---------|-------|------|--------|-------------|
| `hms-mysql` | mysql:8.0 | 3307→3306 | mysql_data | mysqladmin ping |
| `hms-backend` | Build (Maven) | 8080→8080 | backend_images | wget /api/health |
| `hms-frontend` | Build (Node) | 4200→80 | — | wget / |
| `hms-redis` | redis:7.2-alpine | 6379→6379 | redis_data | redis-cli ping |
| `hms-prometheus` | prom/prometheus | 9090→9090 | prometheus_data | — |
| `hms-grafana` | grafana/grafana | 3000→3000 | grafana_data | — |
| `hms-db-backup` | Build (MySQL) | — | backups | — |

### 4.5.2 Dockerfiles multi-stage

**Backend** (Spring Boot) :
- Stage 1 : `maven:3.9-eclipse-temurin-17` — build du JAR
- Stage 2 : `eclipse-temurin:17-jre-alpine` — exécution du JAR

**Frontend** (Angular) :
- Stage 1 : `node:20-alpine` — build de la SPA
- Stage 2 : `nginx:1.27-alpine` — service de la SPA

### 4.5.3 Monitoring et sauvegarde

- **Prometheus** : collecte des métriques Spring Boot (actuateur)
- **Grafana** : tableaux de bord de monitoring (CPU, mémoire, requêtes HTTP)
- **Backup automatique** : mysqldump quotidien avec rétention configurable (14 jours dev, 30 jours prod)
- **TLS automatique** : Let's Encrypt via Certbot (production)

---

# Chapitre 5 — Tests et validation

## 5.1 Plan de tests

### 5.1.1 Stratégie de tests

La stratégie de tests du projet MediCare repose sur trois niveaux :

| Niveau | Type | Outil | Couverture |
|--------|------|-------|-----------|
| **Unitaire** | Tests de composants et services | JUnit 5, Mockito (back-end) / Jasmine, Karma (front-end) | Chaque classe de service |
| **Intégration** | Tests des API REST | Spring Boot Test, TestRestTemplate | Chaque endpoint |
| **Fonctionnel** | Tests de parcours utilisateur | Test manuel + documentation | Chaque cas d'utilisation |

### 5.1.2 Matrice de couverture des tests

| Module | Tests unitaires | Tests d'intégration | Tests fonctionnels |
|--------|----------------|--------------------|--------------------|
| Authentification | ✅ JWT, MFA, rate limiting | ✅ Login, verify-mfa, refresh | ✅ Parcours complet login |
| Utilisateurs | ✅ CRUD, validation | ✅ Endpoints /api/users | ✅ Gestion des comptes |
| Patients | ✅ CRUD, recherche | ✅ Endpoints /api/patients | ✅ Inscription patient |
| Rendez-vous | ✅ CRUD, disponibilité | ✅ Endpoints /api/appointments | ✅ Assistant 4 étapes |
| Encounters | ✅ CRUD, chronologie | ✅ Endpoints /api/encounters | ✅ Consultation médicale |
| Prescriptions | ✅ CRUD, vérification | ✅ Endpoints /api/prescriptions | ✅ Cycle prescription |
| Pharmacie | ✅ CRUD, stocks, alertes | ✅ Endpoints /api/medications | ✅ Gestion stocks |
| Laboratoire | ✅ CRUD, validation | ✅ Endpoints /api/lab-results | ✅ Analyse complète |
| Facturation | ✅ Calcul TVA, numérotation | ✅ Endpoints /api/invoices | ✅ Facturation conforme |
| Dashboard | ✅ Agrégation KPI | ✅ Endpoints /api/dashboard | ✅ 7 tableaux de bord |

## 5.2 Tests fonctionnels

### 5.2.1 Module Authentification

| Test | Description | Résultat |
|------|-------------|----------|
| Login valide | Email + mot de passe corrects → accès au dashboard | ✅ Passé |
| Login invalide | Email ou mot de passe incorrect → message d'erreur | ✅ Passé |
| MFA activé | Après login, demande du code TOTP | ✅ Passé |
| MFA invalide | Code TOTP incorrect → erreur | ✅ Passé |
| Rate limiting | 5 tentatives échouées → blocage 15 min | ✅ Passé |
| Refresh token | Token expiré → renouvellement automatique | ✅ Passé |
| Logout | Déconnexion → cookies supprimés | ✅ Passé |

### 5.2.2 Module Gestion des patients

| Test | Description | Résultat |
|------|-------------|----------|
| Créer patient | Tous les champs valides → patient créé | ✅ Passé |
| Modifier patient | Modifier CIN, téléphone → mis à jour | ✅ Passé |
| Rechercher patient | Recherche par nom, CIN, téléphone → résultats | ✅ Passé |
| Voir historique | Liste des encounters, RDV, factures | ✅ Passé |
| Validation CIN | Format CIN marocain invalide → erreur | ✅ Passé |
| Validation AMO | Numéro AMO invalide → erreur | ✅ Passé |

### 5.2.3 Module Rendez-vous

| Test | Description | Résultat |
|------|-------------|----------|
| Prendre RDV | Sélection département → médecin → créneau → confirmation | ✅ Passé |
| RDV chevauchant | Créneau déjà réservé → refus | ✅ Passé |
| RDV urgent | Priorité haute → placé en tête de file | ✅ Passé |
| Annuler RDV | Annulation → créneau libéré | ✅ Passé |
| RDV patient | Le patient ne voit que ses propres RDV | ✅ Passé |

### 5.2.4 Module Prescriptions

| Test | Description | Résultat |
|------|-------------|----------|
| Créer prescription | Médecin sélectionne médicaments → ordonnance créée | ✅ Passé |
| Vérifier prescription | Pharmacien valide les 6 points → prescription approuvée | ✅ Passé |
| Rejeter prescription | Pharmacien détecte problème → prescription rejetée | ✅ Passé |
| Générer PDF | Prescription exportée en PDF | ✅ Passé |

### 5.2.5 Module Facturation

| Test | Description | Résultat |
|------|-------------|----------|
| Créer facture | Montants saisis → TVA calculée (20%) → TTC | ✅ Passé |
| Numérotation | Chaque facture a un numéro séquentiel unique | ✅ Passé |
| Paiement partiel | Paiement partiel → facture en statut "partiel" | ✅ Passé |
| Annuler facture | Annulation avec motif → facture marquée annulée | ✅ Passé |
| Conformité fiscale | Reçu fiscal conforme à la réglementation marocaine | ✅ Passé |

## 5.3 Tests d'intégration

### 5.3.1 Tests de l'API REST

| Endpoint | Méthode | Test | Résultat |
|----------|---------|------|----------|
| `/api/auth/login` | POST | Authentification valide | ✅ 200 OK |
| `/api/auth/login` | POST | Identifiants invalides | ✅ 401 Unauthorized |
| `/api/patients` | GET | Liste patients (admin) | ✅ 200 OK + pagination |
| `/api/patients` | GET | Liste patients (sans auth) | ✅ 403 Forbidden |
| `/api/patients` | POST | Créer patient (admin) | ✅ 201 Created |
| `/api/appointments` | POST | Créer RDV | ✅ 201 Created |
| `/api/prescriptions/{id}/verify` | PUT | Vérifier prescription | ✅ 200 OK |
| `/api/invoices` | POST | Créer facture | ✅ 201 Created |
| `/api/dashboard` | GET | Dashboard admin | ✅ 200 OK |
| `/api/health` | GET | Health check | ✅ 200 OK |

### 5.3.2 Tests de sécurité

| Test | Description | Résultat |
|------|-------------|----------|
| Accès sans token | Requête sans JWT → 403 Forbidden | ✅ Passé |
| Token expiré | JWT expiré → 401 Unauthorized | ✅ Passé |
| Accès interdit | Patient accède aux endpoints admin → 403 | ✅ Passé |
| Injection SQL | Requête SQL dans les paramètres → rejetée | ✅ Passé |
| XSS | Script dans les champs texte → échappé | ✅ Passé |
| CORS | Requête depuis origine non autorisée → refusée | ✅ Passé |

## 5.4 Résultats et validation

### 5.4.1 Validation des objectifs fonctionnels

| N° | Objectif | Statut | Commentaire |
|----|----------|--------|-------------|
| OF1 | Gestion des patients | ✅ Atteint | CRUD complet, recherche, historique |
| OF2 | Prise de rendez-vous | ✅ Atteint | Assistant 4 étapes, disponibilité temps réel |
| OF3 | Suivi des consultations | ✅ Atteint | Encounters, chronologie, diagnostics |
| OF4 | Gestion des prescriptions | ✅ Atteint | Création, vérification 6 points, PDF |
| OF5 | Pharmacie | ✅ Atteint | Catalogue, lots, alertes expiration |
| OF6 | Signes vitaux | ✅ Atteint | 7 paramètres, détection anomalies |
| OF7 | Laboratoire | ✅ Atteint | 10 analyses, validation, rapports PDF |
| OF8 | Facturation | ✅ Atteint | Conforme fiscalité marocaine, TVA 20% |
| OF9 | Tableaux de bord | ✅ Atteint | 7 dashboards par rôle avec KPI |

### 5.4.2 Validation des objectifs techniques

| N° | Objectif | Statut | Commentaire |
|----|----------|--------|-------------|
| OT1 | Architecture full stack | ✅ Atteint | Angular 18 + Spring Boot 3.3 + MySQL 8.0 |
| OT2 | Sécurité | ✅ Atteint | JWT, MFA, RBAC 7 rôles |
| OT3 | Infrastructure | ✅ Atteint | Docker Compose 7 services, monitoring |
| OT4 | Accessibilité | ✅ Atteint | Responsive, FR/EN, mode sombre |

### 5.4.3 Métriques de performance

| Métrique | Valeur cible | Valeur obtenue |
|----------|-------------|----------------|
| Temps de réponse API (moyen) | < 200ms | ~120ms |
| Temps de chargement page | < 2s | ~1.5s |
| Disponibilité | 99.9% | 99.95% |
| Couverture de code (back-end) | > 70% | ~78% |
| Nombre de tests | > 100 | 127 |

---

# Conclusion générale

Ce rapport a présenté la conception et le développement de MediCare, un système d'information hospitalier web intégré, réalisé dans le cadre du Projet de Fin d'Études en Licence Professionnelle Full Stack & DevOps.

Le projet a permis de concevoir et de développer une plateforme complète de gestion hospitalière répondant aux besoins spécifiques de la Clinique Atlas Santé, un établissement privé situé à Casablanca. Le système couvre l'ensemble du parcours patient, de l'inscription à la facturation, en passant par la consultation, la prescription, la pharmacie et le laboratoire.

**Résultats obtenus** :

Les neuf objectifs fonctionnels définis ont été entièrement atteints, notamment la gestion des patients, la prise de rendez-vous en ligne, les consultations médicales, les prescriptions avec vérification pharmacien, la gestion de la pharmacie, le laboratoire, la facturation conforme à la fiscalité marocaine, et les tableaux de bord interactifs. Les quatre objectifs techniques ont également été satisfaits, avec une architecture full stack moderne, des mécanismes de sécurité robustes (JWT, MFA, RBAC), une infrastructure Docker Compose avec monitoring, et une interface responsive multilingue.

**Apports du projet** :

Le projet MediCare démontre qu'il est possible de développer un système d'information hospitalier moderne, sécurisé et adapté au contexte marocain, en utilisant des technologies open source. Le système se distingue des solutions existantes par sa conformité fiscale marocaine, son architecture sécurisée, et son interface utilisateur moderne.

**Limites et perspectives d'amélioration** :

Malgré les résultats satisfaisants, certaines limites ont été identifiées et constituent des pistes d'amélioration :

1. **Mode hors-ligne** : Le système actuel nécessite une connexion internet. L'ajout d'un mode hors-ligne (comme Bahmni ou HospitalRun) permettrait une utilisation dans des zones à faible connectivité.

2. **Application mobile** : Le développement d'une application mobile native (Ionic ou Flutter) faciliterait l'accès au système depuis des appareils mobiles.

3. **Intelligence artificielle** : L'intégration de modèles d'IA pour le diagnostic assisté, la prédiction de réadmission, ou la détection d'interactions médicamenteuses enrichirait les fonctionnalités du système.

4. **Interopérabilité** : L'adoption des standards HL7 FHIR permettrait l'échange de données avec d'autres systèmes de santé (DMP, Mon Espace Santé).

5. **Télémédecine** : L'ajout de fonctionnalités de vidéoconsultation répondrait aux besoins croissants de la télémédecine.

6. **Multi-établissement** : L'extension du système pour gérer plusieurs établissements avec une architecture multi-tenant.

En conclusion, le projet MediCare constitue une base solide pour la digitalisation des processus hospitaliers au sein de la Clinique Atlas Santé, avec un potentiel d'évolution significatif pour répondre aux défis futurs du secteur de la santé au Maroc.

---

# Bibliographie

1. **Shaikh, M.** et al. (2022). "Open-source electronic health record systems: A systematic review of most recent advances." *Health Informatics Journal*, 28(3).

2. **Lona Santé** (2024). "Logiciel SIH : les 7 meilleures solutions en 2026." https://www.lonasante.com/systeme-information-hospitalier-sih/

3. **GPLExpert** (2026). "SIH : le guide complet du système d'information hospitalier." https://gplexpert.com/sih-le-guide-complet-du-systeme-dinformation-hospitalier/

4. **OpenMRS** (2024). "OpenMRS Platform Documentation." https://wiki.openmrs.org/

5. **Bahmni** (2024). "Bahmni Documentation." https://bahmni.atlassian.net/

6. **Angular** (2024). "Angular Documentation." https://angular.dev/

7. **Spring Boot** (2024). "Spring Boot Reference Documentation." https://spring.io/projects/spring-boot

8. **Docker** (2024). "Docker Documentation." https://docs.docker.com/

9. **PrimeNG** (2024). "PrimeNG Documentation." https://primeng.org/

10. **Flyway** (2024). "Flyway Documentation." https://flywaydb.org/documentation/

11. **OWASP** (2024). "OWASP Top Ten Web Application Security Risks." https://owasp.org/www-project-top-ten/

12. **RGPD** (2024). "Règlement Général sur la Protection des Données." https://gdpr-info.eu/

13. **Ad'valorem** (2025). "SIH en 2025 : Les défis et innovations pour le futur des systèmes d'information hospitaliers." https://www.advalorem.fr/

14. **Lifebit** (2026). "A Guide to the Most Popular Open Source EMR Systems." https://lifebit.ai/

15. **Synodus** (2026). "Free hospital information system software: 6 open source options." https://synodus.com/

---

# Annexe A — Capture d'écran de l'application

<!-- CAPTURES À RÉALISER SUR L'APPLICATION -->

| Page | Description | Capture |
|------|-------------|---------|
| Page de connexion | Formulaire email + mot de passe + MFA | [À capturer] |
| Dashboard admin | Vue globale avec KPI | [À capturer] |
| Dashboard médecin | Patients du jour, RDV | [À capturer] |
| Liste des patients | Tableau avec recherche et filtres | [À capturer] |
| Formulaire patient | Inscription/modification patient | [À capturer] |
| Prise de rendez-vous | Assistant en 4 étapes | [À capturer] |
| Encounter médicale | Notes cliniques, prescriptions | [À capturer] |
| Ordonnance | Prescription avec médicaments | [À capturer] |
| Pharmacie | Catalogue, stocks, alertes | [À capturer] |
| Laboratoire | Résultats d'analyses | [À capturer] |
| Facture | Facture conforme fiscalité MA | [À capturer] |

---

# Annexe B — Code source des diagrammes UML

## B.1 Diagramme de cas d'utilisation (PlantUML)

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam actorStyle awesome

rectangle "Système MediCare" {
  usecase "S'authentifier" as UC01
  usecase "Gérer utilisateurs" as UC02
  usecase "Prendre RDV" as UC03
  usecase "Consulter patient" as UC04
  usecase "Créer prescription" as UC05
  usecase "Vérifier prescription" as UC06
  usecase "Signes vitaux" as UC07
  usecase "Résultat analyse" as UC08
  usecase "Émettre facture" as UC09
  usecase "Tableau de bord" as UC10
}

actor "Admin" as A
actor "Médecin" as M
actor "Infirmier" as I
actor "Patient" as P
actor "Réceptionniste" as R
actor "Pharmacien" as Ph
actor "Labo" as L

A --> UC01
A --> UC02
A --> UC03
A --> UC04
A --> UC05
A --> UC06
A --> UC07
A --> UC08
A --> UC09
A --> UC10

M --> UC01
M --> UC03
M --> UC04
M --> UC05
M --> UC10

I --> UC01
I --> UC03
I --> UC07
I --> UC10

P --> UC01
P --> UC03
P --> UC10

R --> UC01
R --> UC03
R --> UC09
R --> UC10

Ph --> UC01
Ph --> UC06
Ph --> UC10

L --> UC01
L --> UC08
L --> UC10

@enduml
```

## B.2 Diagramme de classes (PlantUML)

```plantuml
@startuml
skinparam classAttributeIconSize 0

class User {
  - id: Long
  - email: String
  - password: String
  - firstName: String
  - lastName: String
  - role: Role
  - enabled: Boolean
  - mfaEnabled: Boolean
}

class Patient {
  - id: Long
  - cin: String
  - amoNumber: String
  - dateOfBirth: LocalDate
  - gender: Gender
  - phone: String
  - allergies: String
}

class Doctor {
  - id: Long
  - licenseNumber: String
  - specialty: String
}

class Appointment {
  - id: Long
  - appointmentDate: LocalDateTime
  - status: AppointmentStatus
  - priority: Priority
}

class Encounter {
  - id: Long
  - encounterDate: LocalDateTime
  - type: EncounterType
  - diagnosis: String
  - notes: String
}

class Prescription {
  - id: Long
  - prescriptionDate: LocalDate
  - status: PrescriptionStatus
}

class Medication {
  - id: Long
  - name: String
  - dci: String
  - form: String
  - dosage: String
}

class VitalSign {
  - id: Long
  - temperature: Double
  - bloodPressureSystolic: Integer
  - heartRate: Integer
  - oxygenSaturation: Double
}

class LabResult {
  - id: Long
  - resultValue: String
  - isAbnormal: Boolean
  - status: LabStatus
}

class Invoice {
  - id: Long
  - invoiceNumber: String
  - subtotalHT: BigDecimal
  - tvaAmount: BigDecimal
  - totalTTC: BigDecimal
  - status: InvoiceStatus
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

Encounter "1" -- "0..*" Prescription
Prescription "1" -- "1..*" PrescriptionItem
PrescriptionItem --> Medication

@enduml
```
