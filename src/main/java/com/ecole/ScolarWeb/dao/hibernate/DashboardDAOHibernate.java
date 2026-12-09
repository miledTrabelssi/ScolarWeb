package com.ecole.ScolarWeb.dao.hibernate;

import com.ecole.ScolarWeb.dao.DashboardDAO;
import com.ecole.ScolarWeb.model.DashboardFiliereStat;
import com.ecole.ScolarWeb.model.DashboardModuleStat;
import com.ecole.ScolarWeb.model.DashboardTopEtudiant;
import com.ecole.ScolarWeb.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Hibernate implementation for the optional Part A dashboard. */
public class DashboardDAOHibernate implements DashboardDAO {
    private final SessionFactory factory = HibernateUtil.getSessionFactory();

    @Override
    public List<DashboardFiliereStat> compterEtudiantsParFiliere() {
        return HibernateSupport.lire(factory, "Erreur lors du comptage des étudiants par filière", s -> {
            List<Object[]> rows = s.createQuery("select f.code, f.libelle, count(e.id) "
                    + "from Filiere f left join f.etudiants e group by f.id, f.code, f.libelle order by f.code",
                    Object[].class).getResultList();
            List<DashboardFiliereStat> resultat = new ArrayList<>();
            for (Object[] row : rows) {
                resultat.add(new DashboardFiliereStat((String) row[0], (String) row[1], ((Number) row[2]).longValue()));
            }
            return resultat;
        });
    }

    @Override
    public List<DashboardModuleStat> tauxReussiteParModule() {
        return HibernateSupport.lire(factory, "Erreur lors du calcul du taux de réussite par module", s -> {
            List<Object[]> rows = s.createQuery("select m.code, m.intitule, count(n.id), "
                    + "sum(case when n.valeur >= 10 then 1 else 0 end) "
                    + "from Module m left join m.notes n group by m.id, m.code, m.intitule order by m.code",
                    Object[].class).getResultList();
            List<DashboardModuleStat> resultat = new ArrayList<>();
            for (Object[] row : rows) {
                long total = ((Number) row[2]).longValue();
                long admis = ((Number) row[3]).longValue();
                resultat.add(new DashboardModuleStat((String) row[0], (String) row[1], total, admis));
            }
            return resultat;
        });
    }

    @Override
    public List<DashboardTopEtudiant> topCinqMoyennes() {
        return HibernateSupport.lire(factory, "Erreur lors du calcul des meilleures moyennes", s -> {
            String hql = "select e.matricule, e.nom, e.prenom, e.filiere.code, "
                    + "sum(n.valeur * m.coefficient) / sum(m.coefficient), count(distinct m.id), "
                    + "(select count(mf.id) from Module mf where mf.filiere.id = e.filiere.id) "
                    + "from Etudiant e join e.notes n join n.module m "
                    + "where m.filiere.id = e.filiere.id "
                    + "group by e.id, e.matricule, e.nom, e.prenom, e.filiere.id, e.filiere.code "
                    + "order by sum(n.valeur * m.coefficient) / sum(m.coefficient) desc, e.nom, e.prenom";
            List<Object[]> rows = s.createQuery(hql, Object[].class).setMaxResults(5).getResultList();
            List<DashboardTopEtudiant> resultat = new ArrayList<>();
            for (Object[] row : rows) {
                BigDecimal moyenne = row[4] instanceof BigDecimal bd
                        ? bd : BigDecimal.valueOf(((Number) row[4]).doubleValue());
                resultat.add(new DashboardTopEtudiant((String) row[0], (String) row[1], (String) row[2],
                        (String) row[3], moyenne.setScale(2, RoundingMode.HALF_UP),
                        ((Number) row[5]).longValue(), ((Number) row[6]).longValue()));
            }
            return resultat;
        });
    }
}
