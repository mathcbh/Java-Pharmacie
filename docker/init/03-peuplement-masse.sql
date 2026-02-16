-- Peuplement massif pour tests de performance
-- Exécuter après 01-schema.sql et 02-data.sql
-- ~10 000 ventes, ~25 000 lignes de vente, ~1 000 commandes, ~3 000 lignes de commande

-- ============================================================
-- 1. Fournisseurs supplémentaires (10)
-- ============================================================
INSERT INTO fournisseur (nom, contact, adresse) VALUES
    ('BioPharm', '01.11.22.33.44', '8 boulevard Pasteur, Marseille'),
    ('MediLab', '01.55.66.77.88', '23 rue Lavoisier, Toulouse'),
    ('SantéPlus', '01.99.88.77.66', '5 place de la République, Bordeaux'),
    ('PharmaGros', '01.44.33.22.11', '17 avenue Foch, Strasbourg'),
    ('EuroMedic', '01.22.44.66.88', '31 rue Pasteur, Nantes'),
    ('AlphaPharm', '01.33.55.77.99', '42 boulevard Victor Hugo, Nice'),
    ('OmegaSanté', '01.66.55.44.33', '9 rue de la Paix, Montpellier'),
    ('NovaPharma', '01.77.88.99.00', '15 avenue de la Gare, Rennes'),
    ('VitalMed', '01.88.77.66.55', '28 place Bellecour, Lyon'),
    ('PharmaDirect', '01.00.11.22.33', '3 rue du Commerce, Lille');

-- ============================================================
-- 2. Médicaments supplémentaires (45)
-- ============================================================
INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) VALUES
    ('Efferalgan', 'Paracétamol', 'Comprimé effervescent', '500mg', 2.90, FALSE),
    ('Dafalgan', 'Paracétamol', 'Gélule', '1000mg', 3.20, FALSE),
    ('Advil', 'Ibuprofène', 'Comprimé', '200mg', 3.80, FALSE),
    ('Nurofen', 'Ibuprofène', 'Comprimé', '400mg', 4.50, FALSE),
    ('Spasfon', 'Phloroglucinol', 'Comprimé', '80mg', 3.10, FALSE),
    ('Smecta', 'Diosmectite', 'Poudre', '3g', 4.80, FALSE),
    ('Imodium', 'Lopéramide', 'Gélule', '2mg', 5.20, FALSE),
    ('Gaviscon', 'Alginate de sodium', 'Suspension buvable', '500mg', 6.30, FALSE),
    ('Maalox', 'Hydroxyde aluminium', 'Comprimé', '400mg', 4.10, FALSE),
    ('Toplexil', 'Oxomémazine', 'Sirop', '0.33mg/ml', 3.90, TRUE),
    ('Humex Toux Sèche', 'Dextrométhorphane', 'Sirop', '15mg/5ml', 5.60, FALSE),
    ('Fervex', 'Paracétamol', 'Poudre', '500mg', 4.70, FALSE),
    ('Actifed', 'Pseudoéphédrine', 'Comprimé', '60mg', 5.10, FALSE),
    ('Rhinadvil', 'Ibuprofène', 'Comprimé', '200mg', 4.90, FALSE),
    ('Lysopaïne', 'Lysozyme', 'Comprimé', '20mg', 3.50, FALSE),
    ('Strepsils', 'Amylmétacrésol', 'Pastille', '0.6mg', 4.20, FALSE),
    ('Drill', 'Chlorhexidine', 'Pastille', '3mg', 4.60, FALSE),
    ('Voltarène', 'Diclofénac', 'Gel', '1%', 7.80, FALSE),
    ('Flector', 'Diclofénac', 'Patch', '140mg', 8.50, TRUE),
    ('Ketoprofène', 'Kétoprofène', 'Gel', '2.5%', 6.90, FALSE),
    ('Augmentin', 'Amoxicilline/Acide clavulanique', 'Comprimé', '1g', 9.80, TRUE),
    ('Clamoxyl', 'Amoxicilline', 'Gélule', '500mg', 7.50, TRUE),
    ('Orelox', 'Céfpodoxime', 'Comprimé', '100mg', 10.20, TRUE),
    ('Zithromax', 'Azithromycine', 'Comprimé', '250mg', 11.50, TRUE),
    ('Ciflox', 'Ciprofloxacine', 'Comprimé', '500mg', 8.90, TRUE),
    ('Aerius', 'Desloratadine', 'Comprimé', '5mg', 6.10, TRUE),
    ('Zyrtec', 'Cétirizine', 'Comprimé', '10mg', 5.50, FALSE),
    ('Xyzall', 'Lévocétirizine', 'Comprimé', '5mg', 6.80, FALSE),
    ('Inexium', 'Esoméprazole', 'Gélule', '20mg', 9.30, TRUE),
    ('Oméprazole', 'Oméprazole', 'Gélule', '20mg', 4.50, TRUE),
    ('Lévothyrox', 'Lévothyroxine', 'Comprimé', '100µg', 3.20, TRUE),
    ('Kardégic', 'Acide acétylsalicylique', 'Poudre', '75mg', 2.10, TRUE),
    ('Crestor', 'Rosuvastatine', 'Comprimé', '10mg', 12.50, TRUE),
    ('Tahor', 'Atorvastatine', 'Comprimé', '20mg', 11.80, TRUE),
    ('Ramipril', 'Ramipril', 'Comprimé', '5mg', 4.30, TRUE),
    ('Amlodipine', 'Amlodipine', 'Comprimé', '5mg', 3.90, TRUE),
    ('Metformine', 'Metformine', 'Comprimé', '1000mg', 3.60, TRUE),
    ('Lantus', 'Insuline glargine', 'Injection', '100U/ml', 35.50, TRUE),
    ('Doliprane Enfant', 'Paracétamol', 'Sirop', '2.4%', 2.50, FALSE),
    ('Advil Enfant', 'Ibuprofène', 'Suspension buvable', '20mg/ml', 3.40, FALSE),
    ('Pivalone', 'Tixocortol', 'Spray nasal', '1%', 4.80, TRUE),
    ('Nasonex', 'Mométasone', 'Spray nasal', '50µg', 7.20, TRUE),
    ('Seretide', 'Fluticasone/Salmétérol', 'Inhalateur', '250/25µg', 28.90, TRUE),
    ('Becotide', 'Béclométasone', 'Inhalateur', '250µg', 8.50, TRUE),
    ('Emla', 'Lidocaïne/Prilocaïne', 'Crème', '5%', 9.10, TRUE);

