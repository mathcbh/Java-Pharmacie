package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.AbstractEntity;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.dao.IDao;
import com.pharmacie.model.dao.IVerifiableDependances;
import com.pharmacie.util.SecurityUtils;

import java.sql.SQLException;
import java.util.List;

/**
 * Classe abstraite fournissant les opérations CRUD communes aux services.
 * Centralise la vérification des droits et la gestion des enregistrements liés.
 *
 * @param <T> le type d'entité géré par ce service
 */
public abstract class AbstractCrudService<T extends AbstractEntity> {

    protected IDao<T> dao;

    /**
     * Retourne le contexte de sécurité pour les vérifications de droits.
     *
     * @return le SecurityContext associé à ce service
     */
    protected abstract SecurityContext getContexteSecurite();

    /**
     * Crée une nouvelle entité (Pharmacien only).
     *
     * @param entite l'entité à créer
     * @return true si la création a réussi
     * @throws SQLException erreur technique lors de la création
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean creer(T entite) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());
        return dao.create(entite);
    }

    /**
     * Met à jour une entité (Pharmacien only).
     *
     * @param entite l'entité à mettre à jour
     * @return true si la mise à jour a réussi
     * @throws SQLException erreur technique lors de la mise à jour
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     */
    public boolean modifier(T entite) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());
        return dao.update(entite);
    }

    /**
     * Supprime une entité (Pharmacien only).
     * Vérifie qu'il n'y a pas d'enregistrements liés avant suppression.
     *
     * @param id l'identifiant de l'entité à supprimer
     * @return true si la suppression a réussi
     * @throws SQLException erreur technique lors de la suppression
     * @throws DroitsInsuffisantsException si l'utilisateur n'est pas Pharmacien
     * @throws EnregistrementsLiesException si l'entité a des enregistrements liés
     */
    public boolean supprimer(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());

        if (dao instanceof IVerifiableDependances) {
            String relatedRecords = ((IVerifiableDependances) dao).hasRelatedRecords(id);
            if (relatedRecords != null) {
                throw new EnregistrementsLiesException(relatedRecords);
            }
        }

        return dao.delete(id);
    }

    /**
     * Récupère toutes les entités.
     *
     * @return la liste de toutes les entités
     * @throws SQLException erreur technique lors de la récupération
     */
    public List<T> lister() throws SQLException {
        return dao.findAll();
    }

    /**
     * Récupère une entité par son identifiant.
     *
     * @param id l'identifiant de l'entité
     * @return l'entité trouvée, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public T trouverParId(Integer id) throws SQLException {
        return dao.findById(id);
    }
}
