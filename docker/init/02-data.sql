-- Données initiales importées depuis sgpa.db

-- Utilisateurs
INSERT INTO utilisateur (login, password_hash, nom, prenom, role) VALUES
    ('admin', '$2a$10$Q0PDrp.fTsu2HLLVUxMPzOWfCZ2djbUvdg.WXD1SldYCUfhlesVwi', 'Chebbah', 'Mathias', 'PHARMACIEN'),
    ('barbier', '$2a$10$KVCbVz9dgwSKkUBPHSHa2u39Z4xQY7D0KwfjZpKtNVGP7tXUTkdu.', 'Barbier', 'Hugues', 'PREPARATEUR'),
    ('savio', '$2a$10$GeastRzzjNDNneeP14p4BOBoTJp1qxvIFEptaw9FRlojaKUi7c7o.', 'Haykal', 'Savio', 'PHARMACIEN'),
    ('cyp', '$2a$10$4.TNaU0xAzZmcJUHrlF8lO.7tlD7Q4YEJEI6EeCiUKMeJfxTP8iei', 'Méjat', 'Cyprien', 'PHARMACIEN'),
    ('amina', '$2a$10$oLpRUGgEKBerp62rKtlJkOwm4JX/bx6YVbvvx.K/VfaO8llwCz7Ze', 'Yous', 'Amina', 'PHARMACIEN'),
    ('nadine', '$2a$10$NhusXCMK6jTfYMwcDBO5Demuth3mLbgyIDZxVnky9RRDKBoBy2wJm', 'Nadine', 'Nadine', 'PHARMACIEN');

-- Fournisseurs
INSERT INTO fournisseur (nom, contact, adresse) VALUES
    ('Pharmafrance', '01.23.45.67.89', '12 rue de la Santé, Paris'),
    ('France Médicaments', '01.98.76.54.32', '45 avenue des Sciences, Lyon');

-- Médicaments
INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) VALUES
    ('Doliprane', 'Paracétamol', 'Comprimé', '1000mg', 3.50, FALSE),
    ('Ibuprofène 400', 'Ibuprofène', 'Comprimé', '400mg', 4.20, FALSE),
    ('Amoxicilline', 'Amoxicilline', 'Comprimé effervescent', '500g', 8.50, TRUE),
    ('Aspirine', 'Acide acétylsalicylique', 'Comprimé effervescent', '500mg', 2.80, FALSE),
    ('Ventoline', 'Salbutamol', 'Comprimé enrobé', '100µg', 6.90, TRUE);

-- Stock
INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption) VALUES
    (1, 145, 50, '2026-12-31'),
    (2, 80, 30, '2026-06-30'),
    (4, 198, 50, '2027-01-31'),
    (4, 2, 10, '2027-02-07'),
    (5, 1, 10, '2027-02-07'),
    (2, 10, 10, '2027-02-08'),
    (3, 13, 10, '2027-02-08'),
    (5, 23, 10, '2027-02-08'),
    (4, 18, 10, '2027-02-08');

-- Commandes
INSERT INTO commande (fournisseur_id, date_commande, date_reception, statut) VALUES
    (1, '2026-01-01 09:00:00', '2026-01-04 14:30:00', 'RECUE'),
    (2, '2026-01-05 11:00:00', '2026-02-07 16:46:46', 'RECUE'),
    (2, '2026-02-07 18:13:13', '2026-02-07 18:13:33', 'RECUE'),
    (2, '2026-02-08 13:10:12', '2026-02-08 13:10:54', 'RECUE'),
    (2, '2026-02-08 14:15:22', '2026-02-08 14:19:13', 'RECUE');

-- Lignes de commande
INSERT INTO ligne_commande (commande_id, medicament_id, quantite, prix_achat) VALUES
    (2, 4, 2, 10.00),
    (3, 5, 4, 5.50),
    (4, 2, 3, 100.00),
    (4, 3, 15, 5.95),
    (4, 5, 5, 4.83),
    (4, 4, 8, 1.96),
    (4, 5, 9, 4.83),
    (5, 4, 8, 1.96),
    (5, 5, 9, 4.83),
    (5, 2, 7, 2.94),
    (5, 4, 2, 1.96);

-- Ventes
INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES
    ('2026-01-05 10:30:00', 7.00, FALSE),
    ('2026-01-05 14:15:00', 17.00, TRUE),
    ('2026-02-07 16:58:56', 2.80, FALSE),
    ('2026-02-07 16:59:25', 17.50, FALSE),
    ('2026-02-07 22:26:30', 13.80, TRUE),
    ('2026-02-08 00:05:14', 2.80, FALSE),
    ('2026-02-08 00:05:23', 6.90, TRUE),
    ('2026-02-08 14:20:00', 8.50, TRUE),
    ('2026-02-08 15:59:15', 8.50, TRUE);

-- Lignes de vente
INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total) VALUES
    (1, 1, 2, 3.50, 7.00),
    (2, 3, 2, 8.50, 17.00),
    (3, 4, 1, 2.80, 2.80),
    (4, 1, 5, 3.50, 17.50),
    (5, 5, 2, 6.90, 13.80),
    (6, 4, 1, 2.80, 2.80),
    (7, 5, 1, 6.90, 6.90),
    (8, 3, 1, 8.50, 8.50),
    (9, 3, 1, 8.50, 8.50);
