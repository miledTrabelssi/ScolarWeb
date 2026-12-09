package com.ecole.ScolarWeb.dao.hibernate;

import com.ecole.ScolarWeb.dao.ModuleDAO;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class ModuleDAOHibernate implements ModuleDAO {
    private static final String AVEC_ASSOCIATIONS =
            "select m from Module m join fetch m.filiere left join fetch m.enseignant";
    private final SessionFactory factory = HibernateUtil.getSessionFactory();

    @Override
    public List<Module> findAll() {
        return HibernateSupport.lire(factory, "Erreur lors de la liste des modules", s ->
                s.createQuery(AVEC_ASSOCIATIONS + " order by m.filiere.code, m.code", Module.class)
                        .getResultList());
    }

    @Override
    public List<Module> findByFiliere(int filiereId) {
        return HibernateSupport.lire(factory, "Erreur lors de la liste des modules de la filière", s ->
                s.createQuery(AVEC_ASSOCIATIONS + " where m.filiere.id = :id order by m.code", Module.class)
                        .setParameter("id", filiereId).getResultList());
    }

    @Override
    public List<Module> findByEnseignant(int enseignantId) {
        return HibernateSupport.lire(factory, "Erreur lors de la liste des modules de l'enseignant", s ->
                s.createQuery(AVEC_ASSOCIATIONS + " where m.enseignant.id = :id order by m.code", Module.class)
                        .setParameter("id", enseignantId).getResultList());
    }

    @Override
    public Optional<Module> findById(int id) {
        return HibernateSupport.lire(factory, "Erreur lors de la recherche du module", s ->
                s.createQuery(AVEC_ASSOCIATIONS + " where m.id = :id", Module.class)
                        .setParameter("id", id).uniqueResultOptional());
    }

    @Override
    public Module save(Module module) {
        return HibernateSupport.ecrire(factory, "Erreur lors de l'enregistrement du module", s -> {
            Filiere filiere = s.getReference(Filiere.class, module.getFiliere().getId());
            Utilisateur enseignant = module.getEnseignant() == null
                    ? null : s.getReference(Utilisateur.class, module.getEnseignant().getId());
            if (module.getId() == 0) {
                module.setFiliere(filiere);
                module.setEnseignant(enseignant);
                s.persist(module);
                return module;
            }
            Module managed = s.find(Module.class, module.getId());
            if (managed == null) throw new IllegalArgumentException("Module introuvable : " + module.getId());
            managed.setCode(module.getCode());
            managed.setIntitule(module.getIntitule());
            managed.setCoefficient(module.getCoefficient());
            managed.setFiliere(filiere);
            managed.setEnseignant(enseignant);
            return managed;
        });
    }

    @Override
    public boolean delete(int id) {
        return HibernateSupport.ecrire(factory, "Erreur lors de la suppression du module", s -> {
            Module module = s.find(Module.class, id);
            if (module == null) return false;
            s.remove(module);
            return true;
        });
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        return HibernateSupport.lire(factory, "Erreur lors de la vérification du code module", s ->
                s.createQuery("select count(m) from Module m where m.code = :code and m.id <> :id", Long.class)
                        .setParameter("code", code).setParameter("id", idExclu).getSingleResult() > 0);
    }

    @Override
    public boolean aDesNotes(int moduleId) {
        return HibernateSupport.lire(factory, "Erreur lors de la vérification des notes du module", s ->
                s.createQuery("select count(n) from Note n where n.module.id = :id", Long.class)
                        .setParameter("id", moduleId).getSingleResult() > 0);
    }
}
