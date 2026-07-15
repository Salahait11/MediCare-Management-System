-- ============================================================================
-- SEED MASSIVE TEST DATA — Hôpital HMS (Clinique Atlas Santé)
-- À exécuter APRÈS que Flyway + DataSeeder aient initialisé la base.
-- Usage: docker exec -i hms-mysql mysql -uroot hms < ce_fichier.sql
-- Ou via MySQL Workbench / DBeaver.
--
--- Le mot de passe de TOUS les comptes est celui configuré dans
--- DEMO_PASSWORD (par défaut: Demo@2026LocalOnly! dans application.properties).
-- ============================================================================

SET NAMES utf8mb4;
SET @NOW = NOW();
SET @TODAY = CURDATE();

-- ============================================================================
-- 1. DÉPARTEMENTS supplémentaires (DataSeeder en crée déjà 9)
-- ============================================================================
INSERT IGNORE INTO departments (id, department_name, description, tenant_id)
VALUES
  (10, 'Ophtalmologie',    'Soins de la vue et chirurgie oculaire',               'main'),
  (11, 'Dermatologie',     'Traitement des maladies de la peau',                  'main'),
  (12, 'Gastro-entérologie','Troubles digestifs et hépatiques',                   'main'),
  (13, 'Pneumologie',       'Affections respiratoires et pulmonaires',            'main'),
  (14, 'Rhumatologie',      'Maladies ostéo-articulaires et auto-immunes',        'main'),
  (15, 'Psychiatrie',       'Santé mentale et troubles psychologiques',           'main'),
  (16, 'Endocrinologie',    'Diabète, thyroïde et troubles hormonaux',            'main'),
  (17, 'Néphrologie',       'Maladies rénales et dialyse',                        'main'),
  (18, 'Hématologie',       'Maladies du sang et oncologie médicale',             'main'),
  (19, 'Radiologie',        'Imagerie médicale (IRM, scanner, échographie)',      'main');

-- ============================================================================
-- 2. MASSIVE USERS (patients + staff additionnels)
--    Note: le hash bcrypt correspond au mot de passe DEMO_PASSWORD.
--    Les emails sont uniques.
-- ============================================================================
-- On récupère le hash du premier admin existant (créé par DataSeeder)
SET @PWD_HASH = (SELECT password FROM users LIMIT 1);

-- --------------------------------------------------------------------------
-- 2a. MÉDECINS supplémentaires (15)
-- --------------------------------------------------------------------------
INSERT IGNORE INTO users (name, email, password, role, cell, gender, age, address, preferred_language, tenant_id, department_id)
VALUES
  -- Cardiologie (dept 1)
  ('Dr. Leila Mansouri',    'dr.mansouri@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-001', 'Female', 42, 'Casablanca, Anfa', 'fr', 'main', 1),
  ('Dr. Hassan Benjelloun', 'dr.benjelloun@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-002', 'Male', 55, 'Casablanca, Bourgogne', 'fr', 'main', 1),
  -- Pédiatrie (dept 2)
  ('Dr. Nadia Fassi',       'dr.fassi@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-003', 'Female', 38, 'Rabat, Souissi', 'fr', 'main', 2),
  ('Dr. Samir Ouahbi',      'dr.ouahbi@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-004', 'Male', 45, 'Casablanca, Californie', 'fr', 'main', 2),
  -- Chirurgie (dept 3)
  ('Dr. Mounia El Khayat',  'dr.elkhayat@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-005', 'Female', 50, 'Casablanca, Gauthier', 'fr', 'main', 3),
  ('Pr. Abdellah Touimi',   'dr.touimi@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-006', 'Male', 60, 'Marrakech, Guéliz', 'fr', 'main', 3),
  -- Orthopédie (dept 5)
  ('Dr. Rachid Belmahi',    'dr.belmahi@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-007', 'Male', 48, 'Fès, Ville Nouvelle', 'fr', 'main', 5),
  ('Dr. Karima Sekkat',     'dr.sekkat@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-008', 'Female', 41, 'Tanger, Centre', 'fr', 'main', 5),
  -- Ophtalmologie (dept 10)
  ('Dr. Youssef Bennis',    'dr.bennis@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-009', 'Male', 52, 'Casablanca, Racine', 'fr', 'main', 10),
  -- Dermatologie (dept 11)
  ('Dr. Imane Sqalli',      'dr.sqalli@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-010', 'Female', 36, 'Rabat, Agdal', 'fr', 'main', 11),
  -- Gastro-entérologie (dept 12)
  ('Dr. Mehdi Kabbaj',      'dr.kabbaj@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-011', 'Male', 47, 'Casablanca, Maârif', 'fr', 'main', 12),
  -- Pneumologie (dept 13)
  ('Dr. Fatima Zahra Lamrani', 'dr.lamrani@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-012', 'Female', 44, 'Mohammedia', 'fr', 'main', 13),
  -- Psychiatrie (dept 15)
  ('Dr. Adil Chraibi',      'dr.chraibi@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-013', 'Male', 39, 'Casablanca, Oasis', 'fr', 'main', 15),
  -- Endocrinologie (dept 16)
  ('Dr. Saïda Benkiran',    'dr.benkiran@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-014', 'Female', 53, 'Casablanca, CIL', 'fr', 'main', 16),
  -- Radiologie (dept 19)
  ('Dr. Noureddine Amrani', 'dr.amrani@clinique-atlas.ma', @PWD_HASH, 'DOCTOR', '+212 611-111-015', 'Male', 57, 'Casablanca, Palmier', 'fr', 'main', 19);

