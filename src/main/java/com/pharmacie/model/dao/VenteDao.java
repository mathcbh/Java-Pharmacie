package com.pharmacie.model.dao;

import com.pharmacie.model.Vente;
import com.pharmacie.util.DateFormatUtils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des ventes.
 */
public class VenteDao extends AbstractDao<Vente> {

    @Override
    public boolean creer(Vente vente) throws SQLException {
        String sql = "INSERT INTO vente (date_heure, montant_total, sur_ordonnance) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            SimpleDateFormat formatDateHeure = new SimpleDateFormat(DateFormatUtils.FORMAT_DATE_HEURE_BD);

            stmt.setString(1, formatDateHeure.format(vente.getDateHeure()));
            stmt.setDouble(2, vente.getMontantTotal());
            stmt.setBoolean(3, vente.isSurOrdonnance());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            try (ResultSet rsId = stmt.getGeneratedKeys()) {
                if (rsId.next()) {
                    vente.setId(rsId.getInt(1));
                }
            }

            return true;
        }
    }

    @Override
    public Vente trouverParId(Integer id) throws SQLException {
        String sql = "SELECT * FROM vente WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return ResultSetMapper.versVente(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Vente> listerTous() throws SQLException {
        String sql = "SELECT * FROM vente ORDER BY date_heure DESC";
        List<Vente> ventes = new ArrayList<Vente>();

        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ventes.add(ResultSetMapper.versVente(rs));
            }
            return ventes;
        }
    }

    @Override
    public boolean modifier(Vente vente) throws SQLException {
        String sql = "UPDATE vente SET date_heure = ?, montant_total = ?, sur_ordonnance = ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            SimpleDateFormat formatDateHeure = new SimpleDateFormat(DateFormatUtils.FORMAT_DATE_HEURE_BD);

            stmt.setString(1, formatDateHeure.format(vente.getDateHeure()));
            stmt.setDouble(2, vente.getMontantTotal());
            stmt.setBoolean(3, vente.isSurOrdonnance());
            stmt.setInt(4, vente.getId());

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public boolean supprimer(Integer id) throws SQLException {
        String sql = "DELETE FROM vente WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public String aEnregistrementsLies(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM ligne_vente WHERE vente_id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("cnt");
                    if (count > 0) {
                        return count + " ligne(s) de vente liée(s)";
                    }
                }
                return null;
            }
        }
    }
}
