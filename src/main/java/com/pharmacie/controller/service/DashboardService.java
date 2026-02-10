package com.pharmacie.controller.service;

import com.pharmacie.model.dao.StatistiqueDao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service dashboard : KPI et données pour les graphiques.
 */
public class DashboardService {

    private StatistiqueDao statistiqueDao;

    public DashboardService() {
        this.statistiqueDao = new StatistiqueDao();
    }

    public int compterMedicaments() throws SQLException {
        return statistiqueDao.compterMedicaments();
    }

    public double chiffreAffairesDuJour() throws SQLException {
        return statistiqueDao.chiffreAffairesDuJour();
    }

    /**
     * Historique du CA sur N jours. Comble les jours sans vente avec 0.
     * @throws IllegalArgumentException si nbJours <= 0
     */
    public List<JourValeur> chiffreAffairesDerniersJours(int nbJours) throws SQLException {
        if (nbJours <= 0) {
            throw new IllegalArgumentException("nbJours doit être > 0");
        }

        int offset = nbJours - 1;
        String offsetParam = "-" + offset + " days";

        Map<String, Double> byDay = statistiqueDao.chiffreAffairesParJour(offsetParam);

        List<JourValeur> out = new ArrayList<JourValeur>();
        LocalDate today = LocalDate.now();

        for (int i = nbJours - 1; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            String key = d.toString(); // yyyy-MM-dd
            Double val = byDay.get(key);
            out.add(new JourValeur(formaterJourCourt(d), val == null ? 0.0 : val.doubleValue()));
        }
        return out;
    }

    private String formaterJourCourt(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("dd/MM"));
    }

    public List<NomValeur> topMedicamentsVendus(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit doit être > 0");
        }
        return convertir(statistiqueDao.topMedicamentsVendus(limit));
    }

    public List<NomValeur> stockParFormeGalenique() throws SQLException {
        return convertir(statistiqueDao.stockParFormeGalenique());
    }

    public List<NomValeur> topStockMedicaments(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit doit être > 0");
        }
        return convertir(statistiqueDao.topStockMedicaments(limit));
    }

    private List<NomValeur> convertir(LinkedHashMap<String, Double> donnees) {
        List<NomValeur> out = new ArrayList<NomValeur>();
        for (Map.Entry<String, Double> entry : donnees.entrySet()) {
            out.add(new NomValeur(entry.getKey(), entry.getValue()));
        }
        return out;
    }

    /** DTO pour les données nommées (barres, camemberts). */
    public static class NomValeur {
        private String name;
        private double value;

        public NomValeur(String name, double value) {
            this.name = name;
            this.value = value;
        }

        public String getNom() {
            return name;
        }

        public double getValeur() {
            return value;
        }
    }

    /** DTO pour les données chronologiques (courbes). */
    public static class JourValeur {
        private String label;
        private double value;

        public JourValeur(String label, double value) {
            this.label = label;
            this.value = value;
        }

        public String getLibelle() {
            return label;
        }

        public double getValeur() {
            return value;
        }
    }
}