-- --------------------------------------------------------------------------
-- 2b. PATIENTS (40)
-- --------------------------------------------------------------------------
INSERT IGNORE INTO users (name, email, password, role, cell, gender, age, address, preferred_language, tenant_id)
VALUES
  ('Ahmed Bouziane',       'ahmed.bouziane@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-001', 'Male',   28, 'Casablanca, Hay Mohammadi', 'fr', 'main'),
  ('Fatima El Amrani',     'fatima.elamrani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-002', 'Female', 35, 'Rabat, Yacoub El Mansour', 'fr', 'main'),
  ('Mohamed Benali',       'mohamed.benali@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-003', 'Male',   62, 'Fès, Medina', 'fr', 'main'),
  ('Aicha Alaoui',         'aicha.alaoui@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-004', 'Female', 45, 'Marrakech, Targa', 'fr', 'main'),
  ('Khalid Tazi',          'khalid.tazi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-005', 'Male',   55, 'Tanger, Ville Nouvelle', 'fr', 'main'),
  ('Zineb Idrissi',        'zineb.idrissi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-006', 'Female', 30, 'Casablanca, Ain Sebaa', 'fr', 'main'),
  ('Rachid Ouazzani',      'rachid.ouazzani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-007', 'Male',   48, 'Oujda, Centre', 'fr', 'main'),
  ('Meryem Bennani',       'meryem.bennani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-008', 'Female', 22, 'Casablanca, Derb Ghalef', 'fr', 'main'),
  ('Driss Fassi',          'driss.fassi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-009', 'Male',   70, 'Meknès, Ville Nouvelle', 'fr', 'main'),
  ('Hind Chaoui',          'hind.chaoui@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-010', 'Female', 33, 'Casablanca, Californie', 'fr', 'main'),
  ('Yassine Bennis',       'yassine.bennis@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-011', 'Male',   26, 'Rabat, Hay Riad', 'fr', 'main'),
  ('Nawal Kabbaj',         'nawal.kabbaj@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-012', 'Female', 41, 'Casablanca, Anfa', 'fr', 'main'),
  ('Said El Khayat',       'said.elkhayat@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-013', 'Male',   58, 'Salé, Tabriquet', 'fr', 'main'),
  ('Lamia Benjelloun',     'lamia.benjelloun@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-014', 'Female', 27, 'Tétouan, Centre', 'fr', 'main'),
  ('Hicham Mansouri',      'hicham.mansouri@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-015', 'Male',   39, 'Casablanca, Mers Sultan', 'fr', 'main'),
  ('Sofia Touimi',         'sofia.touimi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-016', 'Female', 52, 'Agadir, Founty', 'fr', 'main'),
  ('Anas Belmahi',         'anas.belmahi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-017', 'Male',   19, 'Casablanca, Hay Hassani', 'fr', 'main'),
  ('Kenza Sqalli',         'kenza.sqalli@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-018', 'Female', 65, 'Casablanca, Beauséjour', 'fr', 'main'),
  ('Othmane Lamrani',      'othmane.lamrani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-019', 'Male',   8,  'Rabat, Agdal', 'fr', 'main'),
  ('Ines El Amrani',       'ines.elamrani2@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-020', 'Female', 12, 'Casablanca, Bourgogne', 'fr', 'main'),
  ('Tarik Benkiran',       'tarik.benkiran@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-021', 'Male',   34, 'Casablanca, Oasis', 'fr', 'main'),
  ('Najat Ouahbi',         'najat.ouahbi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-022', 'Female', 58, 'Casablanca, Roches Noires', 'fr', 'main'),
  ('Reda Sekkat',          'reda.sekkat@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-023', 'Male',   43, 'Fès, Saïss', 'fr', 'main'),
  ('Siham Chraibi',        'siham.chraibi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-024', 'Female', 31, 'Tanger, Malabata', 'fr', 'main'),
  ('Walid Amrani',         'walid.amrani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-025', 'Male',   72, 'Casablanca, Sidi Belyout', 'fr', 'main'),
  ('Naima Bennis',         'naima.bennis@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-026', 'Female', 29, 'Rabat, Hassan', 'fr', 'main'),
  ('Jamal Idrissi',        'jamal.idrissi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-027', 'Male',   51, 'Casablanca, Bernoussi', 'fr', 'main'),
  ('Ghita Alaoui',         'ghita.alaoui@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-028', 'Female', 24, 'Marrakech, Guéliz', 'fr', 'main'),
  ('Mounir Tazi',          'mounir.tazi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-029', 'Male',   67, 'Casablanca, Ain Diab', 'fr', 'main'),
  ('Loubna Fassi',         'loubna.fassi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-030', 'Female', 38, 'Casablanca, Polo', 'fr', 'main'),
  ('Ismail Benali',        'ismail.benali@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-031', 'Male',   16, 'Casablanca, Hay El Falah', 'fr', 'main'),
  ('Mona El Khayat',       'mona.elkhayat@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-032', 'Female', 46, 'Kenitra, Centre', 'fr', 'main'),
  ('Adil Chaoui',          'adil.chaoui@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-033', 'Male',   37, 'Casablanca, Lissasfa', 'fr', 'main'),
  ('Samira Ouazzani',      'samira.ouazzani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-034', 'Female', 41, 'Casablanca, Sidi Maârouf', 'fr', 'main'),
  ('Bilal Mansouri',       'bilal.mansouri@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-035', 'Male',   23, 'Casablanca, Ben M'sik', 'fr', 'main'),
  ('Amina Kabbaj',         'amina.kabbaj@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-036', 'Female', 60, 'Salé, Laïne', 'fr', 'main'),
  ('Younes Belmahi',       'younes.belmahi@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-037', 'Male',   31, 'Casablanca, Hay Farah', 'fr', 'main'),
  ('Dounia Bennani',       'dounia.bennani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-038', 'Female', 9,  'Casablanca, Maârif', 'fr', 'main'),
  ('Fouad Sqalli',         'fouad.sqalli@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-039', 'Male',   54, 'Mohammedia, Centre', 'fr', 'main'),
  ('Houda Amrani',         'houda.amrani@email.ma', @PWD_HASH, 'PATIENT', '+212 612-000-040', 'Female', 49, 'Casablanca, Californie', 'fr', 'main');

-- --------------------------------------------------------------------------
-- 2c. PERSONNEL supplémentaire
-- --------------------------------------------------------------------------
-- Infirmiers
INSERT IGNORE INTO users (name, email, password, role, cell, gender, age, address, preferred_language, tenant_id, department_id)
VALUES
  ('Khadija Bouzid',    'khadija.bouzid@clinique-atlas.ma', @PWD_HASH, 'NURSE', '+212 613-000-001', 'Female', 32, 'Casablanca, Anfa', 'fr', 'main', 1),
  ('Mustapha El Hafid', 'mustapha.elhafid@clinique-atlas.ma', @PWD_HASH, 'NURSE', '+212 613-000-002', 'Male', 29, 'Casablanca, Hay Hassani', 'fr', 'main', 3),
  ('Sanae Drissi',      'sanae.drissi@clinique-atlas.ma', @PWD_HASH, 'NURSE', '+212 613-000-003', 'Female', 27, 'Rabat, Yacoub Mansour', 'fr', 'main', 2),
  ('Hicham El Fassi',   'hicham.elfassi@clinique-atlas.ma', @PWD_HASH, 'NURSE', '+212 613-000-004', 'Male', 35, 'Casablanca, Mers Sultan', 'fr', 'main', 5),
  ('Ilham Kabbaj',      'ilham.kabbaj@clinique-atlas.ma', @PWD_HASH, 'NURSE', '+212 613-000-005', 'Female', 40, 'Casablanca, Beauséjour', 'fr', 'main', 6);

-- Pharmaciens
INSERT IGNORE INTO users (name, email, password, role, cell, gender, age, address, preferred_language, tenant_id)
VALUES
  ('Kamal Bennani',   'kamal.bennani@clinique-atlas.ma', @PWD_HASH, 'PHARMACIST', '+212 614-000-001', 'Male', 44, 'Casablanca, Centre', 'fr', 'main'),
  ('Latifa Alaoui',   'latifa.alaoui@clinique-atlas.ma', @PWD_HASH, 'PHARMACIST', '+212 614-000-002', 'Female', 38, 'Rabat, Agdal', 'fr', 'main'),
  ('Abdelkrim Tazi',  'abdelkrim.tazi@clinique-atlas.ma', @PWD_HASH, 'PHARMACIST', '+212 614-000-003', 'Male', 50, 'Casablanca, Gauthier', 'fr', 'main');

-- Laborantins
INSERT IGNORE INTO users (name, email, password, role, cell, gender, age, address, preferred_language, tenant_id)
VALUES
  ('Rachida Benali',  'rachida.benali@clinique-atlas.ma', @PWD_HASH, 'LAB', '+212 615-000-001', 'Female', 33, 'Casablanca, Sidi Bernoussi', 'fr', 'main'),
  ('Tahar Ouahbi',    'tahar.ouahbi@clinique-atlas.ma', @PWD_HASH, 'LAB', '+212 615-000-002', 'Male', 41, 'Casablanca, Oulfa', 'fr', 'main'),
  ('Mouna Amrani',    'mouna.amrani@clinique-atlas.ma', @PWD_HASH, 'LAB', '+212 615-000-003', 'Female', 36, 'Mohammedia, Centre', 'fr', 'main');

-- Réceptionnistes
INSERT IGNORE INTO users (name, email, password, role, cell, gender, age, address, preferred_language, tenant_id)
VALUES
  ('Samir Loukili',   'samir.loukili@clinique-atlas.ma', @PWD_HASH, 'RECEPTIONIST', '+212 616-000-001', 'Male', 26, 'Casablanca, Sidi Othmane', 'fr', 'main'),
  ('Hafsa El Idrissi','hafsa.elidrissi@clinique-atlas.ma', @PWD_HASH, 'RECEPTIONIST', '+212 616-000-002', 'Female', 24, 'Casablanca, Ain Sebaa', 'fr', 'main');

-- ============================================================================
-- 3. PROFILS (doctor, patient, nurse)
-- ============================================================================

-- 3a. DoctorProfiles (pour les nouveaux médecins)
INSERT IGNORE INTO doctor_profiles (user_id, degree, speciality, license)
SELECT u.id, 
  CASE 
    WHEN u.name LIKE '%Leila%' THEN 'DESM Cardio, FCPS'
    WHEN u.name LIKE '%Hassan Benjelloun%' THEN 'Professeur Agrégé, CHU Ibn Rochd'
    WHEN u.name LIKE '%Nadia Fassi%' THEN 'DESM Pédiatrie, DIU Néonatologie'
    WHEN u.name LIKE '%Samir Ouahbi%' THEN 'CES Pédiatrie, Faculté de Médecine'
    WHEN u.name LIKE '%Mounia El Khayat%' THEN 'DESM Chirurgie Générale'
    WHEN u.name LIKE '%Abdellah Touimi%' THEN 'PU-PH, Chef de Service Chirurgie'
    WHEN u.name LIKE '%Rachid Belmahi%' THEN 'DESM Orthopédie, DIU Traumatologie'
    WHEN u.name LIKE '%Karima Sekkat%' THEN 'CES Orthopédie, CHU Hassan II'
    WHEN u.name LIKE '%Youssef Bennis%' THEN 'DESM Ophtalmologie, DIU Chirurgie Réfractive'
    WHEN u.name LIKE '%Imane Sqalli%' THEN 'DESM Dermatologie, CES Esthétique'
    WHEN u.name LIKE '%Mehdi Kabbaj%' THEN 'DESM Gastro-entérologie, DIU Hépatologie'
    WHEN u.name LIKE '%Fatima Zahra Lamrani%' THEN 'DESM Pneumologie, CES Allergologie'
    WHEN u.name LIKE '%Adil Chraibi%' THEN 'DESM Psychiatrie, DIU Addictologie'
    WHEN u.name LIKE '%Saïda Benkiran%' THEN 'DESM Endocrinologie, DIU Diabétologie'
    WHEN u.name LIKE '%Noureddine Amrani%' THEN 'DESM Radiologie, CES Imagerie'
    ELSE 'DESM Spécialité Médicale'
  END,
  CASE 
    WHEN u.name LIKE '%Leila%' THEN 'Consultante — Cardiologie interventionnelle'
    WHEN u.name LIKE '%Hassan Benjelloun%' THEN 'Senior — Rythmologie et stimulation'
    WHEN u.name LIKE '%Nadia Fassi%' THEN 'Consultante — Pédiatrie générale'
    WHEN u.name LIKE '%Samir Ouahbi%' THEN 'Consultant — Néonatologie'
    WHEN u.name LIKE '%Mounia El Khayat%' THEN 'Chirurgien Général — Viscérale'
    WHEN u.name LIKE '%Abdellah Touimi%' THEN 'Chirurgien Senior — Oncologique'
    WHEN u.name LIKE '%Rachid Belmahi%' THEN 'Consultant — Orthopédie traumatologique'
    WHEN u.name LIKE '%Karima Sekkat%' THEN 'Consultante — Chirurgie du genou'
    WHEN u.name LIKE '%Youssef Bennis%' THEN 'Consultant — Cataracte et LASIK'
    WHEN u.name LIKE '%Imane Sqalli%' THEN 'Consultante — Dermatologie générale'
    WHEN u.name LIKE '%Mehdi Kabbaj%' THEN 'Consultant — Hépatologie'
    WHEN u.name LIKE '%Fatima Zahra Lamrani%' THEN 'Consultante — Pneumologie'
    WHEN u.name LIKE '%Adil Chraibi%' THEN 'Consultant — Psychiatrie adulte'
    WHEN u.name LIKE '%Saïda Benkiran%' THEN 'Consultante — Diabétologie'
    WHEN u.name LIKE '%Noureddine Amrani%' THEN 'Consultant — Imagerie diagnostique'
    ELSE 'Médecin spécialiste'
  END,
  CONCAT('LIC-MAR-', u.id)
FROM users u WHERE u.role = 'DOCTOR' AND u.email LIKE '%@clinique-atlas.ma' AND u.id NOT IN (SELECT user_id FROM doctor_profiles);

-- 3b. PatientProfiles (pour les nouveaux patients)
INSERT IGNORE INTO patient_profiles (user_id, cin, amo_number)
SELECT u.id, 
  CONCAT('CIN', FLOOR(100000 + RAND() * 900000)),
  CONCAT('AMO-2026-', FLOOR(100 + RAND() * 900))
FROM users u WHERE u.role = 'PATIENT' AND u.email LIKE '%@email.ma' AND u.id NOT IN (SELECT user_id FROM patient_profiles);

-- 3c. NurseProfiles
INSERT IGNORE INTO nurse_profiles (user_id, degree, speciality, license)
SELECT u.id,
  CASE
    WHEN u.name LIKE '%Khadija%' THEN 'DTS Infirmier, DIU Soins Intensifs'
    WHEN u.name LIKE '%Mustapha%' THEN 'Licence en Soins Infirmiers, CES Urgences'
    WHEN u.name LIKE '%Sanae%' THEN 'DTS Infirmier Puéricultrice'
    WHEN u.name LIKE '%Hicham%' THEN 'Master en Soins Infirmiers, Bloc Opératoire'
    WHEN u.name LIKE '%Ilham%' THEN 'DTS Infirmier, CES Soins d''Urgence'
    ELSE 'DTS Infirmier'
  END,
  CASE
    WHEN u.name LIKE '%Khadija%' THEN 'Infirmière — Soins intensifs cardiologie'
    WHEN u.name LIKE '%Mustapha%' THEN 'Infirmier — Bloc opératoire'
    WHEN u.name LIKE '%Sanae%' THEN 'Puéricultrice — Pédiatrie'
    WHEN u.name LIKE '%Hicham%' THEN 'Infirmier — Orthopédie'
    WHEN u.name LIKE '%Ilham%' THEN 'Infirmière — Urgences'
    ELSE 'Infirmier(ère)'
  END,
  CONCAT('LIC-INF-', u.id)
FROM users u WHERE u.role = 'NURSE' AND u.id NOT IN (SELECT user_id FROM nurse_profiles);

-- ============================================================================
-- 4. MANUFACTURERS (laboratoires pharmaceutiques)
-- ============================================================================
INSERT IGNORE INTO manufacturers (manufacturer_name, address, contact_number, email, created_at, updated_at, tenant_id)
VALUES
  ('Sotéria Maroc',          'Casablanca, Aïn Sebaâ, Zone Industrielle',              '+212 522-350-001', 'contact@soteria.ma', @NOW, @NOW, 'main'),
  ('Sanofi Maroc',           'Casablanca, Maarif, Avenue Hassan II',                   '+212 522-200-100', 'info@sanofi.ma', @NOW, @NOW, 'main'),
  ('Novartis Maroc',         'Casablanca, Sidi Maârouf, Technopark',                   '+212 520-000-200', 'novartis.ma@novartis.com', @NOW, @NOW, 'main'),
  ('Pfizer Maroc',           'Casablanca, Anfa, Boulevard de la Corniche',             '+212 522-390-300', 'pfizer@pfizer.ma', @NOW, @NOW, 'main'),
  ('GSK Maroc',              'Casablanca, Bourgogne, Rue Azzaitoune',                  '+212 522-480-400', 'gsk.maroc@gsk.com', @NOW, @NOW, 'main'),
  ('Cooper Maroc',           'Casablanca, Mers Sultan, Rue 45',                         '+212 522-540-500', 'cooper@cooper.ma', @NOW, @NOW, 'main'),
  ('Pharma 5',               'Mohammedia, Zone Franche',                               '+212 523-320-600', 'contact@pharma5.ma', @NOW, @NOW, 'main'),
  ('Laboratoires Steripharma','Rabat, Agdal, Rue Tensift',                               '+212 537-770-700', 'steripharma@steri.ma', @NOW, @NOW, 'main'),
  ('Bayer Maroc',            'Casablanca, Californie, Boulevard Al Qods',              '+212 522-990-800', 'bayer.ma@bayer.com', @NOW, @NOW, 'main'),
  ('AstraZeneca Maroc',      'Casablanca, Sidi Maârouf, Quartier d''Affaires',         '+212 520-000-900', 'az.maroc@astrazeneca.com', @NOW, @NOW, 'main'),
  ('Mylan Maroc',            'Casablanca, Roches Noires, Boulevard Med V',             '+212 522-600-010', 'mylan.ma@mylan.com', @NOW, @NOW, 'main'),
  ('Biopharma Maroc',        'Rabat, Hay Riad, Secteur 7',                             '+212 537-210-110', 'info@biopharma.ma', @NOW, @NOW, 'main'),
  ('Laprophan Maroc',        'Casablanca, Aïn Sebaâ, Zone Industrielle',               '+212 522-351-120', 'laprophan@lapro.ma', @NOW, @NOW, 'main'),
  ('Pharmacie Centrale',     'Casablanca, Maarif, Rue Abou Inane',                     '+212 522-220-130', 'pc@pharmacie-centrale.ma', @NOW, @NOW, 'main'),
  ('Promopharm Maroc',       'Casablanca, Sidi Maârouf, Boulevard Al Quods',           '+212 522-980-140', 'contact@promopharm.ma', @NOW, @NOW, 'main');

-- ============================================================================
-- 5. MEDICINES (50+)
-- ============================================================================
INSERT IGNORE INTO medicines (medicine_name, dosage_form, instructions, medicine_strength, price, stock, manufacturer_id, created_at, updated_at, tenant_id)
VALUES
  ('Doliprane 500mg',       'Comprimé', '1 comprimé 3x/jour',       '500 mg',    15, 500,  1, @NOW, @NOW, 'main'),
  ('Doliprane 1000mg',      'Comprimé', '1 comprimé 2x/jour',       '1000 mg',   22, 300,  1, @NOW, @NOW, 'main'),
  ('Efferalgan 500mg',      'Comprimé eff.', '1 sachet 3x/jour',    '500 mg',    18, 200,  2, @NOW, @NOW, 'main'),
  ('Augmentin 1g',          'Comprimé', '1 comprimé 2x/jour 7 jours','1 g',       65, 150,  2, @NOW, @NOW, 'main'),
  ('Amoxicilline 500mg',    'Gélule', '1 gélule 3x/jour 7 jours',   '500 mg',    35, 400,  3, @NOW, @NOW, 'main'),
  ('Azithromycine 250mg',   'Comprimé', '2 comprimés/jour 3 jours',  '250 mg',    48, 180,  3, @NOW, @NOW, 'main'),
  ('Ibuprofène 400mg',      'Comprimé', '1 comprimé 2-3x/jour',     '400 mg',    12, 600,  4, @NOW, @NOW, 'main'),
  ('Paracétamol Enfant',    'Sirop 125ml', '5ml 3-4x/jour',         '125 mg/5ml', 28, 250, 1, @NOW, @NOW, 'main'),
  ('Ventoline 100µg',       'Aérosol', '1-2 bouffées si besoin',    '100 µg',    89, 100,  5, @NOW, @NOW, 'main'),
  ('Pulmicort 200µg',       'Aérosol', '1 bouffée 2x/jour',         '200 µg',    120, 80,  5, @NOW, @NOW, 'main'),
  ('Lisineopril 10mg',      'Comprimé', '1 comprimé/jour',          '10 mg',     45, 200,  6, @NOW, @NOW, 'main'),
  ('Amlodipine 5mg',        'Comprimé', '1 comprimé/jour',          '5 mg',      32, 250,  6, @NOW, @NOW, 'main'),
  ('Metformine 850mg',      'Comprimé', '1 comprimé 2x/jour repas',  '850 mg',    25, 500, 7, @NOW, @NOW, 'main'),
  ('Insuline Rapide 100UI','Stylo 3ml', 'Selon prescription','100 UI/ml', 280, 60, 7, @NOW, @NOW, 'main'),
  ('Oméprazole 20mg',       'Gélule', '1 gélule/jour avant repas',  '20 mg',     38, 350,  8, @NOW, @NOW, 'main'),
  ('Pantoprazole 40mg',     'Comprimé', '1 comprimé/jour',          '40 mg',     42, 200,  8, @NOW, @NOW, 'main'),
  ('Atorvastatine 10mg',    'Comprimé', '1 comprimé/jour soir',     '10 mg',     55, 300,  9, @NOW, @NOW, 'main'),
  ('Rosuvastatine 10mg',    'Comprimé', '1 comprimé/jour',          '10 mg',     62, 200,  9, @NOW, @NOW, 'main'),
  ('Clopidogrel 75mg',      'Comprimé', '1 comprimé/jour',          '75 mg',     78, 180,  3, @NOW, @NOW, 'main'),
  ('Aspirine 100mg',        'Comprimé', '1 comprimé/jour',          '100 mg',    8,  700,  2, @NOW, @NOW, 'main'),
  ('Xarelto 20mg',          'Comprimé', '1 comprimé/jour repas',    '20 mg',     195, 80,  10, @NOW, @NOW, 'main'),
  ('Lovenox 4000UI',       'Stylo 0.4ml', '1 injection/jour',      '4000 UI',   145, 120, 10, @NOW, @NOW, 'main'),
  ('Dafalgan 500mg',        'Comprimé eff.', '1-2 comprimés 3x/jour','500 mg',   20, 400, 1, @NOW, @NOW, 'main'),
  ('Spasfon 80mg',          'Comprimé', '2 comprimés 3x/jour',      '80 mg',     35, 250,  11, @NOW, @NOW, 'main'),
  ('Dexol 8mg',             'Comprimé', '1 comprimé/jour matin',    '8 mg',      90, 150,  11, @NOW, @NOW, 'main'),
  ('Prednisolone 20mg',     'Comprimé', 'Selon protocole',          '20 mg',     40, 180,  5, @NOW, @NOW, 'main'),
  ('Levothyrox 50µg',       'Comprimé', '1 comprimé/jour à jeun',   '50 µg',     55, 300,  12, @NOW, @NOW, 'main'),
  ('Seretide 250µg',       'Aérosol', '1 bouffée 2x/jour',        '250 µg',    165, 70,  5, @NOW, @NOW, 'main'),
  ('Zyrtec 10mg',           'Comprimé', '1 comprimé/jour',          '10 mg',     30, 220,  2, @NOW, @NOW, 'main'),
  ('Mobilat crème 30g',     'Crème', 'Application locale 2-3x/jour','30 g',      45, 160,  13, @NOW, @NOW, 'main'),
  ('Voltarène 50mg',        'Comprimé', '1 comprimé 2x/jour repas', '50 mg',     28, 350,  13, @NOW, @NOW, 'main'),
  ('Flagyl 250mg',          'Comprimé', '1 comprimé 3x/jour',       '250 mg',    22, 200,  3, @NOW, @NOW, 'main'),
  ('Rivotril 2mg',          'Comprimé', '1/2 à 1 comprimé/jour',    '2 mg',      68, 90,   14, @NOW, @NOW, 'main'),
  ('Lexomil 6mg',           'Comprimé', '1 comprimé soir si besoin', '6 mg',      32, 120,  14, @NOW, @NOW, 'main'),
  ('Stilnox 10mg',          'Comprimé', '1 comprimé au coucher',    '10 mg',     45, 100,  14, @NOW, @NOW, 'main'),
  ('Prozac 20mg',           'Gélule', '1 gélule/jour matin',       '20 mg',     78, 130,  14, @NOW, @NOW, 'main'),
  ('Vitamine D3 100000UI', 'Ampoule', '1 ampoule/mois',           '100000 UI', 18, 400, 1, @NOW, @NOW, 'main'),
  ('Fer Gradumet 105mg',   'Comprimé', '1 comprimé/jour matin',    '105 mg',    25, 280,  12, @NOW, @NOW, 'main'),
  ('Tardyferon 80mg',       'Comprimé', '1 comprimé/jour',          '80 mg',     22, 250,  12, @NOW, @NOW, 'main'),
  ('Brufen 600mg',          'Comprimé', '1 comprimé 2x/jour repas', '600 mg',    18, 300,  4, @NOW, @NOW, 'main'),
  ('Ketum gel 50g',         'Gel', 'Application locale 3x/jour',    '50 g',      52, 140,  13, @NOW, @NOW, 'main'),
  ('Daflon 500mg',          'Comprimé', '2 comprimés/jour repas',   '500 mg',    58, 200,  9, @NOW, @NOW, 'main'),
  ('Plaquenil 200mg',       'Comprimé', '1-2 comprimés/jour',       '200 mg',    95, 100,  2, @NOW, @NOW, 'main'),
  ('Tegretol 200mg',        'Comprimé', '1 comprimé 2x/jour',       '200 mg',    48, 120,  3, @NOW, @NOW, 'main'),
  ('Depakine 500mg',        'Comprimé', '1 comprimé 2x/jour',       '500 mg',    72, 100,  3, @NOW, @NOW, 'main'),
  ('Forxiga 10mg',          'Comprimé', '1 comprimé/jour matin',    '10 mg',     185, 90,  10, @NOW, @NOW, 'main'),
  ('Jardiance 25mg',        'Comprimé', '1 comprimé/jour',          '25 mg',     192, 80,  10, @NOW, @NOW, 'main'),
  ('Eliquis 5mg',           'Comprimé', '1 comprimé 2x/jour',       '5 mg',      168, 110, 10, @NOW, @NOW, 'main'),
  ('Mopral 20mg',           'Gélule', '1 gélule/jour matin',       '20 mg',     35, 220,  8, @NOW, @NOW, 'main'),
  ('Solupred 20mg',         'Comprimé eff.', '1-2 comprimés/jour',  '20 mg',     42, 160,  5, @NOW, @NOW, 'main');

-- ============================================================================
-- 6. APPOINTMENTS (100+ sur plusieurs mois)
-- ============================================================================
-- Récupération des IDs médecin et patient
SET @DR_BENALI    = (SELECT id FROM users WHERE email = 'dr.benali@clinique-atlas.ma');
SET @DR_ALAOUI    = (SELECT id FROM users WHERE email = 'dr.alaoui@clinique-atlas.ma');
SET @DR_MANSOURI  = (SELECT id FROM users WHERE email = 'dr.mansouri@clinique-atlas.ma');
SET @DR_BENJELLOUN= (SELECT id FROM users WHERE email = 'dr.benjelloun@clinique-atlas.ma');
SET @DR_FASSI     = (SELECT id FROM users WHERE email = 'dr.fassi@clinique-atlas.ma');
SET @DR_OUAHBI    = (SELECT id FROM users WHERE email = 'dr.ouahbi@clinique-atlas.ma');
SET @DR_ELKHAYAT  = (SELECT id FROM users WHERE email = 'dr.elkhayat@clinique-atlas.ma');
SET @DR_TOUIMI    = (SELECT id FROM users WHERE email = 'dr.touimi@clinique-atlas.ma');
SET @DR_BELMAHI   = (SELECT id FROM users WHERE email = 'dr.belmahi@clinique-atlas.ma');
SET @DR_SEKKAT    = (SELECT id FROM users WHERE email = 'dr.sekkat@clinique-atlas.ma');
SET @DR_BENNIS    = (SELECT id FROM users WHERE email = 'dr.bennis@clinique-atlas.ma');
SET @DR_SQALLI    = (SELECT id FROM users WHERE email = 'dr.sqalli@clinique-atlas.ma');
SET @DR_KABBAJ    = (SELECT id FROM users WHERE email = 'dr.kabbaj@clinique-atlas.ma');
SET @DR_LAMRANI   = (SELECT id FROM users WHERE email = 'dr.lamrani@clinique-atlas.ma');
SET @DR_CHRAIBI   = (SELECT id FROM users WHERE email = 'dr.chraibi@clinique-atlas.ma');
SET @DR_BENKIRAN  = (SELECT id FROM users WHERE email = 'dr.benkiran@clinique-atlas.ma');
SET @DR_AMRANI    = (SELECT id FROM users WHERE email = 'dr.amrani@clinique-atlas.ma');

-- Pharmaciens pour bills
SET @SARA_PHARMA   = (SELECT id FROM users WHERE email = 'pharma@clinique-atlas.ma');
SET @KAMAL_PHARMA  = (SELECT id FROM users WHERE email = 'kamal.bennani@clinique-atlas.ma');
SET @LATIFA_PHARMA = (SELECT id FROM users WHERE email = 'latifa.alaoui@clinique-atlas.ma');
SET @ABDELKRIM_PHARMA = (SELECT id FROM users WHERE email = 'abdelkrim.tazi@clinique-atlas.ma');

-- Rendez-vous AUJOURD'HUI (pour tester le widget dashboard)
INSERT INTO appointments (name, email, phone, gender, age, birthday, date, time, notes, status, userId, doctorId, tenant_id)
SELECT 
  u.name, u.email, u.cell, u.gender, u.age, u.birthday,
  @TODAY,
  ELT(FLOOR(1 + RAND() * 12), '08:00:00','08:30:00','09:00:00','09:30:00','10:00:00','10:30:00','11:00:00','11:30:00','14:00:00','14:30:00','15:00:00','16:00:00'),
  ELT(1 + FLOOR(RAND() * 5), 'Consultation de routine', 'Douleur thoracique', 'Suivi tension artérielle', 'Fièvre persistante', 'Bilan sanguin'),
  ELT(1 + FLOOR(RAND() * 6), 'CONFIRMED','CONFIRMED','CONFIRMED','PENDING','ARRIVED','COMPLETED'),
  u.id,
  @DR_MANSOURI,
  'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 28
ORDER BY u.id
LIMIT 15;

-- Rendez-vous DEMAIN
INSERT INTO appointments (name, email, phone, gender, age, birthday, date, time, notes, status, userId, doctorId, tenant_id)
SELECT 
  u.name, u.email, u.cell, u.gender, u.age, u.birthday,
  DATE_ADD(@TODAY, INTERVAL 1 DAY),
  ELT(1 + FLOOR(RAND() * 10), '08:00:00','09:00:00','09:30:00','10:00:00','11:00:00','11:30:00','14:00:00','15:00:00','16:00:00','17:00:00'),
  ELT(1 + FLOOR(RAND() * 6), 'Consultation de contrôle', 'Maux de tête chroniques', 'Problème digestif', 'Allergie saisonnière', 'Douleurs articulaires', 'Suivi post-opératoire'),
  ELT(1 + FLOOR(RAND() * 4), 'CONFIRMED','CONFIRMED','CONFIRMED','PENDING'),
  u.id,
  @DR_BENALI,
  'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 11 AND 32
ORDER BY u.id
LIMIT 12;

-- Rendez-vous J-1 (hier) — pour tester notifications late/upcoming
INSERT INTO appointments (name, email, phone, gender, age, birthday, date, time, notes, status, userId, doctorId, tenant_id)
SELECT 
  u.name, u.email, u.cell, u.gender, u.age, u.birthday,
  DATE_SUB(@TODAY, INTERVAL 1 DAY),
  ELT(1 + FLOOR(RAND() * 8), '08:30:00','09:00:00','09:30:00','10:00:00','11:00:00','14:00:00','15:00:00','16:30:00'),
  ELT(1 + FLOOR(RAND() * 4), 'Urgence dentaire', 'Fièvre', 'Douleur abdominale', 'Suivi grossesse'),
  ELT(1 + FLOOR(RAND() * 4), 'COMPLETED','COMPLETED','COMPLETED','CANCELLED'),
  u.id,
  @DR_ALAOUI,
  'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 13 AND 30
ORDER BY u.id
LIMIT 10;

-- Rendez-vous semaine dernière
INSERT INTO appointments (name, email, phone, gender, age, birthday, date, time, notes, status, userId, doctorId, tenant_id)
SELECT 
  u.name, u.email, u.cell, u.gender, u.age, u.birthday,
  DATE_SUB(@TODAY, INTERVAL FLOOR(2 + RAND() * 6) DAY),
  CONCAT(LPAD(FLOOR(8 + RAND() * 10), 2, '0'), ':00:00'),
  ELT(1 + FLOOR(RAND() * 7), 'Consultation', 'Renouvellement ordonnance', 'Dépistage', 'Vaccination', 'Certificat médical', 'Douleurs lombaires', 'Problème de vue'),
  CASE WHEN RAND() > 0.3 THEN 'COMPLETED' ELSE 'CANCELLED' END,
  u.id,
  ELT(1 + FLOOR(RAND() * 5), @DR_BENALI, @DR_FASSI, @DR_BELMAHI, @DR_KABBAJ, @DR_LAMRANI),
  'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 40
ORDER BY u.id
LIMIT 20;

-- Rendez-vous SEMAINE PROCHAINE
INSERT INTO appointments (name, email, phone, gender, age, birthday, date, time, notes, status, userId, doctorId, tenant_id)
SELECT 
  u.name, u.email, u.cell, u.gender, u.age, u.birthday,
  DATE_ADD(@TODAY, INTERVAL FLOOR(2 + RAND() * 6) DAY),
  CONCAT(LPAD(FLOOR(8 + RAND() * 10), 2, '0'), ':00:00'),
  ELT(1 + FLOOR(RAND() * 6), 'Consultation spécialiste', 'IRM lombaire', 'Échographie', 'Bilan cardiaque', 'Test effort', 'Consultation diabète'),
  ELT(1 + FLOOR(RAND() * 3), 'CONFIRMED','CONFIRMED','PENDING'),
  u.id,
  ELT(1 + FLOOR(RAND() * 10), @DR_BENALI, @DR_ALAOUI, @DR_MANSOURI, @DR_BENJELLOUN, @DR_FASSI, @DR_ELKHAYAT, @DR_BELMAHI, @DR_BENNIS, @DR_SQALLI, @DR_CHRAIBI),
  'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 40
ORDER BY u.id
LIMIT 25;

-- Rendez-vous MOIS DERNIER (complétés/annulés)
INSERT INTO appointments (name, email, phone, gender, age, birthday, date, time, notes, status, userId, doctorId, tenant_id)
SELECT 
  u.name, u.email, u.cell, u.gender, u.age, u.birthday,
  DATE_SUB(@TODAY, INTERVAL FLOOR(15 + RAND() * 30) DAY),
  CONCAT(LPAD(FLOOR(8 + RAND() * 10), 2, '0'), ':00:00'),
  ELT(1 + FLOOR(RAND() * 8), 'Suivi médical', 'Analyse de sang', 'Radio pulmonaire', 'Consultation annuelle', 'Allergie', 'Problème thyroïde', 'Trouble du sommeil', 'Dépression'),
  CASE WHEN RAND() > 0.25 THEN 'COMPLETED' ELSE 'CANCELLED' END,
  u.id,
  ELT(1 + FLOOR(RAND() * 12), @DR_BENALI, @DR_ALAOUI, @DR_MANSOURI, @DR_FASSI, @DR_ELKHAYAT, @DR_BELMAHI, @DR_SEKKAT, @DR_BENNIS, @DR_KABBAJ, @DR_LAMRANI, @DR_BENKIRAN, @DR_AMRANI),
  'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 45
ORDER BY u.id
LIMIT 30;

-- Rendez-vous MOIS PROCHAIN
INSERT INTO appointments (name, email, phone, gender, age, birthday, date, time, notes, status, userId, doctorId, tenant_id)
SELECT 
  u.name, u.email, u.cell, u.gender, u.age, u.birthday,
  DATE_ADD(@TODAY, INTERVAL FLOOR(15 + RAND() * 30) DAY),
  CONCAT(LPAD(FLOOR(8 + RAND() * 10), 2, '0'), ':00:00'),
  ELT(1 + FLOOR(RAND() * 6), 'Consultation programmée', 'Bilan annuel', 'Échographie de contrôle', 'Scanner', 'IRM', 'Test allergologique'),
  ELT(1 + FLOOR(RAND() * 3), 'CONFIRMED','CONFIRMED','PENDING'),
  u.id,
  ELT(1 + FLOOR(RAND() * 15), @DR_BENALI, @DR_ALAOUI, @DR_MANSOURI, @DR_BENJELLOUN, @DR_OUAHBI, @DR_ELKHAYAT, @DR_TOUIMI, @DR_BELMAHI, @DR_SEKKAT, @DR_BENNIS, @DR_SQALLI, @DR_KABBAJ, @DR_CHRAIBI, @DR_BENKIRAN, @DR_AMRANI),
  'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 45
ORDER BY u.id
LIMIT 20;

-- ============================================================================
-- 7. BILLS (factures)
-- ============================================================================
INSERT INTO bills (invoice_number, invoice_type, name, phone, email, address, invoice_date, total_amount, amount_paid, balance, status, description, currency, amount_ht, tva_rate, amount_tva, amount_ttc, patient_id, doctor_id, pharmacist_id, created_at, updated_at, tenant_id)
SELECT
  CONCAT('FAC-', YEAR(@TODAY), '-', LPAD(FLOOR(1000 + RAND() * 9000), 5, '0')),
  'INVOICE',
  u.name, u.cell, u.email, u.address,
  DATE_SUB(@TODAY, INTERVAL FLOOR(RAND() * 60) DAY),
  FLOOR(200 + RAND() * 3000),
  FLOOR(100 + RAND() * 2800),
  FLOOR(50 + RAND() * 500),
  ELT(1 + FLOOR(RAND() * 4), 'PENDING','ISSUED','PAID','PAID'),
  ELT(1 + FLOOR(RAND() * 5), 'Consultation médicale', 'Analyse sanguine complète', 'Radiographie pulmonaire', 'Échographie abdominale', 'Scanner cérébral'),
  'MAD',
  FLOOR(200 + RAND() * 2500),
  20,
  FLOOR(50 + RAND() * 500),
  FLOOR(250 + RAND() * 3000),
  u.id,
  ELT(1 + FLOOR(RAND() * 5), @DR_BENALI, @DR_ALAOUI, @DR_MANSOURI, @DR_FASSI, @DR_ELKHAYAT),
  ELT(1 + FLOOR(RAND() * 3), @SARA_PHARMA, @KAMAL_PHARMA, @LATIFA_PHARMA),
  @NOW, @NOW, 'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 40
ORDER BY u.id
LIMIT 40;

-- ============================================================================
-- 8. PRESCRIPTIONS
-- ============================================================================
INSERT INTO prescriptions (prescription_date, notes, doctor_id, patient_id, created_at, updated_at, tenant_id)
SELECT
  DATE_SUB(@TODAY, INTERVAL FLOOR(RAND() * 45) DAY),
  ELT(1 + FLOOR(RAND() * 5), 'Traitement 7 jours', 'Traitement 10 jours', 'Traitement chronique', 'Antibiothérapie', 'Antalgiques'),
  ELT(1 + FLOOR(RAND() * 10), @DR_BENALI, @DR_ALAOUI, @DR_MANSOURI, @DR_FASSI, @DR_ELKHAYAT, @DR_BELMAHI, @DR_KABBAJ, @DR_LAMRANI, @DR_CHRAIBI, @DR_BENKIRAN),
  u.id,
  @NOW, @NOW, 'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 40
ORDER BY u.id
LIMIT 30;

-- Lier les médicaments aux prescriptions (dans bills_medicine_list via la table de jointure)
-- Note: la jointure bills_medicine_list est gérée par JPA ManyToMany. 
-- On alimente directement la table de liaison.

-- ============================================================================
-- 9. DIAGNOSTICS
-- ============================================================================
INSERT INTO diagnostics (test_date, test_result, price, doctor_id, patient_id, created_at, updated_at, tenant_id)
SELECT
  DATE_SUB(@TODAY, INTERVAL FLOOR(RAND() * 60) DAY),
  ELT(1 + FLOOR(RAND() * 5), 'Normal', 'Anomalie bénigne', 'Pathologie confirmée', 'En cours d''analyse', 'Résultats négatifs'),
  FLOOR(150 + RAND() * 2000),
  ELT(1 + FLOOR(RAND() * 8), @DR_BENALI, @DR_ALAOUI, @DR_MANSOURI, @DR_FASSI, @DR_ELKHAYAT, @DR_KABBAJ, @DR_LAMRANI, @DR_AMRANI),
  u.id,
  @NOW, @NOW, 'main'
FROM users u WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 40
ORDER BY u.id
LIMIT 30;

-- ============================================================================
-- 10. TESTS (analyses médicales)
-- ============================================================================
INSERT INTO tests (test_name, description, result, instructions, created_at, updated_at, tenant_id)
VALUES
  ('NFS (Numération Formule Sanguine)', 'Comptage globules rouges, blancs, plaquettes', 'Normal', 'À jeun 8h', @NOW, @NOW, 'main'),
  ('Glycémie à jeun', 'Mesure du taux de sucre dans le sang', '1.05 g/L', 'À jeun 12h', @NOW, @NOW, 'main'),
  ('HbA1c (Hémoglobine glyquée)', 'Contrôle glycémie sur 3 mois', '6.2%', 'Sans préparation', @NOW, @NOW, 'main'),
  ('Bilan lipidique', 'Cholestérol total, HDL, LDL, triglycérides', 'Normal', 'À jeun 12h', @NOW, @NOW, 'main'),
  ('Bilan hépatique', 'Transaminases ALAT/ASAT, gamma GT, bilirubine', 'ALAT légèrement élevé', 'À jeun 8h', @NOW, @NOW, 'main'),
  ('Bilan rénal', 'Urée, créatinine, acide urique', 'Normal', 'Sans préparation', @NOW, @NOW, 'main'),
  ('CRP (Protéine C réactive)', 'Marqueur inflammation', '5 mg/L', 'Sans préparation', @NOW, @NOW, 'main'),
  ('VS (Vitesse de sédimentation)', 'Marqueur inflammation', '12 mm/h', 'Sans préparation', @NOW, @NOW, 'main'),
  ('TSH (Thyréostimuline)', 'Dosage hormonal thyroïdien', '2.5 mUI/L', 'Sans préparation', @NOW, @NOW, 'main'),
  ('Ferritine', 'Dosage des réserves en fer', '65 µg/L', 'À jeun 8h', @NOW, @NOW, 'main'),
  ('Vitamine B12', 'Dosage vitamine B12', '350 pg/mL', 'À jeun 8h', @NOW, @NOW, 'main'),
  ('Vitamine D', 'Dosage 25-OH vitamine D', '28 ng/mL', 'Sans préparation', @NOW, @NOW, 'main'),
  ('ECBU (Examen Cytobactériologique des Urines)', 'Analyse d\'urine complète', 'Stérile', 'Premières urines du matin', @NOW, @NOW, 'main'),
  ('Test de grossesse (β-HCG)', 'Dosage hormone HCG', 'Négatif', 'Sans préparation', @NOW, @NOW, 'main'),
  ('Sérologie VIH', 'Dépistage VIH 1 et 2', 'Négatif', 'Avec consentement', @NOW, @NOW, 'main'),
  ('Groupage sanguin ABO/Rh', 'Détermination groupe sanguin', 'A+', 'Sans préparation', @NOW, @NOW, 'main'),
  ('Hémostase (TP, TCA)', 'Bilan de coagulation', 'Normal', 'Sans préparation', @NOW, @NOW, 'main'),
  ('Ionogramme sanguin', 'Sodium, potassium, calcium, chlore', 'Normal', 'Sans préparation', @NOW, @NOW, 'main'),
  ('Cortisol', 'Dosage cortisol sanguin', '15 µg/dL', 'À jeun, avant 9h', @NOW, @NOW, 'main'),
  ('Test d\'effort', 'Épreuve d\'effort cardiaque', 'Normal', 'Tenue sportive', @NOW, @NOW, 'main');

-- ============================================================================
-- 11. REPORTS (rapports d'analyses)
-- ============================================================================
INSERT INTO reports (report_name, description, sample_id, report_result, interpretation, patient_id, test_id, test_date, created_at, updated_at, tenant_id)
SELECT
  CONCAT('Rapport - ', t.test_name),
  CONCAT('Analyse : ', t.description),
  CONCAT('ECH-', FLOOR(10000 + RAND() * 90000)),
  ELT(1 + FLOOR(RAND() * 3), 'Normal', 'Anomalie détectée', 'Dans les normes'),
  ELT(1 + FLOOR(RAND() * 4), 'Aucune anomalie significative', 'Légère élévation à surveiller', 'Résultat dans les limites de la normale', 'Anomalie nécessitant un suivi'),
  u.id,
  t.id,
  DATE_SUB(@TODAY, INTERVAL FLOOR(RAND() * 30) DAY),
  @NOW, @NOW, 'main'
FROM users u, tests t
WHERE u.role = 'PATIENT' AND u.id BETWEEN 9 AND 30 AND t.id BETWEEN 1 AND 15
LIMIT 25;

-- ============================================================================
-- 12. LIER MÉDICAMENTS AUX FACTURES
--    (chaque facture reçoit 1 à 3 médicaments aléatoires)
-- ============================================================================
INSERT INTO bills_medicine_list (bill_id, medicine_list_id)
SELECT b.id, m.id
FROM bills b
JOIN medicines m ON m.id = 1 + (b.id % 49)
WHERE b.id <= 40
UNION ALL
SELECT b.id, m.id
FROM bills b
JOIN medicines m ON m.id = 1 + ((b.id + 10) % 49)
WHERE b.id <= 30
UNION ALL
SELECT b.id, m.id
FROM bills b
JOIN medicines m ON m.id = 1 + ((b.id + 25) % 49)
WHERE b.id <= 20;

-- ============================================================================
-- FIN DU SCRIPT — RÉCAPITULATIF
-- ============================================================================
SELECT '✅ SEED COMPLETED' as status;
SELECT CONCAT('  Departments: ', COUNT(*)) FROM departments;
SELECT CONCAT('  Users: ', COUNT(*)) FROM users;
SELECT CONCAT('  Patients: ', COUNT(*)) FROM users WHERE role = 'PATIENT';
SELECT CONCAT('  Doctors: ', COUNT(*)) FROM users WHERE role = 'DOCTOR';
SELECT CONCAT('  Appointments: ', COUNT(*)) FROM appointments;
SELECT CONCAT('  Bills: ', COUNT(*)) FROM bills;
SELECT CONCAT('  Medicines: ', COUNT(*)) FROM medicines;
SELECT CONCAT('  Manufacturers: ', COUNT(*)) FROM manufacturers;
SELECT CONCAT('  Prescriptions: ', COUNT(*)) FROM prescriptions;
SELECT CONCAT('  Diagnostics: ', COUNT(*)) FROM diagnostics;
SELECT CONCAT('  Tests: ', COUNT(*)) FROM tests;
SELECT CONCAT('  Reports: ', COUNT(*)) FROM reports;
