package com.pharmacie.model.dao;

import com.pharmacie.model.AbstractEntity;

import java.sql.SQLException;
import java.util.List;

/** Interface générique pour les opérations CRUD. */
public interface IDao<T extends AbstractEntity> {

    /** @return true si succès, false si échec */
    boolean creer(T entite) throws SQLException;

    /** @return l'entité trouvée, ou null si aucun résultat */
    T trouverParId(Integer id) throws SQLException;

    List<T> listerTous() throws SQLException;

    /** @return true si succès, false si échec */
    boolean modifier(T entite) throws SQLException;

    /** @return true si succès, false si échec */
    boolean supprimer(Integer id) throws SQLException;

    /** @return description des dépendances trouvées, ou null si aucune */
    String aEnregistrementsLies(Integer id) throws SQLException;
}
