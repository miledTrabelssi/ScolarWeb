package com.ecole.ScolarWeb.dao.hibernate;

import com.ecole.ScolarWeb.dao.FiliereDAO;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class FiliereDAOHibernate implements FiliereDAO {
    private final SessionFactory factory = HibernateUtil.getSessionFactory();

    @Override
    public List<Filiere> findAll() {
        return HibernateSupport.lire(factory, "Erreur lors de la liste des filières",
                s -> s.createQuery("from Filiere f order by f.code", Filiere.class).getResultList());
    }

    @Override
    public Optional<Filiere> findById(int id) {
        return HibernateSupport.lire(factory, "Erreur lors de la recherche de la filière",
                s -> Optional.ofNullable(s.find(Filiere.class, id)));
    }

    @Override
    public Filiere save(Filiere filiere) {
        return HibernateSupport.ecrire(factory, "Erreur lors de l'enregistrement de la filière", s -> {
            if (filiere.getId() == 0) {
                s.persist(filiere);
                return filiere;
            }
            Filiere managed = s.find(Filiere.class, filiere.getId());
            if (managed == null) throw new IllegalArgumentException("Filière introuvable : " + filiere.getId());
            managed.setCode(filiere.getCode());
            managed.setLibelle(filiere.getLibelle());
            return managed;
        });
    }

    @Override
    public boolean delete(int id) {
        return HibernateSupport.ecrire(factory, "Erreur lors de la suppression de la filière", s -> {
            Filiere filiere = s.find(Filiere.class, id);
            if (filiere == null) return false;
            s.remove(filiere);
            return true;
        });
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        return HibernateSupport.lire(factory, "Erreur lors de la vérification du code de filière", s ->
                s.createQuery("select count(f) from Filiere f where f.code = :code and f.id <> :id",
                                Long.class)
                        .setParameter("code", code).setParameter("id", idExclu).getSingleResult() > 0);
    }

    @Override
    public boolean aDesEtudiants(int filiereId) {
        return HibernateSupport.lire(factory, "Erreur lors de la vérification des étudiants de la filière", s ->
                s.createQuery("select count(e) from Etudiant e where e.filiere.id = :id", Long.class)
                        .setParameter("id", filiereId).getSingleResult() > 0);
    }

    @Override
    public boolean aDesModules(int filiereId) {
        return HibernateSupport.lire(factory, "Erreur lors de la vérification des modules de la filière", s ->
                s.createQuery("select count(m) from Module m where m.filiere.id = :id", Long.class)
                        .setParameter("id", filiereId).getSingleResult() > 0);
    }
}
