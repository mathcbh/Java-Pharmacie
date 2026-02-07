package com.pharmacie.model.dao;

import com.pharmacie.model.Fournisseur;
import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des fournisseurs.
 */
public class FournisseurDao implements IDao<Fournisseur> {

    private Connection connexion;

    public FournisseurDao() {
        this.connexion = DatabaseConnection.getInstance().getConnexion();
    }

    @Override
    public boolean create(Fournisseur fournisseur) throws SQLException {
        String sql = "INSERT INTO fournisseur (nom, contact, adresse) VALUES (?, ?, ?)";
        PreparedStatement stmt = null;
        Statement stmtId = null;
        ResultSet rsId = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setString(1, fournisseur.getNom());
            stmt.setString(2, fournisseur.getContact());
            stmt.setString(3, fournisseur.getAdresse());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Recuperer l'ID genere avec last_insert_rowid() pour SQLite
            stmtId = connexion.createStatement();
            rsId = stmtId.executeQuery("SELECT last_insert_rowid()");
            if (rsId.next()) {
                fournisseur.setId(rsId.getInt(1));
            }

            return true;
        } finally {
            if (rsId != null) {
                rsId.close();
            }
            if (stmtId != null) {
                stmtId.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    @Override
    public Fournisseur findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM fournisseur WHERE id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return ResultSetAdapter.toFournisseur(rs);
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    @Override
    public List<Fournisseur> findAll() throws SQLException {
        String sql = "SELECT * FROM fournisseur ORDER BY nom";
        List<Fournisseur> fournisseurs = new ArrayList<Fournisseur>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                fournisseurs.add(ResultSetAdapter.toFournisseur(rs));
            }
            return fournisseurs;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    @Override
    public boolean update(Fournisseur fournisseur) throws SQLException {
        String sql = "UPDATE fournisseur SET nom = ?, contact = ?, adresse = ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setString(1, fournisseur.getNom());
            stmt.setString(2, fournisseur.getContact());
            stmt.setString(3, fournisseur.getAdresse());
            stmt.setInt(4, fournisseur.getId());

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM fournisseur WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, id);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    /**
     * Verifie si un fournisseur a des commandes liees.
     *
     * @param id l'identifiant du fournisseur
     * @return un message decrivant les liens ou null si aucun lien
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public String hasRelatedRecords(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) as cnt FROM commande WHERE fournisseur_id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next() && rs.getInt("cnt") > 0) {
                return rs.getInt("cnt") + " commande(s) liée(s)";
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }
}
