package com.ecole.ScolarWeb.dao.jdbc;

import com.ecole.ScolarWeb.dao.DAOException;
import com.ecole.ScolarWeb.dao.NoteDAO;
import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Note;
import com.ecole.ScolarWeb.util.ConnectionFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NoteDAOJdbc implements NoteDAO {

    /** Notes of a student, each with its module (code, title, coefficient) loaded. */
    @Override
    public List<Note> findByEtudiant(int etudiantId) {
        String sql = "SELECT n.id, n.valeur, n.date_saisie, "
                   + "m.id AS m_id, m.code AS m_code, m.intitule AS m_intitule, m.coefficient AS m_coef "
                   + "FROM note n JOIN module m ON n.module_id = m.id "
                   + "WHERE n.etudiant_id = ? ORDER BY m.code";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Note> liste = new ArrayList<>();
                while (rs.next()) {
                    Module m = new Module();
                    m.setId(rs.getInt("m_id"));
                    m.setCode(rs.getString("m_code"));
                    m.setIntitule(rs.getString("m_intitule"));
                    m.setCoefficient(rs.getInt("m_coef"));

                    Etudiant e = new Etudiant();
                    e.setId(etudiantId);

                    liste.add(note(rs, e, m));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la lecture des notes de l'étudiant", e);
        }
    }

    /** Notes of a module; each note carries only the student id (enough for the entry table). */
    @Override
    public List<Note> findByModule(int moduleId) {
        String sql = "SELECT id, valeur, date_saisie, etudiant_id FROM note WHERE module_id = ?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, moduleId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Note> liste = new ArrayList<>();
                while (rs.next()) {
                    Etudiant e = new Etudiant();
                    e.setId(rs.getInt("etudiant_id"));
                    Module m = new Module();
                    m.setId(moduleId);
                    liste.add(note(rs, e, m));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la lecture des notes du module", e);
        }
    }

    /** One connection, one transaction: either every grade is saved, or none. */
    @Override
    public void saveAll(int moduleId, Map<Integer, BigDecimal> valeursParEtudiant) {
        if (valeursParEtudiant.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO note (etudiant_id, module_id, valeur) VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE valeur = VALUES(valeur)";
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    for (Map.Entry<Integer, BigDecimal> e : valeursParEtudiant.entrySet()) {
                        ps.setInt(1, e.getKey());
                        ps.setInt(2, moduleId);
                        ps.setBigDecimal(3, e.getValue());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();                                   // nothing stays saved
                throw new DAOException("Enregistrement des notes annulé (aucune note modifiée)", ex);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de l'enregistrement des notes", e);
        }
    }

    private static Note note(ResultSet rs, Etudiant e, Module m) throws SQLException {
        Note n = new Note();
        n.setId(rs.getInt("id"));
        n.setValeur(rs.getBigDecimal("valeur"));
        Timestamp t = rs.getTimestamp("date_saisie");
        n.setDateSaisie(t == null ? null : t.toLocalDateTime());
        n.setEtudiant(e);
        n.setModule(m);
        return n;
    }
}