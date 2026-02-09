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

    /**
     * Mappe une ligne du ResultSet vers un objet Stock avec son Médicament associé.
     * @param rs le ResultSet positionné sur la ligne à mapper
     * @return l'objet Stock créé à partir des données du ResultSet
     * @throws SQLException si une erreur survient lors de la lecture ou du parsing de la date
     */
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

    /**
     * Trouve le stock pour un médicament donné.
     *
     * @param medicamentId l'identifiant du médicament
     * @return le Stock correspondant ou null si non trouvé
     * @throws SQLException en cas d'erreur d'accès aux données
     */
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

    /**
     * Décrémente la quantité en stock pour un médicament.
     *
     * @param medicamentId l'identifiant du médicament
     * @param quantite la quantité à soustraire
     * @return true si la mise à jour a réussi
     * @throws SQLException en cas d'erreur d'accès aux données
     */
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

    /**
     * Trouve tous les lots de stock pour un médicament, triés par date de péremption (FIFO).
     *
     * @param medicamentId l'identifiant du médicament
     * @return liste des stocks triés par date de péremption croissante
     * @throws SQLException en cas d'erreur d'accès aux données
     */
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

    /**
     * Trouve tous les lots de stock NON PÉRIMÉS pour un médicament, triés par date de péremption (FIFO).
     *
     * @param medicamentId l'identifiant du médicament
     * @return liste des stocks non périmés triés par date de péremption croissante
     * @throws SQLException en cas d'erreur d'accès aux données
     */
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

    /**
     * Calcule la quantité totale disponible (non périmée) pour un médicament.
     *
     * @param medicamentId l'identifiant du médicament
     * @return la quantité totale disponible
     * @throws SQLException en cas d'erreur d'accès aux données
     */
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

    /**
     * Décrémente le stock en utilisant FIFO (premier périmé, premier sorti).
     * Décrémente d'abord les lots les plus proches de la péremption.
     *
     * @param medicamentId l'identifiant du médicament
     * @param quantite la quantité à soustraire
     * @return true si la mise à jour a réussi complètement
     * @throws SQLException en cas d'erreur d'accès aux données
     */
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

    /**
     * Incrémente la quantité en stock pour un lot spécifique.
     *
     * @param stockId l'identifiant du lot de stock
     * @param quantite la quantité à ajouter
     * @return true si la mise à jour a réussi
     * @throws SQLException en cas d'erreur d'accès aux données
     */
    public boolean incrementerQuantite(Integer stockId, int quantite) throws SQLException {
        String sql = "UPDATE stock SET quantite = quantite + ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, quantite);
            stmt.setInt(2, stockId);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees > 0;
        }
    }

    /**
     * Vérifie si le stock est en alerte (sous le seuil minimum) pour un médicament.
     *
     * @param medicamentId l'identifiant du médicament
     * @return true si le stock total est sous le seuil minimum
     * @throws SQLException en cas d'erreur d'accès aux données
     */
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
