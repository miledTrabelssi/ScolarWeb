package com.ecole.ScolarWeb.dao.jdbc;

import com.ecole.ScolarWeb.dao.DAOException;
import com.ecole.ScolarWeb.dao.DashboardDAO;
import com.ecole.ScolarWeb.model.DashboardFiliereStat;
import com.ecole.ScolarWeb.model.DashboardModuleStat;
import com.ecole.ScolarWeb.model.DashboardTopEtudiant;
import com.ecole.ScolarWeb.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAOJdbc implements DashboardDAO {

    @Override
    public List<DashboardFiliereStat> compterEtudiantsParFiliere() {
        String sql = "SELECT f.code, f.libelle, COUNT(e.id) AS nombre "
                   + "FROM filiere f LEFT JOIN etudiant e ON e.filiere_id = f.id "
                   + "GROUP BY f.id, f.code, f.libelle ORDER BY f.code";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<DashboardFiliereStat> resultat = new ArrayList<>();
            while (rs.next()) {
                resultat.add(new DashboardFiliereStat(
                        rs.getString("code"), rs.getString("libelle"), rs.getLong("nombre")));
            }
            return resultat;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des étudiants par filière", e);
        }
    }

    @Override
    public List<DashboardModuleStat> tauxReussiteParModule() {
        String sql = "SELECT m.code, m.intitule, COUNT(n.id) AS total, "
                   + "COALESCE(SUM(CASE WHEN n.valeur >= 10 THEN 1 ELSE 0 END), 0) AS admis "
                   + "FROM module m LEFT JOIN note n ON n.module_id = m.id "
                   + "GROUP BY m.id, m.code, m.intitule ORDER BY m.code";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<DashboardModuleStat> resultat = new ArrayList<>();
            while (rs.next()) {
                resultat.add(new DashboardModuleStat(rs.getString("code"), rs.getString("intitule"),
                        rs.getLong("total"), rs.getLong("admis")));
            }
            return resultat;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul du taux de réussite par module", e);
        }
    }

    @Override
    public List<DashboardTopEtudiant> topCinqMoyennes() {
        String sql = "SELECT e.matricule, e.nom, e.prenom, f.code AS filiere_code, "
                   + "SUM(n.valeur * m.coefficient) / NULLIF(SUM(m.coefficient), 0) AS moyenne, "
                   + "COUNT(DISTINCT m.id) AS modules_notes, "
                   + "(SELECT COUNT(*) FROM module mf WHERE mf.filiere_id = e.filiere_id) AS modules_filiere "
                   + "FROM etudiant e JOIN filiere f ON f.id = e.filiere_id "
                   + "JOIN note n ON n.etudiant_id = e.id "
                   + "JOIN module m ON m.id = n.module_id AND m.filiere_id = e.filiere_id "
                   + "GROUP BY e.id, e.matricule, e.nom, e.prenom, f.code, e.filiere_id "
                   + "ORDER BY moyenne DESC, e.nom, e.prenom LIMIT 5";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<DashboardTopEtudiant> resultat = new ArrayList<>();
            while (rs.next()) {
                resultat.add(new DashboardTopEtudiant(rs.getString("matricule"), rs.getString("nom"),
                        rs.getString("prenom"), rs.getString("filiere_code"),
                        rs.getBigDecimal("moyenne").setScale(2, java.math.RoundingMode.HALF_UP),
                        rs.getLong("modules_notes"), rs.getLong("modules_filiere")));
            }
            return resultat;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul des meilleures moyennes", e);
        }
    }
}
