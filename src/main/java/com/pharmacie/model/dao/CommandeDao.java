package com.pharmacie.model.dao;

import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;

import com.pharmacie.util.DateFormatConstants;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des commandes.
 */
public class CommandeDao extends AbstractDao<Commande> {

    /**
     * Mappe une ligne du ResultSet vers un objet Commande.
     * @param rs le ResultSet positionné sur la ligne à mapper
     * @return l'objet Commande créé
     * @throws SQLException en cas d'erreur d'accès aux données
     */
    private Commande mapResultSet(ResultSet rs) throws SQLException {
        try {
            SimpleDateFormat formatDateHeure = new SimpleDateFormat(DateFormatConstants.DB_DATE_HEURE);

            Fournisseur fournisseur = new Fournisseur(
                rs.getInt("fourn_id"),
                rs.getString("nom"),
                rs.getString("contact"),
                rs.getString("adresse")
            );

            String dateReceptionStr = rs.getString("date_reception");
            java.util.Date dateReception = null;
            if (dateReceptionStr != null) {
                dateReception = formatDateHeure.parse(dateReceptionStr);
            }

            return new Commande(
                rs.getInt("cmd_id"),
                fournisseur,
                formatDateHeure.parse(rs.getString("date_commande")),
                dateReception,
                rs.getString("statut")
            );
        } catch (java.text.ParseException e) {
            throw new SQLException("Erreur lors du parsing des dates", e);
        }
    }

    @Override
    public boolean create(Commande commande) throws SQLException {
        String sql = "INSERT INTO commande (fournisseur_id, date_commande, date_reception, statut) VALUES (?, ?, ?, ?)";
        PreparedStatement stmt = null;
        Statement stmtId = null;
        ResultSet rsId = null;

        try {
            stmt = connexion.prepareStatement(sql);

            SimpleDateFormat formatDateHeure = new SimpleDateFormat(DateFormatConstants.DB_DATE_HEURE);
            stmt.setInt(1, commande.getFournisseur().getId());
            stmt.setString(2, formatDateHeure.format(commande.getDateCommande()));
            if (commande.getDateReception() != null) {
                stmt.setString(3, formatDateHeure.format(commande.getDateReception()));
            } else {
                stmt.setString(3, null);
            }
            stmt.setString(4, commande.getStatut());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Recuperer l'ID genere avec last_insert_rowid() pour SQLite
            stmtId = connexion.createStatement();
            rsId = stmtId.executeQuery("SELECT last_insert_rowid()");
            if (rsId.next()) {
                commande.setId(rsId.getInt(1));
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
    public Commande findById(Integer id) throws SQLException {
        String sql = "SELECT c.id AS cmd_id, c.fournisseur_id, c.date_commande, c.date_reception, c.statut, " +
                     "f.id AS fourn_id, f.nom, f.contact, f.adresse " +
                     "FROM commande c " +
                     "INNER JOIN fournisseur f ON c.fournisseur_id = f.id " +
                     "WHERE c.id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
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
    public List<Commande> findAll() throws SQLException {
        String sql = "SELECT c.id AS cmd_id, c.fournisseur_id, c.date_commande, c.date_reception, c.statut, " +
                     "f.id AS fourn_id, f.nom, f.contact, f.adresse " +
                     "FROM commande c " +
                     "INNER JOIN fournisseur f ON c.fournisseur_id = f.id " +
                     "ORDER BY c.date_commande DESC";
        List<Commande> commandes = new ArrayList<Commande>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                commandes.add(mapResultSet(rs));
            }
            return commandes;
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
    public boolean update(Commande commande) throws SQLException {
        String sql = "UPDATE commande SET fournisseur_id = ?, date_commande = ?, date_reception = ?, statut = ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);

            SimpleDateFormat formatDateHeure = new SimpleDateFormat(DateFormatConstants.DB_DATE_HEURE);
            stmt.setInt(1, commande.getFournisseur().getId());
            stmt.setString(2, formatDateHeure.format(commande.getDateCommande()));
            if (commande.getDateReception() != null) {
                stmt.setString(3, formatDateHeure.format(commande.getDateReception()));
            } else {
                stmt.setString(3, null);
            }
            stmt.setString(4, commande.getStatut());
            stmt.setInt(5, commande.getId());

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
        String sql = "DELETE FROM commande WHERE id = ?";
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

    @Override
    public String hasRelatedRecords(Integer id) throws SQLException {
        return null;
    }
}
