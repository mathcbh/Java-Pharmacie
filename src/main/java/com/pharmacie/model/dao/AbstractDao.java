package com.pharmacie.model.dao;

import com.pharmacie.model.AbstractEntity;
import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;

/**
 * Classe abstraite de base pour tous les DAOs.
 * Factorise le champ connexion commun à tous les DAOs (slide 3 - partage de descriptions communes).
 * Combine héritage de classe et implémentation d'interface (slide 11).
 */
public abstract class AbstractDao<T extends AbstractEntity> implements IDao<T> {

    protected Connection connexion;

    public AbstractDao() {
        this.connexion = DatabaseConnection.getInstance().getConnexion();
    }
}
