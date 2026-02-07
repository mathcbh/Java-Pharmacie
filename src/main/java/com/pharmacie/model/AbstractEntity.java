package com.pharmacie.model;

/**
 * Classe abstraite de base pour toutes les entités du modèle.
 * Fournit l'identifiant unique commun à toutes les entités.
 */
public abstract class AbstractEntity {

    protected Integer id;

    /**
     * Constructeur par défaut
     */
    public AbstractEntity() {
    }

    /**
     * Constructeur avec ID
     * @param id l'identifiant de l'entité
     */
    public AbstractEntity(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        AbstractEntity other = (AbstractEntity) obj;
        if (id == null) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + "}";
    }
}
