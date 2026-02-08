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
public class FournisseurService extends AbstractCrudService<Fournisseur> implements IFournisseurService {

    public FournisseurService() {
        this.dao = new FournisseurDao();
    }

    @Override
    protected SecurityContext getContexteSecurite() {
        return SecurityContext.FOURNISSEURS;
    }

    /**
     * Récupère tous les fournisseurs.
     * Délègue à {@link AbstractCrudService#lister()}.
     */
    public List<Fournisseur> listerFournisseurs() throws SQLException {
        return lister();
    }

    /**
     * Récupère un fournisseur par son identifiant.
     * Délègue à {@link AbstractCrudService#trouverParId(Integer)}.
     */
    public Fournisseur trouverFournisseurParId(Integer id) throws SQLException {
        return trouverParId(id);
    }

    /**
     * Crée un nouveau fournisseur (Pharmacien only).
     * Délègue à {@link AbstractCrudService#creer(com.pharmacie.model.AbstractEntity)}.
     */
    public boolean creerFournisseur(Fournisseur fournisseur)
            throws SQLException, DroitsInsuffisantsException {
        return creer(fournisseur);
    }

    /**
     * Met à jour un fournisseur (Pharmacien only).
     * Délègue à {@link AbstractCrudService#modifier(com.pharmacie.model.AbstractEntity)}.
     */
    public boolean modifierFournisseur(Fournisseur fournisseur)
            throws SQLException, DroitsInsuffisantsException {
        return modifier(fournisseur);
    }

    /**
     * Supprime un fournisseur (Pharmacien only).
     * Délègue à {@link AbstractCrudService#supprimer(Integer)}.
     */
    public boolean supprimerFournisseur(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        return supprimer(id);
    }
}
