package com.pharmacie.model.dao;

import com.pharmacie.model.AbstractEntity;
import com.pharmacie.util.DatabaseConnection;

import java.sql.Connection;

/** Classe abstraite de base pour tous les DAOs, factorise la connexion. */
public abstract class AbstractDao<T extends AbstractEntity> implements IDao<T> {

    protected Connection connexion;

    public AbstractDao() {
        this.connexion = DatabaseConnection.obtenirInstance().getConnexion();
    }
}
