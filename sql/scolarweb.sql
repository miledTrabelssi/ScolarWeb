CREATE DATABASE IF NOT EXISTS scolarweb
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE scolarweb;

CREATE TABLE utilisateur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  login VARCHAR(50) NOT NULL UNIQUE,
  mot_de_passe CHAR(64) NOT NULL,
  nom_complet VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  CONSTRAINT chk_role CHECK (role IN ('ADMIN', 'ENSEIGNANT'))
);

CREATE TABLE filiere (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(10) NOT NULL UNIQUE,
  libelle VARCHAR(100) NOT NULL
);

CREATE TABLE etudiant (
  id INT AUTO_INCREMENT PRIMARY KEY,
  matricule CHAR(8) NOT NULL UNIQUE,
  nom VARCHAR(50) NOT NULL,
  prenom VARCHAR(50) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  date_naissance DATE,
  filiere_id INT NOT NULL,
  CONSTRAINT fk_etudiant_filiere FOREIGN KEY (filiere_id) REFERENCES filiere(id)
);

CREATE TABLE module (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(10) NOT NULL UNIQUE,
  intitule VARCHAR(100) NOT NULL,
  coefficient INT NOT NULL,
  filiere_id INT NOT NULL,
  enseignant_id INT,
  CONSTRAINT chk_coef CHECK (coefficient BETWEEN 1 AND 6),
  CONSTRAINT fk_module_filiere FOREIGN KEY (filiere_id) REFERENCES filiere(id),
  CONSTRAINT fk_module_enseignant FOREIGN KEY (enseignant_id) REFERENCES utilisateur(id)
    ON DELETE SET NULL
);

CREATE TABLE note (
  id INT AUTO_INCREMENT PRIMARY KEY,
  valeur DECIMAL(4,2) NOT NULL,
  date_saisie TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  etudiant_id INT NOT NULL,
  module_id INT NOT NULL,
  CONSTRAINT chk_valeur CHECK (valeur BETWEEN 0 AND 20),
  CONSTRAINT uq_note UNIQUE (etudiant_id, module_id),
  CONSTRAINT fk_note_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiant(id) ON DELETE CASCADE,
  CONSTRAINT fk_note_module FOREIGN KEY (module_id) REFERENCES module(id)
);

-- Comptes : admin / admin123, kone / prof123, diallo / prof123
INSERT INTO utilisateur (login, mot_de_passe, nom_complet, role) VALUES
('admin',  SHA2('admin123', 256), 'Administrateur', 'ADMIN'),
('kone',   SHA2('prof123', 256),  'Awa Koné',       'ENSEIGNANT'),
('diallo', SHA2('prof123', 256),  'Moussa Diallo',  'ENSEIGNANT');

INSERT INTO filiere (code, libelle) VALUES
('GL', 'Génie logiciel'),
('RT', 'Réseaux et télécommunications');

INSERT INTO module (code, intitule, coefficient, filiere_id, enseignant_id) VALUES
('JAVA', 'Programmation Java EE', 3, 1, 2),
('BDD',  'Bases de données',      2, 1, 3),
('ANG',  'Anglais technique',     1, 1, 3),
('RES',  'Réseaux TCP/IP',        3, 2, 3),
('SYS',  'Systèmes Linux',        2, 2, 2);

INSERT INTO etudiant (matricule, nom, prenom, email, date_naissance, filiere_id) VALUES
('ETU00001', 'Traoré',  'Fatou',    'fatou.traore@ecole.test',      '2004-03-12', 1),
('ETU00002', 'Mensah',  'Kofi',     'kofi.mensah@ecole.test',       '2003-11-02', 1),
('ETU00003', 'Benali',  'Yasmine',  'yasmine.benali@ecole.test',    '2004-07-25', 1),
('ETU00004', 'Okafor',  'Chinedu',  'chinedu.okafor@ecole.test',    '2003-01-30', 1),
('ETU00005', 'Ndiaye',  'Aminata',  'aminata.ndiaye@ecole.test',    '2004-09-14', 2),
('ETU00006', 'Hamadou', 'Ibrahim',  'ibrahim.hamadou@ecole.test',   '2002-12-08', 2);

-- ETU00001 : moyenne 12,00, Admis · ETU00002 : note < 6, Rattrapage
-- ETU00003 : Ajourné · ETU00004 : module ANG non noté, En cours
INSERT INTO note (etudiant_id, module_id, valeur) VALUES
(1, 1, 14.00), (1, 2, 9.00),  (1, 3, 12.00),
(2, 1, 15.50), (2, 2, 5.00),  (2, 3, 13.00),
(3, 1, 6.00),  (3, 2, 7.50),  (3, 3, 8.00),
(4, 1, 11.00), (4, 2, 12.25),
(5, 4, 16.00), (5, 5, 17.50);

-- Utilisateur MySQL dédié à l'application (jamais root)
CREATE USER IF NOT EXISTS 'scolar_app'@'localhost' IDENTIFIED BY 'Scolar#2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON scolarweb.* TO 'scolar_app'@'localhost';
FLUSH PRIVILEGES;
INSERT INTO etudiant (matricule, nom, prenom, email, filiere_id)
WITH RECURSIVE s(n) AS (SELECT 7 UNION ALL SELECT n + 1 FROM s WHERE n < 20)
SELECT CONCAT('ETU', LPAD(n, 5, '0')), CONCAT('Test', n), 'Demo', CONCAT('test', n, '@ecole.test'), 1 FROM s;