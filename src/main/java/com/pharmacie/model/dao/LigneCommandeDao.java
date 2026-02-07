package com.pharmacie.model.dao;

import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des lignes de commande.
 */
public class LigneCommandeDao implements IDao<LigneCommande> {

    private Connection connexion;
    private static final String FORMAT_DATE_HEURE_PATTERN = "yyyy-MM-dd HH:mm:ss";

    public LigneCommandeDao() {
        this.connexion = DatabaseConnection.getInstance().getConnexion();
    }

    /**
     * Mappe une ligne du ResultSet vers un objet LigneCommande.
     *
     * @param rs le ResultSet positionne sur la ligne a mapper
     * @return l'objet LigneCommande cree a partir des donnees du ResultSet
     * @throws SQLException erreur lors de la lecture des donnees
     */
    private LigneCommande mapResultSet(ResultSet rs) throws SQLException {
        try {
            SimpleDateFormat formatDateHeure = new SimpleDateFormat(FORMAT_DATE_HEURE_PATTERN);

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

            Commande commande = new Commande(
                rs.getInt("cmd_id"),
                fournisseur,
                formatDateHeure.parse(rs.getString("date_commande")),
                dateReception,
                rs.getString("statut")
            );

            Medicament medicament = new Medicament(
                rs.getInt("med_id"),
                rs.getString("nom_commercial"),
                rs.getString("principe_actif"),
                rs.getString("forme_galenique"),
                rs.getString("dosage"),
                rs.getDouble("prix_public"),
                rs.getInt("necessite_ordonnance") == 1
            );

            return new LigneCommande(
                rs.getInt("lc_id"),
                commande,
                medicament,
                rs.getInt("quantite"),
                rs.getDouble("prix_achat")
            );
        } catch (ParseException e) {
            throw new SQLException("Erreur lors du parsing des dates", e);
        }
    }

    @Override
    public boolean create(LigneCommande ligneCommande) throws SQLException {
        String sql = "INSERT INTO ligne_commande (commande_id, medicament_id, quantite, prix_achat) VALUES (?, ?, ?, ?)";
        PreparedStatement stmt = null;
        Statement stmtId = null;
        ResultSet rsId = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setInt(1, ligneCommande.getCommande().getId());
            stmt.setInt(2, ligneCommande.getMedicament().getId());
            stmt.setInt(3, ligneCommande.getQuantite());
            stmt.setDouble(4, ligneCommande.getPrixAchat());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Recuperer l'ID genere avec last_insert_rowid() pour SQLite
            stmtId = connexion.createStatement();
            rsId = stmtId.executeQuery("SELECT last_insert_rowid()");
            if (rsId.next()) {
                ligneCommande.setId(rsId.getInt(1));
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
    public LigneCommande findById(Integer id) throws SQLException {
        String sql = "SELECT lc.id AS lc_id, lc.commande_id, lc.medicament_id, lc.quantite, lc.prix_achat, " +
                     "c.id AS cmd_id, c.fournisseur_id, c.date_commande, c.date_reception, c.statut, " +
                     "f.id AS fourn_id, f.nom, f.contact, f.adresse, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM ligne_commande lc " +
                     "INNER JOIN commande c ON lc.commande_id = c.id " +
                     "INNER JOIN fournisseur f ON c.fournisseur_id = f.id " +
                     "INNER JOIN medicament m ON lc.medicament_id = m.id " +
                     "WHERE lc.id = ?";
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

    /**
     * Récupère toutes les lignes de commande pour une commande donnée.
     *
     * @return la liste des lignes de commande
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<LigneCommande> findByCommandeId(Integer commandeId) throws SQLException {
        String sql = "SELECT lc.id AS lc_id, lc.commande_id, lc.medicament_id, lc.quantite, lc.prix_achat, " +
                     "c.id AS cmd_id, c.fournisseur_id, c.date_commande, c.date_reception, c.statut, " +
                     "f.id AS fourn_id, f.nom, f.contact, f.adresse, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM ligne_commande lc " +
                     "INNER JOIN commande c ON lc.commande_id = c.id " +
                     "INNER JOIN fournisseur f ON c.fournisseur_id = f.id " +
                     "INNER JOIN medicament m ON lc.medicament_id = m.id " +
                     "WHERE lc.commande_id = ?";
        List<LigneCommande> lignes = new ArrayList<LigneCommande>();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, commandeId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                lignes.add(mapResultSet(rs));
            }
            return lignes;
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
    public List<LigneCommande> findAll() throws SQLException {
        String sql = "SELECT lc.id AS lc_id, lc.commande_id, lc.medicament_id, lc.quantite, lc.prix_achat, " +
                     "c.id AS cmd_id, c.fournisseur_id, c.date_commande, c.date_reception, c.statut, " +
                     "f.id AS fourn_id, f.nom, f.contact, f.adresse, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM ligne_commande lc " +
                     "INNER JOIN commande c ON lc.commande_id = c.id " +
                     "INNER JOIN fournisseur f ON c.fournisseur_id = f.id " +
                     "INNER JOIN medicament m ON lc.medicament_id = m.id " +
                     "ORDER BY lc.id";
        List<LigneCommande> lignes = new ArrayList<LigneCommande>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                lignes.add(mapResultSet(rs));
            }
            return lignes;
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
    public boolean update(LigneCommande ligneCommande) throws SQLException {
        String sql = "UPDATE ligne_commande SET commande_id = ?, medicament_id = ?, quantite = ?, prix_achat = ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setInt(1, ligneCommande.getCommande().getId());
            stmt.setInt(2, ligneCommande.getMedicament().getId());
            stmt.setInt(3, ligneCommande.getQuantite());
            stmt.setDouble(4, ligneCommande.getPrixAchat());
            stmt.setInt(5, ligneCommande.getId());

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
        String sql = "DELETE FROM ligne_commande WHERE id = ?";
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
