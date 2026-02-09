package com.pharmacie.model.dao;

import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.DateFormatConstants;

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
public class LigneCommandeDao extends AbstractDao<LigneCommande> {

    private static final String FORMAT_DATE_HEURE_PATTERN = DateFormatConstants.FORMAT_DATE_HEURE_BD;

    /**
     * Mappe une ligne du ResultSet vers un objet LigneCommande.
     *
     * @param rs le ResultSet positionné sur la ligne à mapper
     * @return l'objet LigneCommande créé à partir des données du ResultSet
     * @throws SQLException erreur lors de la lecture des données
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
    public boolean creer(LigneCommande ligneCommande) throws SQLException {
        String sql = "INSERT INTO ligne_commande (commande_id, medicament_id, quantite, prix_achat) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, ligneCommande.getCommande().getId());
            stmt.setInt(2, ligneCommande.getMedicament().getId());
            stmt.setInt(3, ligneCommande.getQuantite());
            stmt.setDouble(4, ligneCommande.getPrixAchat());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Récupérer l'ID généré avec last_insert_rowid() pour SQLite
            try (Statement stmtId = connexion.createStatement();
                 ResultSet rsId = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rsId.next()) {
                    ligneCommande.setId(rsId.getInt(1));
                }
            }

            return true;
        }
    }

    @Override
    public LigneCommande trouverParId(Integer id) throws SQLException {
        String sql = "SELECT lc.id AS lc_id, lc.commande_id, lc.medicament_id, lc.quantite, lc.prix_achat, " +
                     "c.id AS cmd_id, c.fournisseur_id, c.date_commande, c.date_reception, c.statut, " +
                     "f.id AS fourn_id, f.nom, f.contact, f.adresse, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM ligne_commande lc " +
                     "INNER JOIN commande c ON lc.commande_id = c.id " +
                     "INNER JOIN fournisseur f ON c.fournisseur_id = f.id " +
                     "INNER JOIN medicament m ON lc.medicament_id = m.id " +
                     "WHERE lc.id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
                return null;
            }
        }
    }

    /**
     * Récupère toutes les lignes de commande pour une commande donnée.
     *
     * @return la liste des lignes de commande
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<LigneCommande> trouverParCommandeId(Integer commandeId) throws SQLException {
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

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, commandeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lignes.add(mapResultSet(rs));
                }
                return lignes;
            }
        }
    }

    @Override
    public List<LigneCommande> listerTous() throws SQLException {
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

        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lignes.add(mapResultSet(rs));
            }
            return lignes;
        }
    }

    @Override
    public boolean modifier(LigneCommande ligneCommande) throws SQLException {
        String sql = "UPDATE ligne_commande SET commande_id = ?, medicament_id = ?, quantite = ?, prix_achat = ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, ligneCommande.getCommande().getId());
            stmt.setInt(2, ligneCommande.getMedicament().getId());
            stmt.setInt(3, ligneCommande.getQuantite());
            stmt.setDouble(4, ligneCommande.getPrixAchat());
            stmt.setInt(5, ligneCommande.getId());

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public boolean supprimer(Integer id) throws SQLException {
        String sql = "DELETE FROM ligne_commande WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public String aEnregistrementsLies(Integer id) throws SQLException {
        return null;
    }
}
