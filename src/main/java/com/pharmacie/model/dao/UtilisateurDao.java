package com.pharmacie.model.dao;

import com.pharmacie.model.Utilisateur;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des utilisateurs.
 */
public class UtilisateurDao extends AbstractDao<Utilisateur> {

    @Override
    public boolean creer(Utilisateur utilisateur) throws SQLException {
        String sql = "INSERT INTO utilisateur (login, password_hash, nom, prenom, role) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, utilisateur.getLogin());
            stmt.setString(2, utilisateur.getPasswordHash());
            stmt.setString(3, utilisateur.getNom());
            stmt.setString(4, utilisateur.getPrenom());
            stmt.setString(5, utilisateur.getRole());

            int lignesAffectees = stmt.executeUpdate();

            if (lignesAffectees != 1) {
                return false;
            }

            // Récupérer l'ID généré avec last_insert_rowid() pour SQLite
            try (Statement stmtId = connexion.createStatement();
                 ResultSet rsId = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rsId.next()) {
                    utilisateur.setId(rsId.getInt(1));
                }
            }

            return true;
        }
    }

    @Override
    public Utilisateur trouverParId(Integer id) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return ResultSetMapper.versUtilisateur(rs);
                }
                return null;
            }
        }
    }

    /**
     * Recherche un utilisateur par son login.
     *
     * @return l'utilisateur trouvé, ou null si aucun résultat
     * @throws SQLException erreur technique lors de la recherche
     */
    public Utilisateur trouverParLogin(String login) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE login = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, login);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return ResultSetMapper.versUtilisateur(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Utilisateur> listerTous() throws SQLException {
        String sql = "SELECT * FROM utilisateur ORDER BY nom, prenom";
        List<Utilisateur> utilisateurs = new ArrayList<Utilisateur>();

        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                utilisateurs.add(ResultSetMapper.versUtilisateur(rs));
            }
            return utilisateurs;
        }
    }

    @Override
    public boolean modifier(Utilisateur utilisateur) throws SQLException {
        String sql = "UPDATE utilisateur SET login = ?, password_hash = ?, nom = ?, prenom = ?, role = ? WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, utilisateur.getLogin());
            stmt.setString(2, utilisateur.getPasswordHash());
            stmt.setString(3, utilisateur.getNom());
            stmt.setString(4, utilisateur.getPrenom());
            stmt.setString(5, utilisateur.getRole());
            stmt.setInt(6, utilisateur.getId());

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    /**
     * Met à jour le mot de passe d'un utilisateur.
     *
     * @param id l'identifiant de l'utilisateur
     * @param passwordHash le nouveau hash du mot de passe
     * @throws SQLException erreur technique lors de la mise à jour
     */
    public void modifierMotDePasse(int id, String passwordHash) throws SQLException {
        String sql = "UPDATE utilisateur SET password_hash = ? WHERE id = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean supprimer(Integer id) throws SQLException {
        String sql = "DELETE FROM utilisateur WHERE id = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int lignesAffectees = stmt.executeUpdate();
            return lignesAffectees == 1;
        }
    }

    @Override
    public String aEnregistrementsLies(Integer id) throws SQLException {
        return null;
    }
}
