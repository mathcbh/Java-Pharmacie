package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.dao.MedicamentDao;

import java.sql.SQLException;
import java.util.List;

/**
 * Service de gestion des médicaments.
 */
public class MedicamentService extends AbstractCrudService<Medicament> implements IMedicamentService {

    public MedicamentService() {
        this.dao = new MedicamentDao();
    }

    @Override
    protected SecurityContext getContexteSecurite() {
        return SecurityContext.MEDICAMENTS;
    }

    /**
     * Crée un nouveau médicament (Pharmacien only).
     * Délègue à {@link AbstractCrudService#creer(com.pharmacie.model.AbstractEntity)}.
     */
    public boolean creerMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException {
        return creer(medicament);
    }

    /**
     * Met à jour un médicament (Pharmacien only).
     * Délègue à {@link AbstractCrudService#modifier(com.pharmacie.model.AbstractEntity)}.
     */
    public boolean modifierMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException {
        return modifier(medicament);
    }

    /**
     * Supprime un médicament (Pharmacien only).
     * Délègue à {@link AbstractCrudService#supprimer(Integer)}.
     */
    public boolean supprimerMedicament(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        return supprimer(id);
    }

    /**
     * Récupère tous les médicaments.
     * Délègue à {@link AbstractCrudService#lister()}.
     */
    public List<Medicament> listerMedicaments() throws SQLException {
        return lister();
    }

    /**
     * Récupère un médicament par son identifiant.
     * Délègue à {@link AbstractCrudService#trouverParId(Integer)}.
     */
    public Medicament trouverMedicamentParId(Integer id) throws SQLException {
        return trouverParId(id);
    }
}
