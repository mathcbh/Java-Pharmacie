package com.pharmacie.model.dao;

import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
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
 * DAO pour la gestion du stock.
 */
public class StockDao extends AbstractDao<Stock> {

    private static final String FORMAT_DATE_PATTERN = DateFormatConstants.FORMAT_DATE_BD;

    private Stock mapResultSet(ResultSet rs) throws SQLException {
        Medicament medicament = new Medicament(
            rs.getInt("med_id"),
            rs.getString("nom_commercial"),
            rs.getString("principe_actif"),
            rs.getString("forme_galenique"),
            rs.getString("dosage"),
            rs.getDouble("prix_public"),
            rs.getInt("necessite_ordonnance") == 1
        );

        try {
            SimpleDateFormat formatDate = new SimpleDateFormat(FORMAT_DATE_PATTERN);
            return new Stock(
                rs.getInt("stock_id"),
                medicament,
                rs.getInt("quantite"),
                rs.getInt("seuil_minimum"),
                formatDate.parse(rs.getString("date_peremption"))
            );
        } catch (ParseException e) {
            throw new SQLException("Erreur lors du parsing de la date de péremption", e);
        }
    }

    @Override
    public boolean creer(Stock stock) throws SQLException {
        String sql = "INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, stock.getMedicament().getId());
            stmt.setInt(2, stock.getQuantite());
            stmt.setInt(3, stock.getSeuilMinimum());
            stmt.setString(4, new SimpleDateFormat(FORMAT_DATE_PATTERN).format(stock.getDatePeremption()));

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Récupérer l'ID généré avec last_insert_rowid() pour SQLite
            try (Statement stmtId = connexion.createStatement();
                 ResultSet rsId = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rsId.next()) {
                    stock.setId(rsId.getInt(1));
                }
            }

            return true;
        }
    }

    @Override
    public Stock trouverParId(Integer id) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.id = ?";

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

    @Override
    public List<Stock> listerTous() throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "ORDER BY s.id";
        List<Stock> stocks = new ArrayList<Stock>();

        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stocks.add(mapResultSet(rs));
            }
            return stocks;
        }
    }

    @Override
    public boolean modifier(Stock stock) throws SQLException {
        String sql = "UPDATE stock SET medicament_id = ?, quantite = ?, seuil_minimum = ?, date_peremption = ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, stock.getMedicament().getId());
            stmt.setInt(2, stock.getQuantite());
            stmt.setInt(3, stock.getSeuilMinimum());
            stmt.setString(4, new SimpleDateFormat(FORMAT_DATE_PATTERN).format(stock.getDatePeremption()));
            stmt.setInt(5, stock.getId());

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public boolean supprimer(Integer id) throws SQLException {
        String sql = "DELETE FROM stock WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    /** @return le Stock correspondant ou null si non trouvé */
    public Stock trouverParMedicamentId(Integer medicamentId) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.medicament_id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, medicamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
                return null;
            }
        }
    }

    public boolean decrementerQuantite(Integer medicamentId, int quantite) throws SQLException {
        String sql = "UPDATE stock SET quantite = quantite - ? WHERE medicament_id = ? AND quantite >= ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, quantite);
            stmt.setInt(2, medicamentId);
            stmt.setInt(3, quantite);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees > 0;
        }
    }

    /** Tous les lots pour un médicament, triés par date de péremption (FIFO). */
    public List<Stock> listerParMedicamentId(Integer medicamentId) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.medicament_id = ? " +
                     "ORDER BY s.date_peremption ASC";
        List<Stock> stocks = new ArrayList<Stock>();

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, medicamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stocks.add(mapResultSet(rs));
                }
                return stocks;
            }
        }
    }

    /** Lots non périmés avec quantité > 0, triés par péremption croissante (FIFO). */
    public List<Stock> trouverNonPerimesParMedicamentId(Integer medicamentId) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.medicament_id = ? AND s.date_peremption > date('now') AND s.quantite > 0 " +
                     "ORDER BY s.date_peremption ASC";
        List<Stock> stocks = new ArrayList<Stock>();

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, medicamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stocks.add(mapResultSet(rs));
                }
                return stocks;
            }
        }
    }

    /** Quantité totale disponible (non périmée) pour un médicament. */
    public int getQuantiteTotaleDisponible(Integer medicamentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantite), 0) as total FROM stock " +
                     "WHERE medicament_id = ? AND date_peremption > date('now') AND quantite > 0";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, medicamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
                return 0;
            }
        }
    }

    /** Décrémente en FIFO : consomme les lots les plus proches de la péremption en premier. */
    public boolean decrementerQuantiteFIFO(Integer medicamentId, int quantite) throws SQLException {
        List<Stock> stocks = trouverNonPerimesParMedicamentId(medicamentId);
        int resteADeduire = quantite;

        for (Stock stock : stocks) {
            if (resteADeduire <= 0) {
                break;
            }

            int aDeduire = Math.min(stock.getQuantite(), resteADeduire);
            String sql = "UPDATE stock SET quantite = quantite - ? WHERE id = ?";

            try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
                stmt.setInt(1, aDeduire);
                stmt.setInt(2, stock.getId());
                stmt.executeUpdate();
                resteADeduire = resteADeduire - aDeduire;
            }
        }

        return resteADeduire == 0;
    }

    public boolean incrementerQuantite(Integer stockId, int quantite) throws SQLException {
        String sql = "UPDATE stock SET quantite = quantite + ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, quantite);
            stmt.setInt(2, stockId);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees > 0;
        }
    }

    /** @return true si le stock total est sous le seuil minimum */
    public boolean estEnAlerte(Integer medicamentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(s.quantite), 0) as total, COALESCE(MAX(s.seuil_minimum), 0) as seuil " +
                     "FROM stock s WHERE s.medicament_id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, medicamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int seuil = rs.getInt("seuil");
                    return total <= seuil;
                }
                return false;
            }
        }
    }

    @Override
    public String aEnregistrementsLies(Integer id) throws SQLException {
        return null;
    }
}
