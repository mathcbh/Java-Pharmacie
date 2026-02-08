package com.pharmacie.model.dao;

import com.pharmacie.model.Fournisseur;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des fournisseurs.
 */
public class FournisseurDao extends AbstractDao<Fournisseur> implements IVerifiableDependances {

    @Override
    public boolean create(Fournisseur fournisseur) throws SQLException {
        String sql = "INSERT INTO fournisseur (nom, contact, adresse) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, fournisseur.getNom());
            stmt.setString(2, fournisseur.getContact());
            stmt.setString(3, fournisseur.getAdresse());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Récupérer l'ID généré avec last_insert_rowid() pour SQLite
            try (Statement stmtId = connexion.createStatement();
                 ResultSet rsId = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rsId.next()) {
                    fournisseur.setId(rsId.getInt(1));
                }
            }

            return true;
        }
    }

    @Override
    public Fournisseur findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM fournisseur WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return ResultSetAdapter.toFournisseur(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Fournisseur> findAll() throws SQLException {
        String sql = "SELECT * FROM fournisseur ORDER BY nom";
        List<Fournisseur> fournisseurs = new ArrayList<Fournisseur>();

        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                fournisseurs.add(ResultSetAdapter.toFournisseur(rs));
            }
            return fournisseurs;
        }
    }

    @Override
    public boolean update(Fournisseur fournisseur) throws SQLException {
        String sql = "UPDATE fournisseur SET nom = ?, contact = ?, adresse = ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, fournisseur.getNom());
            stmt.setString(2, fournisseur.getContact());
            stmt.setString(3, fournisseur.getAdresse());
            stmt.setInt(4, fournisseur.getId());

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM fournisseur WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    /**
     * Vérifie si un fournisseur a des commandes liées.
     *
     * @param id l'identifiant du fournisseur
     * @return un message décrivant les liens ou null si aucun lien
     * @throws SQLException en cas d'erreur d'accès aux données
     */
    @Override
    public String hasRelatedRecords(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) as cnt FROM commande WHERE fournisseur_id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt("cnt") > 0) {
                    return rs.getInt("cnt") + " commande(s) liée(s)";
                }
                return null;
            }
        }
    }
}
