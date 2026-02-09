package com.pharmacie.model.dao;

import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO dédié aux requêtes d'agrégation et de statistiques (dashboard).
 * Ne suit pas l'interface IDao car il ne gère pas d'entité CRUD unique.
 */
public class StatistiqueDao {

    private Connection connexion;

    public StatistiqueDao() {
        this.connexion = DatabaseConnection.obtenirInstance().getConnexion();
    }

    /**
     * Compte le nombre total de médicaments en base.
     *
     * @return le nombre de médicaments
     * @throws SQLException erreur technique lors du comptage
     */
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

    /**
     * Calcule le chiffre d'affaires du jour courant.
     *
     * @return le montant total des ventes du jour
     * @throws SQLException erreur technique lors du calcul
     */
    public double chiffreAffairesDuJour() throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant_total), 0) " +
                "FROM vente " +
                "WHERE date(date_heure, 'localtime') = date('now', 'localtime')";

        try (PreparedStatement stmt = connexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;
        }
    }

    /**
     * Récupère le chiffre d'affaires par jour sur une période donnée.
     *
     * @param offsetParam décalage SQLite (ex: "-6 days")
     * @return map jour (yyyy-MM-dd) → montant total
     * @throws SQLException erreur technique lors de la récupération
     */
    public Map<String, Double> chiffreAffairesParJour(String offsetParam) throws SQLException {
        String sql = "SELECT date(date_heure, 'localtime') AS jour, COALESCE(SUM(montant_total), 0) AS total " +
                "FROM vente " +
                "WHERE date(date_heure, 'localtime') >= date('now', 'localtime', ?) " +
                "GROUP BY jour " +
                "ORDER BY jour ASC";

        Map<String, Double> resultats = new HashMap<String, Double>();

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, offsetParam);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultats.put(rs.getString("jour"), rs.getDouble("total"));
                }
            }
        }
        return resultats;
    }

    /**
     * Récupère les médicaments les plus vendus (par quantité totale).
     *
     * @param limit nombre maximum de résultats
     * @return map ordonnée nom → quantité totale vendue (ordre décroissant)
     * @throws SQLException erreur technique lors de la récupération
     */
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

    /**
     * Récupère la répartition du stock par forme galénique.
     *
     * @return map ordonnée forme → quantité totale en stock (ordre décroissant)
     * @throws SQLException erreur technique lors de la récupération
     */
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

    /**
     * Récupère les médicaments avec le plus de stock.
     *
     * @param limit nombre maximum de résultats
     * @return map ordonnée nom (commercial + dosage) → quantité totale en stock (ordre décroissant)
     * @throws SQLException erreur technique lors de la récupération
     */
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
