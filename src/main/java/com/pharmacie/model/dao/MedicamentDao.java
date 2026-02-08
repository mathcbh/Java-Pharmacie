package com.pharmacie.model.dao;

import com.pharmacie.model.Medicament;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des médicaments.
 */
public class MedicamentDao extends AbstractDao<Medicament> implements IVerifiableDependances {

    @Override
    public boolean create(Medicament medicament) throws SQLException {
        String sql = "INSERT INTO medicament (nom_commercial, principe_actif, forme_galenique, dosage, prix_public, necessite_ordonnance) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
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

            // Récupérer l'ID généré avec last_insert_rowid() pour SQLite
            try (Statement stmtId = connexion.createStatement();
                 ResultSet rsId = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rsId.next()) {
                    medicament.setId(rsId.getInt(1));
                }
            }

            return true;
        }
    }

    @Override
    public Medicament findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM medicament WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return ResultSetAdapter.toMedicament(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Medicament> findAll() throws SQLException {
        String sql = "SELECT * FROM medicament ORDER BY nom_commercial";
        List<Medicament> medicaments = new ArrayList<Medicament>();

        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                medicaments.add(ResultSetAdapter.toMedicament(rs));
            }
            return medicaments;
        }
    }

    @Override
    public boolean update(Medicament medicament) throws SQLException {
        String sql = "UPDATE medicament SET nom_commercial = ?, principe_actif = ?, forme_galenique = ?, dosage = ?, prix_public = ?, necessite_ordonnance = ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, medicament.getNomCommercial());
            stmt.setString(2, medicament.getPrincipeActif());
            stmt.setString(3, medicament.getFormeGalenique());
            stmt.setString(4, medicament.getDosage());
            stmt.setDouble(5, medicament.getPrixPublic());
            stmt.setInt(6, medicament.isNecessiteOrdonnance() ? 1 : 0);
            stmt.setInt(7, medicament.getId());

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM medicament WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    /**
     * Vérifie si un médicament a des enregistrements liés (stock, ventes, commandes).
     *
     * @param id l'identifiant du médicament
     * @return un message décrivant les liens ou null si aucun lien
     * @throws SQLException en cas d'erreur d'accès aux données
     */
    @Override
    public String hasRelatedRecords(Integer id) throws SQLException {
        StringBuilder liens = new StringBuilder();

        // Check stock
        String sqlStock = "SELECT COUNT(*) as cnt FROM stock WHERE medicament_id = ?";
        try (PreparedStatement stmtStock = connexion.prepareStatement(sqlStock)) {
            stmtStock.setInt(1, id);
            try (ResultSet rsStock = stmtStock.executeQuery()) {
                if (rsStock.next() && rsStock.getInt("cnt") > 0) {
                    liens.append("- ").append(rsStock.getInt("cnt")).append(" entrée(s) de stock\n");
                }
            }
        }

        // Check ligne_vente
        String sqlVentes = "SELECT COUNT(*) as cnt FROM ligne_vente WHERE medicament_id = ?";
        try (PreparedStatement stmtVentes = connexion.prepareStatement(sqlVentes)) {
            stmtVentes.setInt(1, id);
            try (ResultSet rsVentes = stmtVentes.executeQuery()) {
                if (rsVentes.next() && rsVentes.getInt("cnt") > 0) {
                    liens.append("- ").append(rsVentes.getInt("cnt")).append(" ligne(s) de vente\n");
                }
            }
        }

        // Check ligne_commande
        String sqlCommandes = "SELECT COUNT(*) as cnt FROM ligne_commande WHERE medicament_id = ?";
        try (PreparedStatement stmtCommandes = connexion.prepareStatement(sqlCommandes)) {
            stmtCommandes.setInt(1, id);
            try (ResultSet rsCommandes = stmtCommandes.executeQuery()) {
                if (rsCommandes.next() && rsCommandes.getInt("cnt") > 0) {
                    liens.append("- ").append(rsCommandes.getInt("cnt")).append(" ligne(s) de commande\n");
                }
            }
        }

        return liens.length() > 0 ? liens.toString() : null;
    }
}
