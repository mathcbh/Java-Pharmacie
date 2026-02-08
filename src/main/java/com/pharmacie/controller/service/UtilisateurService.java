package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.SecurityContext;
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
public class UtilisateurService extends AbstractCrudService<Utilisateur> implements IUtilisateurService {

    public UtilisateurService() {
        this.dao = new UtilisateurDao();
    }

    @Override
    protected SecurityContext getContexteSecurite() {
        return SecurityContext.UTILISATEURS;
    }

    /**
     * Supprime un utilisateur (Pharmacien only).
     * Vérifie que l'utilisateur ne supprime pas son propre compte.
     */
    @Override
    public boolean supprimer(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());

        Utilisateur utilisateurCourant = SessionManager.getInstance().getUtilisateur();
        if (utilisateurCourant != null && utilisateurCourant.getId().equals(id)) {
            throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte");
        }

        return dao.delete(id);
    }

    /**
     * Récupère tous les utilisateurs.
     * Délègue à {@link AbstractCrudService#lister()}.
     */
    public List<Utilisateur> listerUtilisateurs() throws SQLException {
        return lister();
    }

    /**
     * Récupère un utilisateur par son identifiant.
     * Délègue à {@link AbstractCrudService#trouverParId(Integer)}.
     */
    public Utilisateur trouverUtilisateurParId(Integer id) throws SQLException {
        return trouverParId(id);
    }

    /**
     * Crée un nouvel utilisateur (Pharmacien only).
     * Délègue à {@link AbstractCrudService#creer(com.pharmacie.model.AbstractEntity)}.
     */
    public boolean creerUtilisateur(Utilisateur utilisateur)
            throws SQLException, DroitsInsuffisantsException {
        return creer(utilisateur);
    }

    /**
     * Met à jour un utilisateur (Pharmacien only).
     * Délègue à {@link AbstractCrudService#modifier(com.pharmacie.model.AbstractEntity)}.
     */
    public boolean modifierUtilisateur(Utilisateur utilisateur)
            throws SQLException, DroitsInsuffisantsException {
        return modifier(utilisateur);
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur (Pharmacien only).
     *
     * @param utilisateurId l'identifiant de l'utilisateur
     * @param nouveauMotDePasse le nouveau mot de passe en clair
     * @return true si la réinitialisation a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean reinitialiserMotDePasse(Integer utilisateurId, String nouveauMotDePasse)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());

        Utilisateur utilisateur = dao.findById(utilisateurId);
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur introuvable: " + utilisateurId);
        }

        String passwordHash = BCrypt.hashpw(nouveauMotDePasse, BCrypt.gensalt());
        utilisateur.setPasswordHash(passwordHash);

        return dao.update(utilisateur);
    }

    /**
     * Supprime un utilisateur (Pharmacien only).
     * Délègue à {@link #supprimer(Integer)}.
     */
    public boolean supprimerUtilisateur(Integer id)
            throws SQLException, DroitsInsuffisantsException {
        try {
            return supprimer(id);
        } catch (EnregistrementsLiesException e) {
            // Ne se produit pas car UtilisateurDao.hasRelatedRecords() retourne null
            throw new SQLException(e);
        }
    }
}
