package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Medicament;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface pour le service de gestion des médicaments.
 */
public interface IMedicamentService {

    boolean creerMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException;

    boolean modifierMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException;

    boolean supprimerMedicament(Integer id) throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException;

    List<Medicament> listerMedicaments() throws SQLException;

    Medicament trouverMedicamentParId(Integer id) throws SQLException;
}
