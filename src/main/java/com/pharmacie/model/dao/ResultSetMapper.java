package com.pharmacie.model.dao;

import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Pharmacien;
import com.pharmacie.model.Preparateur;
import com.pharmacie.model.Role;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.Vente;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Convertit les ResultSet SQL en objets du modèle.
 */
public class ResultSetMapper {

    public static Medicament versMedicament(ResultSet rs) throws SQLException {
        return new Medicament(
            rs.getInt("id"),
            rs.getString("nom_commercial"),
            rs.getString("principe_actif"),
            rs.getString("forme_galenique"),
            rs.getString("dosage"),
            rs.getDouble("prix_public"),
            rs.getBoolean("necessite_ordonnance")
        );
    }

    public static Fournisseur versFournisseur(ResultSet rs) throws SQLException {
        return new Fournisseur(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("contact"),
            rs.getString("adresse")
        );
    }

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

    public static Vente versVente(ResultSet rs) throws SQLException {
        return new Vente(
            rs.getInt("id"),
            rs.getTimestamp("date_heure"),
            rs.getDouble("montant_total"),
            rs.getBoolean("sur_ordonnance")
        );
    }
}
