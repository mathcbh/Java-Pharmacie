package com.pharmacie.model.dao;

import com.pharmacie.model.Vente;
import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des ventes.
 */
public class VenteDao implements IDao<Vente> {

    private Connection connexion;

    public VenteDao() {
        this.connexion = DatabaseConnection.getInstance().getConnexion();
    }

    @Override
    public boolean create(Vente vente) throws SQLException {
        String sql = "INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES (?, ?, ?)";
        PreparedStatement stmt = null;
        Statement stmtId = null;
        ResultSet rsId = null;

        try {
            SimpleDateFormat formatDateHeure = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            stmt = connexion.prepareStatement(sql);

            stmt.setString(1, formatDateHeure.format(vente.getDateHeure()));
            stmt.setDouble(2, vente.getMontantTotal());
            stmt.setInt(3, vente.isSurOrdonnance() ? 1 : 0);

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Recuperer l'ID genere avec last_insert_rowid() pour SQLite
            stmtId = connexion.createStatement();
            rsId = stmtId.executeQuery("SELECT last_insert_rowid()");
            if (rsId.next()) {
                vente.setId(rsId.getInt(1));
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
    public Vente findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM vente WHERE id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return ResultSetAdapter.toVente(rs);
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
    public List<Vente> findAll() throws SQLException {
        String sql = "SELECT * FROM vente ORDER BY date_heure DESC";
        List<Vente> ventes = new ArrayList<Vente>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                ventes.add(ResultSetAdapter.toVente(rs));
            }
            return ventes;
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
    public boolean update(Vente vente) throws SQLException {
        String sql = "UPDATE vente SET date_heure = ?, montant_total = ?, sur_ordonnance = ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            SimpleDateFormat formatDateHeure = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            stmt = connexion.prepareStatement(sql);

            stmt.setString(1, formatDateHeure.format(vente.getDateHeure()));
            stmt.setDouble(2, vente.getMontantTotal());
            stmt.setInt(3, vente.isSurOrdonnance() ? 1 : 0);
            stmt.setInt(4, vente.getId());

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
        String sql = "DELETE FROM vente WHERE id = ?";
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
}
