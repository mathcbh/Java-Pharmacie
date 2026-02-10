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
public class MedicamentService extends AbstractCrudService<Medicament> {

    public MedicamentService() {
        this.dao = new MedicamentDao();
    }

    @Override
    protected SecurityContext getContexteSecurite() {
        return SecurityContext.MEDICAMENTS;
    }

    public boolean creerMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException {
        return creer(medicament);
    }

    public boolean modifierMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException {
        return modifier(medicament);
    }

    public boolean supprimerMedicament(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        return supprimer(id);
    }

    public List<Medicament> listerMedicaments() throws SQLException {
        return lister();
    }

    public Medicament trouverMedicamentParId(Integer id) throws SQLException {
        return trouverParId(id);
    }
}
