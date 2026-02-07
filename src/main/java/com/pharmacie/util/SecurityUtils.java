package com.pharmacie.util;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Role;
import com.pharmacie.model.Utilisateur;

/**
 * Utilitaire de vérification des droits d'accès.
 */
public class SecurityUtils {

    /**
     * Vérifie que l'utilisateur courant est un Pharmacien.
     *
     * @param contexte le contexte pour le message d'erreur (ex: "les médicaments")
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public static void verifierDroitsPharmacien(String contexte) throws DroitsInsuffisantsException {
        Utilisateur utilisateur = SessionManager.getInstance().getUtilisateur();

        if (utilisateur == null) {
            throw new DroitsInsuffisantsException("Vous devez être connecté");
        }

        if (!Role.PHARMACIEN.name().equals(utilisateur.getRole())) {
            throw new DroitsInsuffisantsException("Seul un Pharmacien peut gérer " + contexte);
        }
    }
}
