package com.pharmacie.model;

/**
 * Représente un pharmacien (administrateur) avec accès complet au système.
 */
public class Pharmacien extends Utilisateur {

    public Pharmacien() {
        super();
        setRole(Role.PHARMACIEN.name());
    }

    public Pharmacien(Integer id, String login, String passwordHash, String nom, String prenom) {
        super(id, login, passwordHash, nom, prenom, Role.PHARMACIEN.name());
    }
}
