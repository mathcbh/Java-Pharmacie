package com.pharmacie.model.dao;

import java.sql.SQLException;

/**
 * Interface pour les DAOs qui vérifient les dépendances avant suppression.
 * Séparée de IDao (Interface Segregation Principle) car seuls certains DAOs
 * ont besoin de cette vérification.
 */
public interface IVerifiableDependances {

    /**
     * Vérifie si l'entité a des enregistrements liés empêchant la suppression.
     *
     * @param id l'identifiant de l'entité
     * @return description des dépendances trouvées, ou null si aucune
     * @throws SQLException erreur technique lors de la vérification
     */
    String hasRelatedRecords(Integer id) throws SQLException;
}
