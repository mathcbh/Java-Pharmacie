package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.dao.FournisseurDao;
import com.pharmacie.model.dao.IDao;
import com.pharmacie.util.SecurityUtils;

import java.sql.SQLException;
import java.util.List;

/**
 * Service de gestion des fournisseurs.
 */
public class FournisseurService {

    private IDao<Fournisseur> fournisseurDao;

    public FournisseurService() {
        this.fournisseurDao = new FournisseurDao();
    }

    /**
     * Recupere tous les fournisseurs.
     *
     * @return la liste de tous les fournisseurs
     * @throws SQLException erreur technique lors de la recuperation
     */
    public List<Fournisseur> listerFournisseurs() throws SQLException {
        return fournisseurDao.findAll();
    }

    /**
     * Recupere un fournisseur par son identifiant.
     *
     * @param id l'identifiant du fournisseur
     * @return le fournisseur trouve, ou null si aucun resultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Fournisseur trouverFournisseurParId(Integer id) throws SQLException {
        return fournisseurDao.findById(id);
    }

    /**
     * Crée un nouveau fournisseur (Pharmacien only).
     *
     * @param fournisseur le fournisseur à créer
     * @return true si la création a réussi
     * @throws SQLException erreur technique lors de la création
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean creerFournisseur(Fournisseur fournisseur)
            throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien("les fournisseurs");
        return fournisseurDao.create(fournisseur);
    }

    /**
     * Met à jour un fournisseur (Pharmacien only).
     *
     * @param fournisseur le fournisseur à mettre à jour
     * @return true si la mise à jour a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean modifierFournisseur(Fournisseur fournisseur)
            throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien("les fournisseurs");
        return fournisseurDao.update(fournisseur);
    }

    /**
     * Supprime un fournisseur (Pharmacien only).
     * Vérifie qu'il n'y a pas de commandes liées.
     *
     * @param id l'identifiant du fournisseur à supprimer
     * @return true si la suppression a réussi
     * @throws SQLException erreur technique lors de la suppression
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     * @throws EnregistrementsLiesException si le fournisseur a des commandes liées
     */
    public boolean supprimerFournisseur(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        SecurityUtils.verifierDroitsPharmacien("les fournisseurs");

        String relatedRecords = fournisseurDao.hasRelatedRecords(id);
        if (relatedRecords != null) {
            throw new EnregistrementsLiesException(
                "Ce fournisseur ne peut pas être supprimé car il a:\n" + relatedRecords);
        }

        return fournisseurDao.delete(id);
    }
}
