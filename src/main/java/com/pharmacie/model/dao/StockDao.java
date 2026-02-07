package com.pharmacie.model.dao;

import com.pharmacie.model.Medicament;
import com.pharmacie.model.Stock;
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
 * DAO pour la gestion du stock.
 */
public class StockDao implements IDao<Stock> {

    private Connection connexion;
    private static final String FORMAT_DATE_PATTERN = "yyyy-MM-dd";

    public StockDao() {
        this.connexion = DatabaseConnection.getInstance().getConnexion();
    }

    /**
     * Mappe une ligne du ResultSet vers un objet Stock avec son Medicament associé.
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
    public boolean create(Stock stock) throws SQLException {
        String sql = "INSERT INTO stock (medicament_id, quantite, seuil_minimum, date_peremption) VALUES (?, ?, ?, ?)";
        PreparedStatement stmt = null;
        Statement stmtId = null;
        ResultSet rsId = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setInt(1, stock.getMedicament().getId());
            stmt.setInt(2, stock.getQuantite());
            stmt.setInt(3, stock.getSeuilMinimum());
            stmt.setString(4, new SimpleDateFormat(FORMAT_DATE_PATTERN).format(stock.getDatePeremption()));

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Recuperer l'ID genere avec last_insert_rowid() pour SQLite
            stmtId = connexion.createStatement();
            rsId = stmtId.executeQuery("SELECT last_insert_rowid()");
            if (rsId.next()) {
                stock.setId(rsId.getInt(1));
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
    public Stock findById(Integer id) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.id = ?";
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

    @Override
    public List<Stock> findAll() throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "ORDER BY s.id";
        List<Stock> stocks = new ArrayList<Stock>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                stocks.add(mapResultSet(rs));
            }
            return stocks;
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
    public boolean update(Stock stock) throws SQLException {
        String sql = "UPDATE stock SET medicament_id = ?, quantite = ?, seuil_minimum = ?, date_peremption = ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);

            stmt.setInt(1, stock.getMedicament().getId());
            stmt.setInt(2, stock.getQuantite());
            stmt.setInt(3, stock.getSeuilMinimum());
            stmt.setString(4, new SimpleDateFormat(FORMAT_DATE_PATTERN).format(stock.getDatePeremption()));
            stmt.setInt(5, stock.getId());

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
        String sql = "DELETE FROM stock WHERE id = ?";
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

    /**
     * Trouve le stock pour un medicament donne.
     *
     * @param medicamentId l'identifiant du medicament
     * @return le Stock correspondant ou null si non trouve
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public Stock findByMedicamentId(Integer medicamentId) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.medicament_id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, medicamentId);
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
     * Decremente la quantite en stock pour un medicament.
     *
     * @param medicamentId l'identifiant du medicament
     * @param quantite la quantite a soustraire
     * @return true si la mise a jour a reussi
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public boolean decrementerQuantite(Integer medicamentId, int quantite) throws SQLException {
        String sql = "UPDATE stock SET quantite = quantite - ? WHERE medicament_id = ? AND quantite >= ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, quantite);
            stmt.setInt(2, medicamentId);
            stmt.setInt(3, quantite);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees > 0;
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    /**
     * Trouve tous les lots de stock pour un medicament, tries par date de peremption (FIFO).
     *
     * @param medicamentId l'identifiant du medicament
     * @return liste des stocks tries par date de peremption croissante
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public List<Stock> findAllByMedicamentId(Integer medicamentId) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.medicament_id = ? " +
                     "ORDER BY s.date_peremption ASC";
        List<Stock> stocks = new ArrayList<Stock>();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, medicamentId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                stocks.add(mapResultSet(rs));
            }
            return stocks;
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
     * Trouve tous les lots de stock NON PERIMES pour un medicament, tries par date de peremption (FIFO).
     *
     * @param medicamentId l'identifiant du medicament
     * @return liste des stocks non perimes tries par date de peremption croissante
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public List<Stock> findNonPerimesByMedicamentId(Integer medicamentId) throws SQLException {
        String sql = "SELECT s.id AS stock_id, s.medicament_id, s.quantite, s.seuil_minimum, s.date_peremption, " +
                     "m.id AS med_id, m.nom_commercial, m.principe_actif, m.forme_galenique, m.dosage, m.prix_public, m.necessite_ordonnance " +
                     "FROM stock s " +
                     "INNER JOIN medicament m ON s.medicament_id = m.id " +
                     "WHERE s.medicament_id = ? AND s.date_peremption > date('now') AND s.quantite > 0 " +
                     "ORDER BY s.date_peremption ASC";
        List<Stock> stocks = new ArrayList<Stock>();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, medicamentId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                stocks.add(mapResultSet(rs));
            }
            return stocks;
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
     * Calcule la quantite totale disponible (non perimee) pour un medicament.
     *
     * @param medicamentId l'identifiant du medicament
     * @return la quantite totale disponible
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public int getQuantiteTotaleDisponible(Integer medicamentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantite), 0) as total FROM stock " +
                     "WHERE medicament_id = ? AND date_peremption > date('now') AND quantite > 0";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, medicamentId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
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

    /**
     * Decremente le stock en utilisant FIFO (premier perime, premier sorti).
     * Decremente d'abord les lots les plus proches de la peremption.
     *
     * @param medicamentId l'identifiant du medicament
     * @param quantite la quantite a soustraire
     * @return true si la mise a jour a reussi completement
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public boolean decrementerQuantiteFIFO(Integer medicamentId, int quantite) throws SQLException {
        List<Stock> stocks = findNonPerimesByMedicamentId(medicamentId);
        int resteADeduire = quantite;

        for (Stock stock : stocks) {
            if (resteADeduire <= 0) {
                break;
            }

            int aDeduire = Math.min(stock.getQuantite(), resteADeduire);
            String sql = "UPDATE stock SET quantite = quantite - ? WHERE id = ?";
            PreparedStatement stmt = null;

            try {
                stmt = connexion.prepareStatement(sql);
                stmt.setInt(1, aDeduire);
                stmt.setInt(2, stock.getId());
                stmt.executeUpdate();
                resteADeduire = resteADeduire - aDeduire;
            } finally {
                if (stmt != null) {
                    stmt.close();
                }
            }
        }

        return resteADeduire == 0;
    }

    /**
     * Incremente la quantite en stock pour un lot specifique.
     *
     * @param stockId l'identifiant du lot de stock
     * @param quantite la quantite a ajouter
     * @return true si la mise a jour a reussi
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public boolean incrementerQuantite(Integer stockId, int quantite) throws SQLException {
        String sql = "UPDATE stock SET quantite = quantite + ? WHERE id = ?";
        PreparedStatement stmt = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, quantite);
            stmt.setInt(2, stockId);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees > 0;
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    /**
     * Verifie si le stock est en alerte (sous le seuil minimum) pour un medicament.
     *
     * @param medicamentId l'identifiant du medicament
     * @return true si le stock total est sous le seuil minimum
     * @throws SQLException en cas d'erreur d'acces aux donnees
     */
    public boolean isEnAlerte(Integer medicamentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(s.quantite), 0) as total, COALESCE(MAX(s.seuil_minimum), 0) as seuil " +
                     "FROM stock s WHERE s.medicament_id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connexion.prepareStatement(sql);
            stmt.setInt(1, medicamentId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                int seuil = rs.getInt("seuil");
                return total < seuil;
            }
            return false;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }
}
