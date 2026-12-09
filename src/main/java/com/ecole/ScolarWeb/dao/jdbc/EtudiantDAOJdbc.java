package com.ecole.ScolarWeb.dao.jdbc;

import com.ecole.ScolarWeb.dao.DAOException;
import com.ecole.ScolarWeb.dao.EtudiantDAO;
import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EtudiantDAOJdbc implements EtudiantDAO {

    private static final String SELECT =
        "SELECT e.id, e.matricule, e.nom, e.prenom, e.email, e.date_naissance, "
      + "f.id AS f_id, f.code AS f_code, f.libelle AS f_libelle "
      + "FROM etudiant e JOIN filiere f ON e.filiere_id = f.id";

    @Override
    public List<Etudiant> rechercher(String motCle, Integer filiereId, int offset, int limite,
                                    String tri, String direction) {
        List<Object> params = new ArrayList<>();
        String colonne = switch (tri) {
            case "matricule" -> "e.matricule";
            case "prenom" -> "e.prenom";
            case "email" -> "e.email";
            case "filiere" -> "f.code";
            default -> "e.nom";
        };
        String sens = "desc".equalsIgnoreCase(direction) ? "DESC" : "ASC";
        String sql = SELECT + filtre(motCle, filiereId, params)
                   + " ORDER BY " + colonne + " " + sens + ", e.nom, e.prenom LIMIT ? OFFSET ?";
        params.add(limite);
        params.add(offset);
        return lister(sql, params);
    }

    @Override
    public long compter(String motCle, Integer filiereId) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM etudiant e" + filtre(motCle, filiereId, params);
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            lier(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des étudiants", e);
        }
    }

    @Override
    public List<Etudiant> findByFiliere(int filiereId) {
        String sql = SELECT + " WHERE e.filiere_id = ? ORDER BY e.nom, e.prenom";
        return lister(sql, List.of(filiereId));
    }

    @Override
    public Optional<Etudiant> findById(int id) {
        List<Etudiant> liste = lister(SELECT + " WHERE e.id = ?", List.of(id));
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public Etudiant save(Etudiant e) {
        try (Connection c = ConnectionFactory.getConnection()) {
            if (e.getId() == 0) {
                String sql = "INSERT INTO etudiant (matricule, nom, prenom, email, date_naissance, filiere_id) "
                           + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    remplir(ps, e);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            e.setId(keys.getInt(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE etudiant SET matricule = ?, nom = ?, prenom = ?, email = ?, "
                           + "date_naissance = ?, filiere_id = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    remplir(ps, e);
                    ps.setInt(7, e.getId());
                    ps.executeUpdate();
                }
            }
            return e;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de l'enregistrement de l'étudiant", ex);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM etudiant WHERE id = ?";     // notes are removed by ON DELETE CASCADE
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la suppression de l'étudiant", e);
        }
    }

    @Override
    public boolean matriculeExiste(String matricule, int idExclu) {
        return existe("SELECT COUNT(*) FROM etudiant WHERE matricule = ? AND id <> ?", matricule, idExclu);
    }

    @Override
    public boolean emailExiste(String email, int idExclu) {
        return existe("SELECT COUNT(*) FROM etudiant WHERE email = ? AND id <> ?", email, idExclu);
    }

    // ---------- helpers ----------

    /** Builds the WHERE clause; a null/blank filter is simply not added. */
    private static String filtre(String motCle, Integer filiereId, List<Object> params) {
        StringBuilder w = new StringBuilder(" WHERE 1 = 1");
        if (motCle != null && !motCle.isBlank()) {
            String motif = "%" + echapper(motCle.trim()) + "%";
            w.append(" AND (e.nom LIKE ? OR e.prenom LIKE ? OR e.matricule LIKE ?)");
            params.add(motif);
            params.add(motif);
            params.add(motif);
        }
        if (filiereId != null) {
            w.append(" AND e.filiere_id = ?");
            params.add(filiereId);
        }
        return w.toString();
    }

    /** A user typing % or _ must search for those characters, not use them as wildcards. */
    private static String echapper(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static void lier(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private static List<Etudiant> lister(String sql, List<Object> params) {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            lier(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Etudiant> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(map(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la lecture des étudiants", e);
        }
    }

    private static boolean existe(String sql, Object... params) {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            lier(ps, List.of(params));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors d'une vérification", e);
        }
    }

    private static void remplir(PreparedStatement ps, Etudiant e) throws SQLException {
        ps.setString(1, e.getMatricule());
        ps.setString(2, e.getNom());
        ps.setString(3, e.getPrenom());
        ps.setString(4, e.getEmail());
        if (e.getDateNaissance() == null) {
            ps.setNull(5, Types.DATE);
        } else {
            ps.setDate(5, Date.valueOf(e.getDateNaissance()));
        }
        ps.setInt(6, e.getFiliere().getId());
    }

    private static Etudiant map(ResultSet rs) throws SQLException {
        Filiere f = new Filiere();
        f.setId(rs.getInt("f_id"));
        f.setCode(rs.getString("f_code"));
        f.setLibelle(rs.getString("f_libelle"));

        Etudiant e = new Etudiant();
        e.setId(rs.getInt("id"));
        e.setMatricule(rs.getString("matricule"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setEmail(rs.getString("email"));
        Date d = rs.getDate("date_naissance");
        e.setDateNaissance(d == null ? null : d.toLocalDate());
        e.setFiliere(f);
        return e;
    }
    @Override
    public String prochainMatricule() {
        String sql = "SELECT MAX(CAST(SUBSTRING(matricule, 4) AS UNSIGNED)) FROM etudiant "
                   + "WHERE matricule REGEXP '^ETU[0-9]{5}$'";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("ETU%05d", rs.getLong(1) + 1);   // NULL reads as 0, so the first is ETU00001
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul du prochain matricule", e);
        }
    }
}
