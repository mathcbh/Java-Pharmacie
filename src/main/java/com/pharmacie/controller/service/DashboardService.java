package com.pharmacie.controller.service;

import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service dédié au dashboard : requêtes d'agrégation (KPI + graphiques).
 * Gardé volontairement simple (SQLite direct) pour éviter de polluer les DAO CRUD.
 */
public class DashboardService {

    public DashboardService() {
    }

    /**
     * Récupère une connexion fraîche à chaque appel.
     * Évite de conserver une référence obsolète si la connexion est fermée/recréée.
     *
     * @return la connexion courante à la base de données
     */
    private Connection getConnexion() {
        return DatabaseConnection.getInstance().getConnexion();
    }

    public int compterMedicaments() throws SQLException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = getConnexion().prepareStatement("SELECT COUNT(*) FROM medicament");
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public double chiffreAffairesDuJour() throws SQLException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT COALESCE(SUM(montant_total), 0) " +
                    "FROM vente " +
                    "WHERE date(date_heure, 'localtime') = date('now', 'localtime')";
            stmt = getConnexion().prepareStatement(sql);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public List<DayValue> chiffreAffairesDerniersJours(int nbJours) throws SQLException {
        if (nbJours <= 0) {
            throw new IllegalArgumentException("nbJours doit être > 0");
        }

        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT date(date_heure, 'localtime') AS jour, COALESCE(SUM(montant_total), 0) AS total " +
                    "FROM vente " +
                    "WHERE date(date_heure, 'localtime') >= date('now', 'localtime', ?) " +
                    "GROUP BY jour " +
                    "ORDER BY jour ASC";

            int offset = nbJours - 1;
            String offsetParam = "-" + offset + " days";

            stmt = getConnexion().prepareStatement(sql);
            stmt.setString(1, offsetParam);
            rs = stmt.executeQuery();

            Map<String, Double> byDay = new HashMap<String, Double>();
            while (rs.next()) {
                String day = rs.getString("jour"); // yyyy-MM-dd
                double total = rs.getDouble("total");
                byDay.put(day, total);
            }

            List<DayValue> out = new ArrayList<DayValue>();
            LocalDate today = LocalDate.now();

            for (int i = nbJours - 1; i >= 0; i--) {
                LocalDate d = today.minusDays(i);
                String key = d.toString(); // yyyy-MM-dd
                Double val = byDay.get(key);
                out.add(new DayValue(formatJourCourt(d), val == null ? 0.0 : val.doubleValue()));
            }
            return out;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    private String formatJourCourt(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("dd/MM"));
    }

    public List<NameValue> topMedicamentsVendus(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit doit être > 0");
        }

        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT m.nom_commercial AS nom, COALESCE(SUM(lv.quantite), 0) AS qte " +
                    "FROM ligne_vente lv " +
                    "INNER JOIN medicament m ON m.id = lv.medicament_id " +
                    "GROUP BY m.id, m.nom_commercial " +
                    "ORDER BY qte DESC " +
                    "LIMIT ?";
            stmt = getConnexion().prepareStatement(sql);
            stmt.setInt(1, limit);
            rs = stmt.executeQuery();

            List<NameValue> out = new ArrayList<NameValue>();
            while (rs.next()) {
                out.add(new NameValue(rs.getString("nom"), rs.getDouble("qte")));
            }
            return out;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public List<NameValue> stockParFormeGalenique() throws SQLException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT m.forme_galenique AS forme, COALESCE(SUM(s.quantite), 0) AS qte " +
                    "FROM stock s " +
                    "INNER JOIN medicament m ON m.id = s.medicament_id " +
                    "GROUP BY m.forme_galenique " +
                    "ORDER BY qte DESC";
            stmt = getConnexion().prepareStatement(sql);
            rs = stmt.executeQuery();

            List<NameValue> out = new ArrayList<NameValue>();
            while (rs.next()) {
                out.add(new NameValue(rs.getString("forme"), rs.getDouble("qte")));
            }
            return out;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public List<NameValue> topStockMedicaments(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit doit être > 0");
        }

        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT (m.nom_commercial || ' ' || m.dosage) AS nom, COALESCE(SUM(s.quantite), 0) AS qte " +
                    "FROM stock s " +
                    "INNER JOIN medicament m ON m.id = s.medicament_id " +
                    "GROUP BY m.id, m.nom_commercial, m.dosage " +
                    "ORDER BY qte DESC " +
                    "LIMIT ?";
            stmt = getConnexion().prepareStatement(sql);
            stmt.setInt(1, limit);
            rs = stmt.executeQuery();

            List<NameValue> out = new ArrayList<NameValue>();
            while (rs.next()) {
                out.add(new NameValue(rs.getString("nom"), rs.getDouble("qte")));
            }
            return out;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public static class NameValue {
        private String name;
        private double value;

        public NameValue(String name, double value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public double getValue() {
            return value;
        }
    }

    public static class DayValue {
        private String label;
        private double value;

        public DayValue(String label, double value) {
            this.label = label;
            this.value = value;
        }

        public String getLabel() {
            return label;
        }

        public double getValue() {
            return value;
        }
    }
}

