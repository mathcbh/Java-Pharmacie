package com.pharmacie.model.dao;

import com.pharmacie.util.ConnexionUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** DAO dédié aux requêtes d'agrégation et de statistiques (dashboard). */
public class StatistiqueDao {

    private Connection connexion;

    public StatistiqueDao() {
        this.connexion = ConnexionUtils.obtenirInstance().getConnexion();
    }

    public int compterMedicaments() throws SQLException {
        String sql = "SELECT COUNT(*) FROM medicament";

        try (PreparedStatement stmt = connexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    public double chiffreAffairesDuJour() throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant_total), 0) " +
                "FROM vente " +
                "WHERE CAST(date_heure AS DATE) = CURRENT_DATE";

        try (PreparedStatement stmt = connexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;
        }
    }

    /** @param nbJours nombre de jours d'historique */
    public Map<String, Double> chiffreAffairesParJour(int nbJours) throws SQLException {
        String sql = "SELECT CAST(date_heure AS DATE) AS jour, COALESCE(SUM(montant_total), 0) AS total " +
                "FROM vente " +
                "WHERE CAST(date_heure AS DATE) >= ? " +
                "GROUP BY jour " +
                "ORDER BY jour ASC";

        Map<String, Double> resultats = new HashMap<String, Double>();

        LocalDate cutoff = LocalDate.now().minusDays(nbJours);

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, cutoff.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultats.put(rs.getString("jour"), rs.getDouble("total"));
                }
            }
        }
        return resultats;
    }

    /** @return map ordonnée nom -> quantité totale vendue */
    public LinkedHashMap<String, Double> topMedicamentsVendus(int limit) throws SQLException {
        String sql = "SELECT m.nom_commercial AS nom, COALESCE(SUM(lv.quantite), 0) AS qte " +
                "FROM ligne_vente lv " +
                "INNER JOIN medicament m ON m.id = lv.medicament_id " +
                "GROUP BY m.id, m.nom_commercial " +
                "ORDER BY qte DESC " +
                "LIMIT ?";

        LinkedHashMap<String, Double> resultats = new LinkedHashMap<String, Double>();

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultats.put(rs.getString("nom"), rs.getDouble("qte"));
                }
            }
        }
        return resultats;
    }

    /** @return map ordonnée forme -> quantité totale en stock */
    public LinkedHashMap<String, Double> stockParFormeGalenique() throws SQLException {
        String sql = "SELECT m.forme_galenique AS forme, COALESCE(SUM(s.quantite), 0) AS qte " +
                "FROM stock s " +
                "INNER JOIN medicament m ON m.id = s.medicament_id " +
                "GROUP BY m.forme_galenique " +
                "ORDER BY qte DESC";

        LinkedHashMap<String, Double> resultats = new LinkedHashMap<String, Double>();

        try (PreparedStatement stmt = connexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                resultats.put(rs.getString("forme"), rs.getDouble("qte"));
            }
        }
        return resultats;
    }

    /** @return map ordonnée nom (commercial + dosage) -> quantité en stock */
    public LinkedHashMap<String, Double> topStockMedicaments(int limit) throws SQLException {
        String sql = "SELECT (m.nom_commercial || ' ' || m.dosage) AS nom, COALESCE(SUM(s.quantite), 0) AS qte " +
                "FROM stock s " +
                "INNER JOIN medicament m ON m.id = s.medicament_id " +
                "GROUP BY m.id, m.nom_commercial, m.dosage " +
                "ORDER BY qte DESC " +
                "LIMIT ?";

        LinkedHashMap<String, Double> resultats = new LinkedHashMap<String, Double>();

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultats.put(rs.getString("nom"), rs.getDouble("qte"));
                }
            }
        }
        return resultats;
    }
}
