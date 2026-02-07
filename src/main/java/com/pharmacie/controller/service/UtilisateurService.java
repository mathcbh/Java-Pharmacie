package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.UtilisateurDao;
import com.pharmacie.util.SecurityUtils;
import com.pharmacie.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.List;

/**
 * Service de gestion des utilisateurs.
 */
public class UtilisateurService {

    private UtilisateurDao utilisateurDao;

    public UtilisateurService() {
        this.utilisateurDao = new UtilisateurDao();
    }

    /**
     * Recupere tous les utilisateurs.
     *
     * @return la liste de tous les utilisateurs
     * @throws SQLException erreur technique lors de la recuperation
     */
    public List<Utilisateur> listerUtilisateurs() throws SQLException {
        return utilisateurDao.findAll();
    }

    /**
     * Recupere un utilisateur par son identifiant.
     *
     * @param id l'identifiant de l'utilisateur
     * @return l'utilisateur trouve, ou null si aucun resultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Utilisateur trouverUtilisateurParId(Integer id) throws SQLException {
        return utilisateurDao.findById(id);
    }

    /**
     * Cree un nouvel utilisateur (Pharmacien only).
     * L'utilisateur doit avoir son passwordHash deja defini.
     *
     * @param utilisateur l'utilisateur a creer (avec passwordHash)
     * @return true si la creation a reussi
     * @throws SQLException erreur technique lors de la creation
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean creerUtilisateur(Utilisateur utilisateur)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien("les utilisateurs");
        return utilisateurDao.create(utilisateur);
    }

    /**
     * Met a jour un utilisateur (Pharmacien only).
     * Le mot de passe n'est pas modifie par cette methode.
     *
     * @param utilisateur l'utilisateur a mettre a jour
     * @return true si la mise a jour a reussi
     * @throws SQLException erreur technique lors de la mise a jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean modifierUtilisateur(Utilisateur utilisateur)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien("les utilisateurs");
        return utilisateurDao.update(utilisateur);
    }

    /**
     * Reinitialise le mot de passe d'un utilisateur (Pharmacien only).
     *
     * @param utilisateurId l'identifiant de l'utilisateur
     * @param nouveauMotDePasse le nouveau mot de passe en clair
     * @return true si la reinitialisation a reussi
     * @throws SQLException erreur technique lors de la mise a jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean reinitialiserMotDePasse(Integer utilisateurId, String nouveauMotDePasse)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien("les utilisateurs");

        Utilisateur utilisateur = utilisateurDao.findById(utilisateurId);
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur introuvable: " + utilisateurId);
        }

        // Hash the new password
        String passwordHash = BCrypt.hashpw(nouveauMotDePasse, BCrypt.gensalt());
        utilisateur.setPasswordHash(passwordHash);

        return utilisateurDao.update(utilisateur);
    }

    /**
     * Supprime un utilisateur (Pharmacien only).
     *
     * @param id l'identifiant de l'utilisateur a supprimer
     * @return true si la suppression a reussi
     * @throws SQLException erreur technique lors de la suppression
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean supprimerUtilisateur(Integer id)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien("les utilisateurs");

        // Prevent deleting the currently logged-in user
        Utilisateur utilisateurCourant = SessionManager.getInstance().getUtilisateur();
        if (utilisateurCourant != null && utilisateurCourant.getId().equals(id)) {
            throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte");
        }

        return utilisateurDao.delete(id);
    }
}
