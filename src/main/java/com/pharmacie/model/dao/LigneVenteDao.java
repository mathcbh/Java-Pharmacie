package com.pharmacie.model.dao;

import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Vente;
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
 * DAO pour la gestion des lignes de vente.
 */
public class LigneVenteDao implements IDao<LigneVente> {

    private Connection connexion;
    private SimpleDateFormat formatDateHeure;

    public LigneVenteDao() {
        this.connexion = DatabaseConnection.getInstance().getConnexion();
        this.formatDateHeure = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }

    /**
     * Crée un objet LigneVente à partir d'un ResultSet.
     *
     * @param rs le ResultSet positionné sur une ligne de résultat
     * @return l'objet LigneVente créé
     * @throws SQLException erreur technique lors de la lecture du ResultSet
     */
    private LigneVente mapResultSet(ResultSet rs) throws SQLException {
        try {
            Vente vente = new Vente(
                rs.getInt("vente_id_val"),
                formatDateHeure.parse(rs.getString("date_heure")),
                rs.getDouble("montant_total"),
                rs.getInt("sur_ordonnance") == 1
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

            return new LigneVente(
                rs.getInt("lv_id"),
                vente,
                medicament,
                rs.getInt("quantite"),
                rs.getDouble("prix_unitaire"),
                rs.getDouble("sous_total")
            );
        } catch (ParseException e) {
            throw new SQLException("Erreur lors du parsing de la date", e);
        }
    }

    @Override
    public boolean create(LigneVente ligneVente) throws SQLException {
        String sql = "INSERT INTO ligne_vente (vente_id, medicament_id, quantite, prix_unitaire, sous_total) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement stmt = null;
        Statement stmtId = null;
        ResultSet rsId = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setInt(1, ligneVente.getVente().getId());
            stmt.setInt(2, ligneVente.getMedicament().getId());
            stmt.setInt(3, ligneVente.getQuantite());
            stmt.setDouble(4, ligneVente.getPrixUnitaire());
            stmt.setDouble(5, ligneVente.getSousTotal());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Recuperer l'ID genere avec last_insert_rowid() pour SQLite
            stmtId = connexion.createStatement();
            rsId = stmtId.executeQuery("SELECT last_insert_rowid()");
            if (rsId.next()) {
                ligneVente.setId(rsId.getInt(1));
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
    public LigneVente findById(Integer id) throws SQLException {
        String sql = "SELECT lv.id AS lv_id, lv.vente_id, lv.medicament_id, lv.quantite, lv.prix_unitaire, lv.sous_total, " +
                     "v.id AS vente_id_val, v.date_heure, v.montant_total, v.sur_ordonnance, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM ligne_vente lv " +
                     "INNER JOIN vente v ON lv.vente_id = v.id " +
                     "INNER JOIN medicament m ON lv.medicament_id = m.id " +
                     "WHERE lv.id = ?";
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
     * Récupère toutes les lignes de vente pour une vente donnée.
     *
     * @param venteId l'identifiant de la vente
     * @return la liste des lignes de vente
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<LigneVente> findByVenteId(Integer venteId) throws SQLException {
        String sql = "SELECT lv.id AS lv_id, lv.vente_id, lv.medicament_id, lv.quantite, lv.prix_unitaire, lv.sous_total, " +
                     "v.id AS vente_id_val, v.date_heure, v.montant_total, v.sur_ordonnance, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM ligne_vente lv " +
                     "INNER JOIN vente v ON lv.vente_id = v.id " +
                     "INNER JOIN medicament m ON lv.medicament_id = m.id " +
                     "WHERE lv.vente_id = ?";
        List<LigneVente> lignes = new ArrayList<LigneVente>();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, venteId);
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
    public List<LigneVente> findAll() throws SQLException {
        String sql = "SELECT lv.id AS lv_id, lv.vente_id, lv.medicament_id, lv.quantite, lv.prix_unitaire, lv.sous_total, " +
                     "v.id AS vente_id_val, v.date_heure, v.montant_total, v.sur_ordonnance, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM ligne_vente lv " +
                     "INNER JOIN vente v ON lv.vente_id = v.id " +
                     "INNER JOIN medicament m ON lv.medicament_id = m.id " +
                     "ORDER BY lv.id";
        List<LigneVente> lignes = new ArrayList<LigneVente>();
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
    public boolean update(LigneVente ligneVente) throws SQLException {
        String sql = "UPDATE ligne_vente SET vente_id = ?, medicament_id = ?, quantite = ?, prix_unitaire = ?, sous_total = ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setInt(1, ligneVente.getVente().getId());
            stmt.setInt(2, ligneVente.getMedicament().getId());
            stmt.setInt(3, ligneVente.getQuantite());
            stmt.setDouble(4, ligneVente.getPrixUnitaire());
            stmt.setDouble(5, ligneVente.getSousTotal());
            stmt.setInt(6, ligneVente.getId());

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
        String sql = "DELETE FROM ligne_vente WHERE id = ?";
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
