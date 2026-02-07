package com.pharmacie.controller.service;

import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.dao.FournisseurDao;

import java.sql.SQLException;
import java.util.List;

/**
 * Service de gestion des fournisseurs.
 */
public class FournisseurService {

    private FournisseurDao fournisseurDao;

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
}
