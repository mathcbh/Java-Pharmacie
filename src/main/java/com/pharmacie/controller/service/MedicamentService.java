package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

/**
 * Service de gestion des médicaments.
 */
public class MedicamentService {

    private MedicamentDao medicamentDao;
    private SessionManager sessionManager;

    public MedicamentService() {
        this.medicamentDao = new MedicamentDao();
        this.sessionManager = SessionManager.getInstance();
    }

    /**
     * Vérifie que l'utilisateur courant est un Pharmacien.
     *
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    private void verifierDroitsPharmacien() throws DroitsInsuffisantsException {
        Utilisateur utilisateur = sessionManager.getUtilisateur();

        if (utilisateur == null) {
            throw new DroitsInsuffisantsException("Vous devez être connecté");
        }

        if (!utilisateur.getRole().equals("PHARMACIEN")) {
            throw new DroitsInsuffisantsException("Seul un Pharmacien peut gérer les médicaments");
        }
    }

    /**
     * Crée un nouveau médicament (Pharmacien only).
     *
     * @param medicament le médicament à créer
     * @return true si la création a réussi
     * @throws SQLException erreur technique lors de la création
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean creerMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException {
        verifierDroitsPharmacien();
        return medicamentDao.create(medicament);
    }

    /**
     * Met à jour un médicament (Pharmacien only).
     *
     * @param medicament le médicament à mettre à jour
     * @return true si la mise à jour a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean modifierMedicament(Medicament medicament) throws SQLException, DroitsInsuffisantsException {
        verifierDroitsPharmacien();
        return medicamentDao.update(medicament);
    }

    /**
     * Supprime un médicament (Pharmacien only).
     * Vérifie qu'il n'y a pas d'enregistrements liés.
     *
     * @param id l'identifiant du médicament à supprimer
     * @return true si la suppression a réussi
     * @throws SQLException erreur technique lors de la suppression
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     * @throws EnregistrementsLiesException si le médicament a des enregistrements liés
     */
    public boolean supprimerMedicament(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        verifierDroitsPharmacien();

        String relatedRecords = medicamentDao.hasRelatedRecords(id);
        if (relatedRecords != null) {
            throw new EnregistrementsLiesException(
                "Ce médicament ne peut pas être supprimé car il est utilisé dans:\n" + relatedRecords);
        }

        return medicamentDao.delete(id);
    }

    /**
     * Récupère tous les médicaments.
     *
     * @return la liste de tous les médicaments
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<Medicament> listerMedicaments() throws SQLException {
        return medicamentDao.findAll();
    }

    /**
     * Récupère un médicament par son identifiant.
     *
     * @param id l'identifiant du médicament
     * @return le médicament trouvé, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Medicament trouverMedicamentParId(Integer id) throws SQLException {
        return medicamentDao.findById(id);
    }
}
