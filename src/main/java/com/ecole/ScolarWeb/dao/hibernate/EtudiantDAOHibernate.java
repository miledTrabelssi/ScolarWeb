package com.ecole.ScolarWeb.dao.hibernate;

import com.ecole.ScolarWeb.dao.EtudiantDAO;
import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EtudiantDAOHibernate implements EtudiantDAO {
    private static final Pattern MATRICULE = Pattern.compile("ETU([0-9]{5})");
    private final SessionFactory factory = HibernateUtil.getSessionFactory();

    @Override
    public List<Etudiant> rechercher(String motCle, Integer filiereId, int offset, int limite,
                                    String tri, String direction) {
        List<String> conditions = new ArrayList<>();
        if (motCle != null && !motCle.isBlank()) {
            conditions.add("(lower(e.nom) like :mc or lower(e.prenom) like :mc or lower(e.matricule) like :mc)");
        }
        if (filiereId != null) conditions.add("e.filiere.id = :fid");
        String where = conditions.isEmpty() ? "" : " where " + String.join(" and ", conditions);
        String colonne = switch (tri == null ? "nom" : tri) {
            case "matricule" -> "e.matricule";
            case "prenom" -> "e.prenom";
            case "email" -> "e.email";
            case "filiere" -> "e.filiere.code";
            default -> "e.nom";
        };
        String sens = "desc".equalsIgnoreCase(direction) ? "desc" : "asc";
        String hql = "select e from Etudiant e join fetch e.filiere" + where
                + " order by " + colonne + " " + sens + ", e.nom, e.prenom";
        return HibernateSupport.lire(factory, "Erreur lors de la recherche des étudiants", s -> {
            var query = s.createQuery(hql, Etudiant.class);
            if (motCle != null && !motCle.isBlank()) {
                query.setParameter("mc", "%" + motif(motCle) + "%");
            }
            if (filiereId != null) query.setParameter("fid", filiereId);
            return query.setFirstResult(Math.max(0, offset)).setMaxResults(Math.max(1, limite)).getResultList();
        });
    }

    @Override
    public long compter(String motCle, Integer filiereId) {
        List<String> conditions = new ArrayList<>();
        if (motCle != null && !motCle.isBlank()) {
            conditions.add("(lower(e.nom) like :mc or lower(e.prenom) like :mc or lower(e.matricule) like :mc)");
        }
        if (filiereId != null) conditions.add("e.filiere.id = :fid");
        String hql = "select count(e) from Etudiant e" +
                (conditions.isEmpty() ? "" : " where " + String.join(" and ", conditions));
        return HibernateSupport.lire(factory, "Erreur lors du comptage des étudiants", s -> {
            var query = s.createQuery(hql, Long.class);
            if (motCle != null && !motCle.isBlank()) query.setParameter("mc", "%" + motif(motCle) + "%");
            if (filiereId != null) query.setParameter("fid", filiereId);
            return query.getSingleResult();
        });
    }

    @Override
    public List<Etudiant> findByFiliere(int filiereId) {
        return HibernateSupport.lire(factory, "Erreur lors de la liste des étudiants de la filière", s ->
                s.createQuery("select e from Etudiant e join fetch e.filiere where e.filiere.id = :id "
                                + "order by e.nom, e.prenom", Etudiant.class)
                        .setParameter("id", filiereId).getResultList());
    }

    @Override
    public Optional<Etudiant> findById(int id) {
        return HibernateSupport.lire(factory, "Erreur lors de la recherche de l'étudiant", s ->
                s.createQuery("select e from Etudiant e join fetch e.filiere where e.id = :id", Etudiant.class)
                        .setParameter("id", id).uniqueResultOptional());
    }

    @Override
    public Etudiant save(Etudiant etudiant) {
        return HibernateSupport.ecrire(factory, "Erreur lors de l'enregistrement de l'étudiant", s -> {
            Filiere filiere = s.getReference(Filiere.class, etudiant.getFiliere().getId());
            if (etudiant.getId() == 0) {
                etudiant.setFiliere(filiere);
                s.persist(etudiant);
                return etudiant;
            }
            Etudiant managed = s.find(Etudiant.class, etudiant.getId());
            if (managed == null) throw new IllegalArgumentException("Étudiant introuvable : " + etudiant.getId());
            managed.setMatricule(etudiant.getMatricule());
            managed.setNom(etudiant.getNom());
            managed.setPrenom(etudiant.getPrenom());
            managed.setEmail(etudiant.getEmail());
            managed.setDateNaissance(etudiant.getDateNaissance());
            managed.setFiliere(filiere);
            return managed;
        });
    }

    @Override
    public boolean delete(int id) {
        return HibernateSupport.ecrire(factory, "Erreur lors de la suppression de l'étudiant", s -> {
            Etudiant etudiant = s.find(Etudiant.class, id);
            if (etudiant == null) return false;
            s.remove(etudiant);
            return true;
        });
    }

    @Override
    public boolean matriculeExiste(String matricule, int idExclu) {
        return HibernateSupport.lire(factory, "Erreur lors de la vérification du matricule", s ->
                s.createQuery("select count(e) from Etudiant e where e.matricule = :matricule and e.id <> :id",
                                Long.class)
                        .setParameter("matricule", matricule).setParameter("id", idExclu).getSingleResult() > 0);
    }

    @Override
    public boolean emailExiste(String email, int idExclu) {
        return HibernateSupport.lire(factory, "Erreur lors de la vérification de l'e-mail", s ->
                s.createQuery("select count(e) from Etudiant e where e.email = :email and e.id <> :id", Long.class)
                        .setParameter("email", email).setParameter("id", idExclu).getSingleResult() > 0);
    }

    @Override
    public String prochainMatricule() {
        return HibernateSupport.lire(factory, "Erreur lors du calcul du prochain matricule", s -> {
            int maximum = 0;
            for (String matricule : s.createQuery("select e.matricule from Etudiant e", String.class).getResultList()) {
                Matcher matcher = MATRICULE.matcher(matricule.trim());
                if (matcher.matches()) maximum = Math.max(maximum, Integer.parseInt(matcher.group(1)));
            }
            return String.format("ETU%05d", maximum + 1);
        });
    }

    private static String motif(String motCle) {
        return motCle.trim().toLowerCase();
    }
}
