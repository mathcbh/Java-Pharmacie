package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.exception.EnregistrementsLiesException;
import com.pharmacie.model.AbstractEntity;
import com.pharmacie.model.SecurityContext;
import com.pharmacie.model.dao.IDao;
import com.pharmacie.util.SecurityUtils;

import java.sql.SQLException;
import java.util.List;

/**
 * CRUD générique avec vérification des droits Pharmacien.
 */
public abstract class AbstractCrudService<T extends AbstractEntity> {

    protected IDao<T> dao;

    protected abstract SecurityContext getContexteSecurite();

    public boolean creer(T entite) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());
        return dao.creer(entite);
    }

    public boolean modifier(T entite) throws SQLException, DroitsInsuffisantsException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());
        return dao.modifier(entite);
    }

    /**
     * Vérifie l'absence d'enregistrements liés avant suppression.
     * @throws EnregistrementsLiesException si l'entité a des dépendances
     */
    public boolean supprimer(Integer id)
            throws SQLException, DroitsInsuffisantsException, EnregistrementsLiesException {
        SecurityUtils.verifierDroitsPharmacien(getContexteSecurite());

        String relatedRecords = dao.aEnregistrementsLies(id);
        if (relatedRecords != null) {
            throw new EnregistrementsLiesException(relatedRecords);
        }

        return dao.supprimer(id);
    }

    public List<T> lister() throws SQLException {
        return dao.listerTous();
    }

    public T trouverParId(Integer id) throws SQLException {
        return dao.trouverParId(id);
    }
}
