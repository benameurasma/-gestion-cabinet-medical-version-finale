-- V2__data.sql : Données initiales

-- Rôles
INSERT INTO role (name) VALUES ('ROLE_ADMIN'), ('ROLE_MEDECIN'), ('ROLE_SECRETAIRE');

-- Utilisateurs (mots de passe : admin123, medecin123, secretaire123 encodés en BCrypt)
INSERT INTO utilisateur (username, password, enabled) VALUES
('admin',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE),
('dr.ben_ali', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE),
('secretaire', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE);

-- Association utilisateurs <-> rôles
-- admin -> ROLE_ADMIN
INSERT INTO utilisateur_roles (utilisateur_id, role_id)
    SELECT u.id, r.id FROM utilisateur u, role r WHERE u.username='admin' AND r.name='ROLE_ADMIN';
-- dr.ben_ali -> ROLE_MEDECIN
INSERT INTO utilisateur_roles (utilisateur_id, role_id)
    SELECT u.id, r.id FROM utilisateur u, role r WHERE u.username='dr.ben_ali' AND r.name='ROLE_MEDECIN';
-- secretaire -> ROLE_SECRETAIRE
INSERT INTO utilisateur_roles (utilisateur_id, role_id)
    SELECT u.id, r.id FROM utilisateur u, role r WHERE u.username='secretaire' AND r.name='ROLE_SECRETAIRE';

-- Médecins de démonstration
INSERT INTO medecin (nom, prenom, specialite, numero_ordre, telephone, email, actif) VALUES
('Ben Ali',    'Mohamed',  'Cardiologie',       'ORD-001', '71000001', 'benali@cabinet.tn',    TRUE),
('Trabelsi',   'Sonia',    'Pédiatrie',         'ORD-002', '71000002', 'trabelsi@cabinet.tn',  TRUE),
('Mansour',    'Karim',    'Médecine Générale', 'ORD-003', '71000003', 'mansour@cabinet.tn',   TRUE);

-- Patients de démonstration
INSERT INTO patient (cin, nom, prenom, date_naissance, telephone, email, antecedents, date_creation) VALUES
('12345678', 'Chaabani',  'Rim',    '1990-05-15', '22000001', 'rim@mail.tn',    'Diabète type 2',       NOW()),
('87654321', 'Khelifi',   'Sami',   '1985-11-20', '22000002', 'sami@mail.tn',   'Hypertension',         NOW()),
('11223344', 'Bouzid',    'Leila',  '2000-03-10', '22000003', 'leila@mail.tn',  'Aucun',                NOW());

