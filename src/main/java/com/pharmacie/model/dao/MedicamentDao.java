package com.pharmacie.model.dao;

import com.pharmacie.model.Medicament;
import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des médicaments.
 */
public class MedicamentDao implements IDao<Medicament> {

    private Connection connexion;

    public MedicamentDao() {
        this.connexion = DatabaseConnection.getInstance().getConnexion();
    }

    @Override
    public boolean create(Medicament medicament) throws SQLException {
        String sql = "INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = null;
        Statement stmtId = null;
        ResultSet rsId = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setString(1, medicament.getNomCommercial());
            stmt.setString(2, medicament.getPrincipeActif());
            stmt.setString(3, medicament.getFormeGalenique());
            stmt.setString(4, medicament.getDosage());
            stmt.setDouble(5, medicament.getPrixPublic());
            stmt.setInt(6, medicament.isNecessiteOrdonnance() ? 1 : 0);

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Recuperer l'ID genere avec last_insert_rowid() pour SQLite
            stmtId = connexion.createStatement();
            rsId = stmtId.executeQuery("SELECT last_insert_rowid()");
            if (rsId.next()) {
                medicament.setId(rsId.getInt(1));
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
    public Medicament findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM medicament WHERE id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return ResultSetAdapter.toMedicament(rs);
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
    public List<Medicament> findAll() throws SQLException {
        String sql = "SELECT * FROM medicament ORDER BY nom_commercial";
        List<Medicament> medicaments = new ArrayList<Medicament>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                medicaments.add(ResultSetAdapter.toMedicament(rs));
            }
            return medicaments;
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
    public boolean update(Medicament medicament) throws SQLException {
        String sql = "UPDATE medicament SET nom_commercial = ?, principe_actif = ?, forme_galenique = ?, dosage = ?, prix_public = ?, necessite_ordonnance = ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setString(1, medicament.getNomCommercial());
            stmt.setString(2, medicament.getPrincipeActif());
            stmt.setString(3, medicament.getFormeGalenique());
            stmt.setString(4, medicament.getDosage());
            stmt.setDouble(5, medicament.getPrixPublic());
            stmt.setInt(6, medicament.isNecessiteOrdonnance() ? 1 : 0);
            stmt.setInt(7, medicament.getId());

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
        String sql = "DELETE FROM medicament WHERE id = ?";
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
     * Verifie si un medicament a des enregistrements lies (stock, ventes, commandes).
     *
     * @param id l'identifiant du medicament
     * @return un message decrivant les liens ou null si aucun lien
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public String hasRelatedRecords(Integer id) throws SQLException {
        StringBuilder liens = new StringBuilder();

        // Check stock
        String sqlStock = "SELECT COUNT(*) as cnt FROM stock WHERE medicament_id = ?";
        PreparedStatement stmtStock = null;
        ResultSet rsStock = null;
        try {
            stmtStock = connexion.prepareStatement(sqlStock);
            stmtStock.setInt(1, id);
            rsStock = stmtStock.executeQuery();
            if (rsStock.next() && rsStock.getInt("cnt") > 0) {
                liens.append("- ").append(rsStock.getInt("cnt")).append(" entrée(s) de stock\n");
            }
        } finally {
            if (rsStock != null) rsStock.close();
            if (stmtStock != null) stmtStock.close();
        }

        // Check ligne_vente
        String sqlVentes = "SELECT COUNT(*) as cnt FROM ligne_vente WHERE medicament_id = ?";
        PreparedStatement stmtVentes = null;
        ResultSet rsVentes = null;
        try {
            stmtVentes = connexion.prepareStatement(sqlVentes);
            stmtVentes.setInt(1, id);
            rsVentes = stmtVentes.executeQuery();
            if (rsVentes.next() && rsVentes.getInt("cnt") > 0) {
                liens.append("- ").append(rsVentes.getInt("cnt")).append(" ligne(s) de vente\n");
            }
        } finally {
            if (rsVentes != null) rsVentes.close();
            if (stmtVentes != null) stmtVentes.close();
        }

        // Check ligne_commande
        String sqlCommandes = "SELECT COUNT(*) as cnt FROM ligne_commande WHERE medicament_id = ?";
        PreparedStatement stmtCommandes = null;
        ResultSet rsCommandes = null;
        try {
            stmtCommandes = connexion.prepareStatement(sqlCommandes);
            stmtCommandes.setInt(1, id);
            rsCommandes = stmtCommandes.executeQuery();
            if (rsCommandes.next() && rsCommandes.getInt("cnt") > 0) {
                liens.append("- ").append(rsCommandes.getInt("cnt")).append(" ligne(s) de commande\n");
            }
        } finally {
            if (rsCommandes != null) rsCommandes.close();
            if (stmtCommandes != null) stmtCommandes.close();
        }

        return liens.length() > 0 ? liens.toString() : null;
    }
}
