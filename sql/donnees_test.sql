SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE emprunt;
TRUNCATE TABLE adherent;
TRUNCATE TABLE livre;
TRUNCATE TABLE categorie;
TRUNCATE TABLE utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================
-- CATEGORIES
INSERT INTO categorie (libelle, description) VALUES
('Roman',        'Fiction littéraire et romans'),
('Science',      'Sciences naturelles et exactes'),
('Histoire',     'Histoire et géographie'),
('Informatique', 'Informatique et technologies'),
('Philosophie',  'Philosophie et sciences humaines'),
('Jeunesse',     'Livres pour enfants et adolescents'),
('Droit',        'Droit et jurisprudence'),
('Economie',     'Economie et gestion'),
('Art',          'Arts, musique et culture'),
('Autre',        'Autres catégories');

-- =============================================================
-- UTILISATEURS
-- Les mots de passe sont hashés avec BCrypt.
-- admin     → admin123
-- biblio1   → biblio123
-- =============================================================
INSERT INTO utilisateur (login, motDePasse, nom, prenom, email, profil, actif, date_creation, doit_changer_mdp) VALUES
(
  'admin',
  '$2a$12$2eECCxR7R2HxVHiCrFhBiOFiVFDmkwFwWuvxYqPH3oKjfKN5msrOe',
  'Admin', 'Principal',
  'admin@bibliotheque.sn',
  'ADMIN', 1, NOW(), 0
),
(
  'biblio1',
  '$2a$12$wQ3tKQlR1nLqHjN2fG5zUOZxv6YkPdM4sX8aBcDeFgHiJkLmNoPqR',
  'Diallo', 'Aminata',
  'aminata.diallo@bibliotheque.sn',
  'BIBLIOTHECAIRE', 1, NOW(), 0
);

-- =============================================================
-- LIVRES
INSERT INTO livre (isbn, titre, auteur, categorie, anneePublication, nombreExemplaires, disponible) VALUES
('978-2-07-036024-5', 'Les Misérables',             'Victor Hugo',          'Roman',        1862, 3, 1),
('978-2-07-040850-4', 'Le Petit Prince',             'Antoine de St-Exupéry','Roman',        1943, 5, 1),
('978-2-07-036822-7', "L'Etranger",                  'Albert Camus',         'Roman',        1942, 2, 1),
('978-2-07-041239-6', 'Germinal',                    'Emile Zola',           'Roman',        1885, 2, 1),
('978-2-07-036025-2', 'Madame Bovary',               'Gustave Flaubert',     'Roman',        1857, 2, 1),
('978-2-07-040033-1', 'Une si longue lettre',        'Mariama Bâ',           'Roman',        1979, 4, 1),
('978-2-07-036822-8', 'Xala',                        'Ousmane Sembène',      'Roman',        1973, 3, 1),
('978-2-07-040102-4', 'Les Bouts de bois de Dieu',   'Ousmane Sembène',      'Roman',        1960, 2, 1),
('978-2-07-036823-1', 'Histoire de la philosophie',  'Emile Bréhier',        'Philosophie',  1926, 2, 1),
('978-2-07-041111-5', 'Introduction à Java',         'James Gosling',        'Informatique', 2015, 3, 1),
('978-2-07-041112-2', 'Bases de données MySQL',      'Michael Kofler',       'Informatique', 2018, 2, 1),
('978-2-07-041113-9', 'Droit civil sénégalais',      'Auteur Juridique',     'Droit',        2010, 2, 1),
('978-2-07-041114-6', 'Economie africaine',          'Auteur Economie',      'Economie',     2019, 3, 1),
('978-2-07-041115-3', 'Histoire du Sénégal',         'Auteur Histoire',      'Histoire',     2005, 4, 1),
('978-2-07-041116-0', 'Sciences de la vie',          'Auteur Science',       'Science',      2020, 2, 1);

