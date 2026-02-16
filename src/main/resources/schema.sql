-- Schema PostgreSQL pour Dauphine Pharmacie

-- Table Utilisateur (Pharmacien et Préparateur)
CREATE TABLE IF NOT EXISTS utilisateur (
    id SERIAL PRIMARY KEY,
    login VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK(role IN ('PHARMACIEN', 'PREPARATEUR'))
);

-- Table Médicament
CREATE TABLE IF NOT EXISTS medicament (
    id SERIAL PRIMARY KEY,
    nom_commercial VARCHAR(255) NOT NULL,
    principe_actif VARCHAR(255) NOT NULL,
    forme_galenique VARCHAR(255) NOT NULL,
    dosage VARCHAR(255) NOT NULL,
    prix_public DOUBLE PRECISION NOT NULL CHECK(prix_public >= 0),
    necessite_ordonnance BOOLEAN NOT NULL DEFAULT FALSE
);

-- Table Stock (avec date de péremption par lot)
CREATE TABLE IF NOT EXISTS stock (
    id SERIAL PRIMARY KEY,
    medicament_id INTEGER NOT NULL,
    quantite INTEGER NOT NULL DEFAULT 0 CHECK(quantite >= 0),
    seuil_minimum INTEGER NOT NULL DEFAULT 10 CHECK(seuil_minimum >= 0),
    date_peremption DATE NOT NULL,
    FOREIGN KEY (medicament_id) REFERENCES medicament(id) ON DELETE CASCADE
);

-- Table Fournisseur
CREATE TABLE IF NOT EXISTS fournisseur (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    contact VARCHAR(255) NOT NULL,
    adresse VARCHAR(255) NOT NULL
);

-- Table Commande
CREATE TABLE IF NOT EXISTS commande (
    id SERIAL PRIMARY KEY,
    fournisseur_id INTEGER NOT NULL,
    date_commande TIMESTAMP NOT NULL,
    date_reception TIMESTAMP,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_COURS' CHECK(statut IN ('EN_COURS', 'RECUE', 'ANNULEE')),
    FOREIGN KEY (fournisseur_id) REFERENCES fournisseur(id) ON DELETE RESTRICT
);

-- Table LigneCommande
CREATE TABLE IF NOT EXISTS ligne_commande (
    id SERIAL PRIMARY KEY,
    commande_id INTEGER NOT NULL,
    medicament_id INTEGER NOT NULL,
    quantite INTEGER NOT NULL CHECK(quantite > 0),
    prix_achat DOUBLE PRECISION NOT NULL CHECK(prix_achat >= 0),
    FOREIGN KEY (commande_id) REFERENCES commande(id) ON DELETE CASCADE,
    FOREIGN KEY (medicament_id) REFERENCES medicament(id) ON DELETE RESTRICT
);

-- Table Vente
CREATE TABLE IF NOT EXISTS vente (
    id SERIAL PRIMARY KEY,
    date_heure TIMESTAMP NOT NULL,
    montant_total DOUBLE PRECISION NOT NULL CHECK(montant_total >= 0),
    sur_ordonnance BOOLEAN NOT NULL DEFAULT FALSE
);

-- Table LigneVente
CREATE TABLE IF NOT EXISTS ligne_vente (
    id SERIAL PRIMARY KEY,
    vente_id INTEGER NOT NULL,
    medicament_id INTEGER NOT NULL,
    quantite INTEGER NOT NULL CHECK(quantite > 0),
    prix_unitaire DOUBLE PRECISION NOT NULL CHECK(prix_unitaire >= 0),
    sous_total DOUBLE PRECISION NOT NULL CHECK(sous_total >= 0),
    FOREIGN KEY (vente_id) REFERENCES vente(id) ON DELETE CASCADE,
    FOREIGN KEY (medicament_id) REFERENCES medicament(id) ON DELETE RESTRICT
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_stock_medicament ON stock(medicament_id);
CREATE INDEX IF NOT EXISTS idx_stock_peremption ON stock(date_peremption);
CREATE INDEX IF NOT EXISTS idx_vente_date ON vente(date_heure);
CREATE INDEX IF NOT EXISTS idx_commande_fournisseur ON commande(fournisseur_id);
CREATE INDEX IF NOT EXISTS idx_commande_date ON commande(date_commande);

-- Index pour optimiser les requêtes de rapports
CREATE INDEX IF NOT EXISTS idx_ligne_vente_vente ON ligne_vente(vente_id);
CREATE INDEX IF NOT EXISTS idx_ligne_vente_medicament ON ligne_vente(medicament_id);
CREATE INDEX IF NOT EXISTS idx_medicament_forme ON medicament(forme_galenique);
