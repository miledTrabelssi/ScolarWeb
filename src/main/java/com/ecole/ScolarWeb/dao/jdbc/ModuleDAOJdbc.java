package com.ecole.ScolarWeb.dao.jdbc;

import com.ecole.ScolarWeb.dao.DAOException;
import com.ecole.ScolarWeb.dao.ModuleDAO;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ModuleDAOJdbc implements ModuleDAO {

    private static final String SELECT =
        "SELECT m.id, m.code, m.intitule, m.coefficient, "
      + "f.id AS f_id, f.code AS f_code, f.libelle AS f_libelle, "
      + "u.id AS u_id, u.nom_complet AS u_nom "
      + "FROM module m "
      + "JOIN filiere f ON m.filiere_id = f.id "
      + "LEFT JOIN utilisateur u ON m.enseignant_id = u.id";     // teacher may be NULL

    @Override
    public List<Module> findAll() {
        return lister(SELECT + " ORDER BY f.code, m.code");
    }

    @Override
    public List<Module> findByFiliere(int filiereId) {
        return lister(SELECT + " WHERE m.filiere_id = ? ORDER BY m.code", filiereId);
    }

    @Override
    public List<Module> findByEnseignant(int enseignantId) {
        return lister(SELECT + " WHERE m.enseignant_id = ? ORDER BY m.code", enseignantId);
    }

    @Override
    public Optional<Module> findById(int id) {
        List<Module> liste = lister(SELECT + " WHERE m.id = ?", id);
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public Module save(Module m) {
        try (Connection c = ConnectionFactory.getConnection()) {
            if (m.getId() == 0) {
                String sql = "INSERT INTO module (code, intitule, coefficient, filiere_id, enseignant_id) "
                           + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    remplir(ps, m);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            m.setId(keys.getInt(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE module SET code = ?, intitule = ?, coefficient = ?, "
                           + "filiere_id = ?, enseignant_id = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    remplir(ps, m);
                    ps.setInt(6, m.getId());
                    ps.executeUpdate();
                }
            }
            return m;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'enregistrement du module", e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM module WHERE id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la suppression du module", e);
        }
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        return existe("SELECT COUNT(*) FROM module WHERE code = ? AND id <> ?", code, idExclu);
    }

    @Override
    public boolean aDesNotes(int moduleId) {
        return existe("SELECT COUNT(*) FROM note WHERE module_id = ?", moduleId);
    }

    // ---------- helpers ----------

    private static void remplir(PreparedStatement ps, Module m) throws SQLException {
        ps.setString(1, m.getCode());
        ps.setString(2, m.getIntitule());
        ps.setInt(3, m.getCoefficient());
        ps.setInt(4, m.getFiliere().getId());
        if (m.getEnseignant() == null) {
            ps.setNull(5, Types.INTEGER);
        } else {
            ps.setInt(5, m.getEnseignant().getId());
        }
    }

    private static List<Module> lister(String sql, Object... params) {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Module> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(map(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la lecture des modules", e);
        }
    }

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

    private static Module map(ResultSet rs) throws SQLException {
        Filiere f = new Filiere();
        f.setId(rs.getInt("f_id"));
        f.setCode(rs.getString("f_code"));
        f.setLibelle(rs.getString("f_libelle"));

        Module m = new Module();
        m.setId(rs.getInt("id"));
        m.setCode(rs.getString("code"));
        m.setIntitule(rs.getString("intitule"));
        m.setCoefficient(rs.getInt("coefficient"));
        m.setFiliere(f);

        int uid = rs.getInt("u_id");
        if (!rs.wasNull()) {                           // LEFT JOIN: no teacher = NULL
            Utilisateur u = new Utilisateur();
            u.setId(uid);
            u.setNomComplet(rs.getString("u_nom"));
            m.setEnseignant(u);
        }
        return m;
    }
}