-- =============================================================
-- ADHERENTS
INSERT INTO adherent (matricule, nom, prenom, email, telephone, adresse, dateInscription, actif) VALUES
('ADH-2024-0001', 'Ndiaye',   'Moussa',    'moussa.ndiaye@email.com',   '+221 77 123 45 67', 'Dakar Plateau',      '2024-01-15', 1),
('ADH-2024-0002', 'Fall',     'Fatou',     'fatou.fall@email.com',      '+221 76 234 56 78', 'Parcelles Assainies','2024-02-03', 1),
('ADH-2024-0003', 'Diop',     'Ibrahima',  'ibrahima.diop@email.com',   '+221 70 345 67 89', 'Médina',             '2024-02-20', 1),
('ADH-2024-0004', 'Sarr',     'Aïssatou',  'aissatou.sarr@email.com',   '+221 78 456 78 90', 'Grand Yoff',         '2024-03-10', 1),
('ADH-2024-0005', 'Mbaye',    'Cheikh',    'cheikh.mbaye@email.com',     '+221 77 567 89 01', 'HLM',                '2024-03-25', 1),
('ADH-2024-0006', 'Gueye',    'Mariama',   'mariama.gueye@email.com',   '+221 76 678 90 12', 'Ouakam',             '2024-04-05', 1),
('ADH-2024-0007', 'Sow',      'Aliou',     'aliou.sow@email.com',       '+221 70 789 01 23', 'Yoff',               '2024-04-18', 1),
('ADH-2024-0008', 'Ba',       'Rokhaya',   'rokhaya.ba@email.com',      '+221 78 890 12 34', 'Pikine',             '2024-05-02', 0),
('ADH-2024-0009', 'Kane',     'Mamadou',   'mamadou.kane@email.com',    '+221 77 901 23 45', 'Guédiawaye',         '2024-05-20', 1),
('ADH-2024-0010', 'Diallo',   'Ndéye',     'ndeye.diallo@email.com',    '+221 76 012 34 56', 'Rufisque',           '2024-06-08', 1);

-- =============================================================

-- Emprunts en cours (pas de date retour effective)
INSERT INTO emprunt (livre_id, adherent_id, utilisateur_id, date_emprunt, date_retour_prevue, date_retour_effective, penalite)
SELECT l.id, a.id, u.id, '2026-02-15', '2026-03-01', NULL, 0
FROM livre l, adherent a, utilisateur u
WHERE l.titre = 'Les Misérables' AND a.matricule = 'ADH-2024-0001' AND u.login = 'admin'
LIMIT 1;

INSERT INTO emprunt (livre_id, adherent_id, utilisateur_id, date_emprunt, date_retour_prevue, date_retour_effective, penalite)
SELECT l.id, a.id, u.id, '2026-02-20', '2026-03-06', NULL, 0
FROM livre l, adherent a, utilisateur u
WHERE l.titre = 'Le Petit Prince' AND a.matricule = 'ADH-2024-0002' AND u.login = 'biblio1'
LIMIT 1;

INSERT INTO emprunt (livre_id, adherent_id, utilisateur_id, date_emprunt, date_retour_prevue, date_retour_effective, penalite)
SELECT l.id, a.id, u.id, '2026-01-10', '2026-01-24', NULL, 700
FROM livre l, adherent a, utilisateur u
WHERE l.titre = 'Germinal' AND a.matricule = 'ADH-2024-0003' AND u.login = 'admin'
LIMIT 1;

-- Emprunts retournés
INSERT INTO emprunt (livre_id, adherent_id, utilisateur_id, date_emprunt, date_retour_prevue, date_retour_effective, penalite)
SELECT l.id, a.id, u.id, '2026-01-05', '2026-01-19', '2026-01-18', 0
FROM livre l, adherent a, utilisateur u
WHERE l.titre = 'Une si longue lettre' AND a.matricule = 'ADH-2024-0004' AND u.login = 'admin'
LIMIT 1;

INSERT INTO emprunt (livre_id, adherent_id, utilisateur_id, date_emprunt, date_retour_prevue, date_retour_effective, penalite)
SELECT l.id, a.id, u.id, '2026-01-20', '2026-02-03', '2026-02-10', 700
FROM livre l, adherent a, utilisateur u
WHERE l.titre = 'Xala' AND a.matricule = 'ADH-2024-0005' AND u.login = 'biblio1'
LIMIT 1;

-- =============================================================
-- VÉRIFICATION
SELECT 'Utilisateurs' AS table_name, COUNT(*) AS nb FROM utilisateur
UNION ALL SELECT 'Livres',    COUNT(*) FROM livre
UNION ALL SELECT 'Adherents', COUNT(*) FROM adherent
UNION ALL SELECT 'Emprunts',  COUNT(*) FROM emprunt
UNION ALL SELECT 'Categories',COUNT(*) FROM categorie;