package com.ecole.ScolarWeb.dao.jdbc;

import com.ecole.ScolarWeb.dao.DAOException;
import com.ecole.ScolarWeb.dao.FiliereDAO;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FiliereDAOJdbc implements FiliereDAO {

    @Override
    public List<Filiere> findAll() {
        String sql = "SELECT id, code, libelle FROM filiere ORDER BY code";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Filiere> liste = new ArrayList<>();
            while (rs.next()) {
                liste.add(map(rs));
            }
            return liste;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la liste des filières", e);
        }
    }

    @Override
    public Optional<Filiere> findById(int id) {
        String sql = "SELECT id, code, libelle FROM filiere WHERE id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de la filière", e);
        }
    }

    @Override
    public Filiere save(Filiere f) {
        try (Connection c = ConnectionFactory.getConnection()) {
            if (f.getId() == 0) {
                String sql = "INSERT INTO filiere (code, libelle) VALUES (?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, f.getCode());
                    ps.setString(2, f.getLibelle());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            f.setId(keys.getInt(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE filiere SET code = ?, libelle = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, f.getCode());
                    ps.setString(2, f.getLibelle());
                    ps.setInt(3, f.getId());
                    ps.executeUpdate();
                }
            }
            return f;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'enregistrement de la filière", e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM filiere WHERE id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la suppression de la filière", e);
        }
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        return existe("SELECT COUNT(*) FROM filiere WHERE code = ? AND id <> ?", code, idExclu);
    }

    @Override
    public boolean aDesEtudiants(int filiereId) {
        return existe("SELECT COUNT(*) FROM etudiant WHERE filiere_id = ?", filiereId);
    }

    @Override
    public boolean aDesModules(int filiereId) {
        return existe("SELECT COUNT(*) FROM module WHERE filiere_id = ?", filiereId);
    }

    /** Runs a COUNT(*) query and returns true if the count is > 0. */
    private static boolean existe(String sql, Object... params) {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors d'une vérification", e);
        }
    }

    private static Filiere map(ResultSet rs) throws SQLException {
        Filiere f = new Filiere();
        f.setId(rs.getInt("id"));
        f.setCode(rs.getString("code"));
        f.setLibelle(rs.getString("libelle"));
        return f;
    }
}