package com.pharmacie.model;

/**
 * Représente un préparateur avec accès limité (ventes et consultation stock).
 */
public class Preparateur extends Utilisateur {

    public Preparateur() {
        super();
        setRole("PREPARATEUR");
    }

    public Preparateur(Integer id, String login, String passwordHash, String nom, String prenom) {
        super(id, login, passwordHash, nom, prenom, "PREPARATEUR");
    }
}