-- ============================================================
-- 3. Stock pour tous les médicaments (2-4 lots chacun)
-- ============================================================
INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption)
SELECT
    m.id,
    30 + (random() * 200)::int,
    10 + (random() * 40)::int,
    CURRENT_DATE + ((180 + (random() * 540)::int) || ' days')::interval
FROM medicament m
CROSS JOIN generate_series(1, 2) AS lot
WHERE m.id > 5;

-- Lots supplémentaires pour les 5 médicaments originaux
INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption)
SELECT
    m.id,
    50 + (random() * 150)::int,
    20 + (random() * 30)::int,
    CURRENT_DATE + ((90 + (random() * 365)::int) || ' days')::interval
FROM medicament m
CROSS JOIN generate_series(1, 2) AS lot
WHERE m.id <= 5;

-- Quelques lots proches de la péremption (alertes)
INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption)
SELECT
    m.id,
    5 + (random() * 15)::int,
    30,
    CURRENT_DATE + ((7 + (random() * 60)::int) || ' days')::interval
FROM medicament m
WHERE m.id IN (6, 12, 18, 25, 35, 42);

-- ============================================================
-- 4. Ventes : ~10 000 sur les 12 derniers mois
-- ============================================================
INSERT INTO vente (date_heure, montant_total, sur_ordonnance)
SELECT
    (CURRENT_DATE - ((random() * 365)::int || ' days')::interval)
        + ((8 + (random() * 12)::int) || ' hours')::interval
        + ((random() * 59)::int || ' minutes')::interval,
    0.0,
    (random() < 0.35)
FROM generate_series(1, 10000);

-- ============================================================
-- 5. Lignes de vente : 2-3 par vente (~25 000)
-- ============================================================

-- Médicaments disponibles (on stocke le max id)
DO $$
DECLARE
    max_med_id int;
    max_vente_id int;
BEGIN
    SELECT MAX(id) INTO max_med_id FROM medicament;
    SELECT MAX(id) INTO max_vente_id FROM vente;

    -- Ligne 1 pour chaque vente (10 000 lignes)
    INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total)
    SELECT
        v.id,
        1 + (random() * (max_med_id - 1))::int,
        1 + (random() * 4)::int,
        0.0,
        0.0
    FROM vente v
    WHERE v.id > 2;

    -- Ligne 2 pour ~80% des ventes (8 000 lignes)
    INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total)
    SELECT
        v.id,
        1 + (random() * (max_med_id - 1))::int,
        1 + (random() * 3)::int,
        0.0,
        0.0
    FROM vente v
    WHERE v.id > 2 AND random() < 0.8;

    -- Ligne 3 pour ~40% des ventes (4 000 lignes)
    INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total)
    SELECT
        v.id,
        1 + (random() * (max_med_id - 1))::int,
        1 + (random() * 2)::int,
        0.0,
        0.0
    FROM vente v
    WHERE v.id > 2 AND random() < 0.4;
