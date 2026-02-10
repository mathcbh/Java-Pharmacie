package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.dao.FournisseurDao;

import java.sql.SQLException;
import java.util.List;

/**
 * Service de gestion des fournisseurs.
 */
public class FournisseurService extends AbstractCrudService<Fournisseur> {

    public FournisseurService() {
        this.dao = new FournisseurDao();
    }

    @Override
    protected SecurityContext getContexteSecurite() {
        return SecurityContext.FOURNISSEURS;
    }

    public List<Fournisseur> listerFournisseurs() throws SQLException {
        return lister();
    }

    public Fournisseur trouverFournisseurParId(Integer id) throws SQLException {
        return trouverParId(id);
    }

    public boolean creerFournisseur(Fournisseur fournisseur)
            throws SQLException, DroitsInsuffisantsException {
        return creer(fournisseur);
    }

    public boolean modifierFournisseur(Fournisseur fournisseur)
            throws SQLException, DroitsInsuffisantsException {
        return modifier(fournisseur);
    }

    public boolean supprimerFournisseur(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        return supprimer(id);
    }
}
