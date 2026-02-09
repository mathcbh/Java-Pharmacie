package com.pharmacie.model.dao;

import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Pharmacien;
import com.pharmacie.model.Preparateur;
import com.pharmacie.model.Role;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.Vente;
import com.pharmacie.util.DateFormatConstants;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Convertit les ResultSet SQL en objets du modèle.
 */
public class ResultSetMapper {

    /**
     * Convertit un ResultSet en Médicament.
     */
    public static Medicament versMedicament(ResultSet rs) throws SQLException {
        return new Medicament(
            rs.getInt("id"),
            rs.getString("nom_commercial"),
            rs.getString("principe_actif"),
            rs.getString("forme_galenique"),
            rs.getString("dosage"),
            rs.getDouble("prix_public"),
            rs.getInt("necessite_ordonnance") == 1
        );
    }

    /**
     * Convertit un ResultSet en Fournisseur.
     */
    public static Fournisseur versFournisseur(ResultSet rs) throws SQLException {
        return new Fournisseur(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("contact"),
            rs.getString("adresse")
        );
    }

    /**
     * Convertit un ResultSet en Utilisateur (Pharmacien ou Preparateur).
     */
    public static Utilisateur versUtilisateur(ResultSet rs) throws SQLException {
        String role = rs.getString("role");

        if (Role.PHARMACIEN.name().equals(role)) {
            return new Pharmacien(
                rs.getInt("id"),
                rs.getString("login"),
                rs.getString("password_hash"),
                rs.getString("nom"),
                rs.getString("prenom")
            );
        } else {
            return new Preparateur(
                rs.getInt("id"),
                rs.getString("login"),
                rs.getString("password_hash"),
                rs.getString("nom"),
                rs.getString("prenom")
            );
        }
    }

    /**
     * Convertit un ResultSet en Vente.
     */
    public static Vente versVente(ResultSet rs) throws SQLException {
        SimpleDateFormat formatDateHeure = new SimpleDateFormat(DateFormatConstants.FORMAT_DATE_HEURE_BD);
        try {
            Date dateHeure = formatDateHeure.parse(rs.getString("date_heure"));
            return new Vente(
                rs.getInt("id"),
                dateHeure,
                rs.getDouble("montant_total"),
                rs.getInt("sur_ordonnance") == 1
            );
        } catch (ParseException e) {
            throw new SQLException("Erreur lors de la conversion de la date et heure", e);
        }
    }
}
