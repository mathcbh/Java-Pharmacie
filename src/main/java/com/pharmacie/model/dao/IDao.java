package com.pharmacie.model.dao;

import com.pharmacie.model.AbstractEntity;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface générique pour les opérations CRUD.
 * La borne {@code <T extends AbstractEntity>} restreint T aux entités du domaine (slide 12 - bornes de variables de type).
 */
public interface IDao<T extends AbstractEntity> {

    /**
     * Insère une nouvelle entité dans la base de données.
     *
     * @return true si succès complet, false si échec (nécessite rollback)
     * @throws SQLException erreur technique lors de l'insertion
     */
    boolean creer(T entite) throws SQLException;

    /**
     * Récupère une entité par son identifiant.
     *
     * @return l'entité trouvée, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    T trouverParId(Integer id) throws SQLException;

    /**
     * Récupère toutes les entités.
     *
     * @return la liste de toutes les entités
     * @throws SQLException erreur technique lors de la récupération
     */
    List<T> listerTous() throws SQLException;

    /**
     * Met à jour une entité existante.
     *
     * @return true si succès complet, false si échec (nécessite rollback)
     * @throws SQLException erreur technique lors de la mise à jour
     */
    boolean modifier(T entite) throws SQLException;

    /**
     * Supprime une entité par son identifiant.
     *
     * @return true si succès complet, false si échec (nécessite rollback)
     * @throws SQLException erreur technique lors de la suppression
     */
    boolean supprimer(Integer id) throws SQLException;

    /**
     * Vérifie si l'entité a des enregistrements liés empêchant la suppression.
     *
     * @param id l'identifiant de l'entité
     * @return description des dépendances trouvées, ou null si aucune
     * @throws SQLException erreur technique lors de la vérification
     */
    String aEnregistrementsLies(Integer id) throws SQLException;
}
