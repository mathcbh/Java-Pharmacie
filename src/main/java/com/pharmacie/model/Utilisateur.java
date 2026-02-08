package com.pharmacie.model;

/**
 * Classe abstraite représentant un utilisateur du système.
 */
public abstract class Utilisateur extends AbstractEntity {

    private String login;
    private String passwordHash;
    private String nom;
    private String prenom;
    private String role;

    public Utilisateur() {
        super();
    }

    public Utilisateur(Integer id, String login, String passwordHash, String nom, String prenom, String role) {
        super(id);
        setLogin(login);
        setPasswordHash(passwordHash);
        setNom(nom);
        setPrenom(prenom);
        setRole(role);
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Le login ne peut pas être vide");
        }
        this.login = login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Le hash du mot de passe ne peut pas être vide");
        }
        this.passwordHash = passwordHash;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide");
        }
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        if (prenom == null || prenom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le prénom ne peut pas être vide");
        }
        this.prenom = prenom;
    }

    /**
     * Crée une instance du bon sous-type selon le rôle.
     */
    public static Utilisateur creerParRole(String role) {
        if (Role.PHARMACIEN.name().equals(role)) {
            return new Pharmacien();
        }
        return new Preparateur();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        try {
            Role.valueOf(role);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Le rôle doit être PHARMACIEN ou PREPARATEUR");
        } catch (NullPointerException e) {
            throw new IllegalArgumentException("Le rôle doit être PHARMACIEN ou PREPARATEUR");
        }
        this.role = role;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "id=" + id +
                ", login='" + login + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
