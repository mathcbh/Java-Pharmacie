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
public class FournisseurDao extends AbstractDao<Fournisseur> {

    @Override
    public boolean creer(Fournisseur fournisseur) throws SQLException {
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
    public Fournisseur trouverParId(Integer id) throws SQLException {
        String sql = "SELECT * FROM fournisseur WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return ResultSetMapper.versFournisseur(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Fournisseur> listerTous() throws SQLException {
        String sql = "SELECT * FROM fournisseur ORDER BY nom";
        List<Fournisseur> fournisseurs = new ArrayList<Fournisseur>();

        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                fournisseurs.add(ResultSetMapper.versFournisseur(rs));
            }
            return fournisseurs;
        }
    }

    @Override
    public boolean modifier(Fournisseur fournisseur) throws SQLException {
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
    public boolean supprimer(Integer id) throws SQLException {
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
    public String aEnregistrementsLies(Integer id) throws SQLException {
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
