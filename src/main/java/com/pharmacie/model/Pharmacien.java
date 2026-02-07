package com.pharmacie.model;

/**
 * Représente un pharmacien (administrateur) avec accès complet au système.
 */
public class Pharmacien extends Utilisateur {

    public Pharmacien() {
        super();
        setRole("PHARMACIEN");
    }

    public Pharmacien(Integer id, String login, String passwordHash, String nom, String prenom) {
        super(id, login, passwordHash, nom, prenom, "PHARMACIEN");
    }
}
