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
public class UtilisateurService extends AbstractCrudService<Utilisateur> {

    public UtilisateurService() {
        this.dao = new UtilisateurDao();
    }

    @Override
    protected SecurityContext getContexteSecurite() {
        return SecurityContext.UTILISATEURS;
    }

    /** Empêche la suppression de son propre compte. */
    @Override
    public boolean supprimer(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());

        Utilisateur utilisateurCourant = SessionManager.obtenirInstance().getUtilisateur();
        if (utilisateurCourant != null && utilisateurCourant.getId().equals(id)) {
            throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte");
        }

        return dao.supprimer(id);
    }

    public List<Utilisateur> listerUtilisateurs() throws SQLException {
        return lister();
    }

    public Utilisateur trouverUtilisateurParId(Integer id) throws SQLException {
        return trouverParId(id);
    }

    public boolean creerUtilisateur(Utilisateur utilisateur)
            throws SQLException, DroitsInsuffisantsException {
        return creer(utilisateur);
    }

    public boolean modifierUtilisateur(Utilisateur utilisateur)
            throws SQLException, DroitsInsuffisantsException {
        return modifier(utilisateur);
    }

    /** Hache le nouveau mot de passe via BCrypt avant mise à jour. */
    public boolean reinitialiserMotDePasse(Integer utilisateurId, String nouveauMotDePasse)
            throws SQLException, DroitsInsuffisantsException {

        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());

        Utilisateur utilisateur = dao.trouverParId(utilisateurId);
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur introuvable: " + utilisateurId);
        }

        String passwordHash = BCrypt.hashpw(nouveauMotDePasse, BCrypt.gensalt());
        utilisateur.setPasswordHash(passwordHash);

        return dao.modifier(utilisateur);
    }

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