END $$;

-- Mettre à jour prix_unitaire depuis le médicament
UPDATE ligne_vente lv
SET prix_unitaire = m.prix_public
FROM medicament m
WHERE lv.medicament_id = m.id AND lv.prix_unitaire = 0.0;

-- Calculer sous_total
UPDATE ligne_vente
SET sous_total = quantite * prix_unitaire
WHERE sous_total = 0.0;

-- Mettre à jour montant_total des ventes
UPDATE vente v
SET montant_total = sub.total
FROM (
    SELECT vente_id, SUM(sous_total) AS total
    FROM ligne_vente
    GROUP BY vente_id
) sub
WHERE v.id = sub.vente_id AND v.montant_total = 0.0;

-- ============================================================
-- 6. Commandes : ~1 000 sur les 12 derniers mois
-- ============================================================

-- Nombre de fournisseurs
DO $$
DECLARE
    max_fourn_id int;
    max_med_id int;
BEGIN
    SELECT MAX(id) INTO max_fourn_id FROM fournisseur;
    SELECT MAX(id) INTO max_med_id FROM medicament;

    -- Commandes (1 000)
    INSERT INTO commande (fournisseur_id, date_commande, date_reception, statut)
    SELECT
        1 + (random() * (max_fourn_id - 1))::int,
        (CURRENT_DATE - ((random() * 365)::int || ' days')::interval)
            + ((9 + (random() * 8)::int) || ' hours')::interval,
        NULL,
        'EN_COURS'
    FROM generate_series(1, 1000);

    -- ~70% reçues (avec date de réception 1-10 jours après commande)
    UPDATE commande
    SET
        statut = 'RECUE',
        date_reception = date_commande + ((1 + (random() * 9)::int) || ' days')::interval
    WHERE id > 2 AND random() < 0.7;

    -- ~10% annulées
    UPDATE commande
    SET statut = 'ANNULEE'
    WHERE id > 2 AND statut = 'EN_COURS' AND random() < 0.33;

    -- Lignes de commande : 2-4 par commande (~3 000)
    -- Ligne 1
    INSERT INTO ligne_commande (commande_id, medicament_id, quantite, prix_achat)
    SELECT
        c.id,
        1 + (random() * (max_med_id - 1))::int,
        10 + (random() * 90)::int,
        1.0 + (random() * 20)::numeric(10,2)
    FROM commande c
    WHERE c.id > 2;

    -- Ligne 2 (~90%)
    INSERT INTO ligne_commande (commande_id, medicament_id, quantite, prix_achat)
    SELECT
        c.id,
        1 + (random() * (max_med_id - 1))::int,
        10 + (random() * 60)::int,
        1.0 + (random() * 15)::numeric(10,2)
    FROM commande c
    WHERE c.id > 2 AND random() < 0.9;

    -- Ligne 3 (~50%)
    INSERT INTO ligne_commande (commande_id, medicament_id, quantite, prix_achat)
    SELECT
        c.id,
        1 + (random() * (max_med_id - 1))::int,
        5 + (random() * 40)::int,
        1.0 + (random() * 12)::numeric(10,2)
    FROM commande c
    WHERE c.id > 2 AND random() < 0.5;
END $$;

-- ============================================================
-- Résumé
-- ============================================================
DO $$
DECLARE
    nb_med int; nb_stock int; nb_ventes int; nb_lv int; nb_cmd int; nb_lc int; nb_fourn int;
BEGIN
    SELECT COUNT(*) INTO nb_med FROM medicament;
    SELECT COUNT(*) INTO nb_stock FROM stock;
    SELECT COUNT(*) INTO nb_ventes FROM vente;
    SELECT COUNT(*) INTO nb_lv FROM ligne_vente;
    SELECT COUNT(*) INTO nb_cmd FROM commande;
    SELECT COUNT(*) INTO nb_lc FROM ligne_commande;
    SELECT COUNT(*) INTO nb_fourn FROM fournisseur;
    RAISE NOTICE '=== Peuplement terminé ===';
    RAISE NOTICE 'Fournisseurs : %', nb_fourn;
    RAISE NOTICE 'Médicaments  : %', nb_med;
    RAISE NOTICE 'Stocks       : %', nb_stock;
    RAISE NOTICE 'Ventes       : %', nb_ventes;
    RAISE NOTICE 'Lignes vente : %', nb_lv;
    RAISE NOTICE 'Commandes    : %', nb_cmd;
    RAISE NOTICE 'Lignes cmd   : %', nb_lc;
END $$;
