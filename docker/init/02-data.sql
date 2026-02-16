-- Données initiales pour SGPA (PostgreSQL)

-- Utilisateurs (mots de passe hachés avec BCrypt)
-- admin / admin123, preparateur / prep123
INSERT INTO utilisateur (login, password_hash, nom, prenom, role) VALUES
    ('admin', '$2a$10$6yQLHczidFXJJXiIHMlthumEkELnNg2yuVtX16zmFQA0xizgI3I06', 'Dupont', 'Jean', 'PHARMACIEN'),
    ('preparateur', '$2a$10$donyuJEFZTvtABS3cr4YHeJPeeLaIO/7X4lmqn/KZGmNZxs67TEbi', 'Martin', 'Marie', 'PREPARATEUR');

-- Fournisseurs
INSERT INTO fournisseur (nom, contact, adresse) VALUES
    ('Pharmafrance', '01.23.45.67.89', '12 rue de la Santé, Paris'),
    ('MediSupply', '01.98.76.54.32', '45 avenue des Sciences, Lyon');

-- Médicaments
INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) VALUES
    ('Doliprane', 'Paracétamol', 'Comprimé', '1000mg', 3.50, FALSE),
    ('Ibuprofène 400', 'Ibuprofène', 'Comprimé', '400mg', 4.20, FALSE),
    ('Amoxicilline', 'Amoxicilline', 'Gélule', '500mg', 8.50, TRUE),
    ('Aspirine', 'Acide acétylsalicylique', 'Comprimé', '500mg', 2.80, FALSE),
    ('Ventoline', 'Salbutamol', 'Spray', '100µg', 6.90, TRUE);

-- Stocks
INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption) VALUES
    (1, 150, 50, '2026-12-31'),
    (2, 80, 30, '2026-06-30'),
    (3, 25, 40, '2025-03-15'),
    (4, 200, 50, '2027-01-31'),
    (5, 15, 20, '2025-02-28');

-- Ventes
INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES
    ('2026-01-05 10:30:00', 7.00, FALSE),
    ('2026-01-05 14:15:00', 17.00, TRUE);

-- Lignes de vente
INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total) VALUES
    (1, 1, 2, 3.50, 7.00),
    (2, 3, 2, 8.50, 17.00);

-- Commandes
INSERT INTO commande (fournisseur_id, date_commande, date_reception, statut) VALUES
    (1, '2026-01-01 09:00:00', '2026-01-04 14:30:00', 'RECUE'),
    (2, '2026-01-05 11:00:00', NULL, 'EN_COURS');
