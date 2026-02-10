package com.pharmacie.util;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Role;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.Utilisateur;

public class SecurityUtils {

    private static void verifierDroitsPharmacien(String contexte) throws DroitsInsuffisantsException {
        Utilisateur utilisateur = SessionManager.obtenirInstance().getUtilisateur();

        if (utilisateur == null) {
            throw new DroitsInsuffisantsException("Vous devez être connecté");
        }

        if (!Role.PHARMACIEN.name().equals(utilisateur.getRole())) {
            throw new DroitsInsuffisantsException("Seul un Pharmacien peut gérer " + contexte);
        }
    }

    public static void verifierDroitsPharmacien(SecurityContext contexte) throws DroitsInsuffisantsException {
        verifierDroitsPharmacien(contexte.getLabel());
    }

    public static boolean estPharmacien() {
        Utilisateur utilisateur = SessionManager.obtenirInstance().getUtilisateur();
        return utilisateur != null && Role.PHARMACIEN.name().equals(utilisateur.getRole());
    }
}
