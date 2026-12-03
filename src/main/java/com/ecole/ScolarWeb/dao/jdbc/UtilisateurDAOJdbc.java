package com.ecole.ScolarWeb.dao.jdbc;

import com.ecole.ScolarWeb.dao.DAOException;
import com.ecole.ScolarWeb.dao.UtilisateurDAO;
import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAOJdbc implements UtilisateurDAO {

    private static final String COLONNES = "id, login, mot_de_passe, nom_complet, role";

    @Override
    public Optional<Utilisateur> findByLogin(String login) {
        String sql = "SELECT " + COLONNES + " FROM utilisateur WHERE login = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de l'utilisateur", e);
        }
    }

    @Override
    public Optional<Utilisateur> findById(int id) {
        String sql = "SELECT " + COLONNES + " FROM utilisateur WHERE id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de l'utilisateur", e);
        }
    }

    @Override
    public List<Utilisateur> findByRole(String role) {
        String sql = "SELECT " + COLONNES + " FROM utilisateur WHERE role = ? ORDER BY nom_complet";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                List<Utilisateur> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(map(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la liste des utilisateurs", e);
        }
    }

    @Override
    public boolean updateMotDePasse(int id, String nouveauHash) {
        String sql = "UPDATE utilisateur SET mot_de_passe = ? WHERE id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nouveauHash);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du changement de mot de passe", e);
        }
    }

    private static Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setNomComplet(rs.getString("nom_complet"));
        u.setRole(rs.getString("role"));
        return u;
    }
}