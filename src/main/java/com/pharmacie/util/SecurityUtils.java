package com.pharmacie.util;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Role;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.Utilisateur;

/**
 * Utilitaire de vérification des droits d'accès.
 */
public class SecurityUtils {

    /**
     * Vérifie que l'utilisateur courant est un Pharmacien.
     * Méthode interne appelée par la surcharge type-safe.
     *
     * @param contexte le contexte pour le message d'erreur (ex: "les médicaments")
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    private static void verifierDroitsPharmacien(String contexte) throws DroitsInsuffisantsException {
        Utilisateur utilisateur = SessionManager.obtenirInstance().getUtilisateur();

        if (utilisateur == null) {
            throw new DroitsInsuffisantsException("Vous devez être connecté");
        }

        if (!Role.PHARMACIEN.name().equals(utilisateur.getRole())) {
            throw new DroitsInsuffisantsException("Seul un Pharmacien peut gérer " + contexte);
        }
    }

    /**
     * Vérifie que l'utilisateur courant est un Pharmacien.
     * Surcharge type-safe utilisant l'enum SecurityContext.
     *
     * @param contexte le contexte de sécurité
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public static void verifierDroitsPharmacien(SecurityContext contexte) throws DroitsInsuffisantsException {
        verifierDroitsPharmacien(contexte.getLabel());
    }

    /**
     * Vérifie si l'utilisateur courant est un Pharmacien.
     *
     * @return true si l'utilisateur connecté a le rôle PHARMACIEN
     */
    public static boolean estPharmacien() {
        Utilisateur utilisateur = SessionManager.obtenirInstance().getUtilisateur();
        return utilisateur != null && Role.PHARMACIEN.name().equals(utilisateur.getRole());
    }
}
