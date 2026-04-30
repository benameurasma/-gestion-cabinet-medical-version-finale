-- V1__init.sql : Création du schéma de la base de données Cabinet Médical

-- Table des rôles utilisateur
CREATE TABLE role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Table des utilisateurs (Spring Security)
CREATE TABLE utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

-- Table de jointure utilisateur <-> rôle
CREATE TABLE utilisateur_roles (
    utilisateur_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (utilisateur_id, role_id),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
    FOREIGN KEY (role_id) REFERENCES role(id)
);

-- Table Patient
CREATE TABLE patient (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cin VARCHAR(20) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    date_naissance DATE NOT NULL,
    telephone VARCHAR(20),
    email VARCHAR(100),
    antecedents TEXT,
    date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table Médecin
CREATE TABLE medecin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    specialite VARCHAR(100) NOT NULL,
    numero_ordre VARCHAR(50) NOT NULL UNIQUE,
    telephone VARCHAR(20),
    email VARCHAR(100),
    actif BOOLEAN NOT NULL DEFAULT TRUE
);

-- Table Rendez-vous
CREATE TABLE rendez_vous (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    medecin_id BIGINT NOT NULL,
    date_heure DATETIME NOT NULL,
    duree_minutes INT NOT NULL DEFAULT 30,
    statut VARCHAR(20) NOT NULL DEFAULT 'PLANIFIE',
    motif VARCHAR(255),
    FOREIGN KEY (patient_id) REFERENCES patient(id),
    FOREIGN KEY (medecin_id) REFERENCES medecin(id)
);

-- Table Ordonnance
CREATE TABLE ordonnance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rendez_vous_id BIGINT NOT NULL UNIQUE,
    date_emission DATE NOT NULL,
    observations TEXT,
    FOREIGN KEY (rendez_vous_id) REFERENCES rendez_vous(id)
);

-- Table Ligne de médicament
CREATE TABLE ligne_medicament (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ordonnance_id BIGINT NOT NULL,
    nom_medicament VARCHAR(200) NOT NULL,
    posologie VARCHAR(200) NOT NULL,
    duree VARCHAR(100),
    FOREIGN KEY (ordonnance_id) REFERENCES ordonnance(id)
);

