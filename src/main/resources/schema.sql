-- Schema SQLite pour SGPA
-- Système de Gestion Pharmacie Avancé

-- Table Utilisateur (Pharmacien et Préparateur)
CREATE TABLE IF NOT EXISTS utilisateur (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    login TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    role TEXT NOT NULL CHECK(role IN ('PHARMACIEN', 'PREPARATEUR'))
);

-- Table Médicament
CREATE TABLE IF NOT EXISTS medicament (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom_commercial TEXT NOT NULL,
    principe_actif TEXT NOT NULL,
    forme_galenique TEXT NOT NULL,
    dosage TEXT NOT NULL,
    prix_public REAL NOT NULL CHECK(prix_public >= 0),
    necessite_ordonnance INTEGER NOT NULL DEFAULT 0 CHECK(necessite_ordonnance IN (0, 1))
);

-- Table Stock (avec date de péremption par lot)
CREATE TABLE IF NOT EXISTS stock (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    medicament_id INTEGER NOT NULL,
    quantite INTEGER NOT NULL DEFAULT 0 CHECK(quantite >= 0),
    seuil_minimum INTEGER NOT NULL DEFAULT 10 CHECK(seuil_minimum >= 0),
    date_peremption TEXT NOT NULL, -- Format: YYYY-MM-DD
    FOREIGN KEY (medicament_id) REFERENCES medicament(id) ON DELETE CASCADE
);

-- Table Fournisseur
CREATE TABLE IF NOT EXISTS fournisseur (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom TEXT NOT NULL,
    contact TEXT NOT NULL,
    adresse TEXT NOT NULL
);

-- Table Commande
CREATE TABLE IF NOT EXISTS commande (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    fournisseur_id INTEGER NOT NULL,
    date_commande TEXT NOT NULL, -- Format: YYYY-MM-DD HH:MM:SS
    date_reception TEXT, -- Format: YYYY-MM-DD HH:MM:SS (NULL si pas encore reçue)
    statut TEXT NOT NULL CHECK(statut IN ('EN_COURS', 'RECUE', 'ANNULEE')) DEFAULT 'EN_COURS',
    FOREIGN KEY (fournisseur_id) REFERENCES fournisseur(id) ON DELETE RESTRICT
);

-- Table LigneCommande
CREATE TABLE IF NOT EXISTS ligne_commande (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    commande_id INTEGER NOT NULL,
    medicament_id INTEGER NOT NULL,
    quantite INTEGER NOT NULL CHECK(quantite > 0),
    prix_achat REAL NOT NULL CHECK(prix_achat >= 0),
    FOREIGN KEY (commande_id) REFERENCES commande(id) ON DELETE CASCADE,
    FOREIGN KEY (medicament_id) REFERENCES medicament(id) ON DELETE RESTRICT
);

-- Table Vente
CREATE TABLE IF NOT EXISTS vente (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    date_heure TEXT NOT NULL, -- Format: YYYY-MM-DD HH:MM:SS
    montant_total REAL NOT NULL CHECK(montant_total >= 0),
    sur_ordonnance INTEGER NOT NULL DEFAULT 0 CHECK(sur_ordonnance IN (0, 1))
);

-- Table LigneVente
CREATE TABLE IF NOT EXISTS ligne_vente (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    vente_id INTEGER NOT NULL,
    medicament_id INTEGER NOT NULL,
    quantite INTEGER NOT NULL CHECK(quantite > 0),
    prix_unitaire REAL NOT NULL CHECK(prix_unitaire >= 0),
    sous_total REAL NOT NULL CHECK(sous_total >= 0),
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
