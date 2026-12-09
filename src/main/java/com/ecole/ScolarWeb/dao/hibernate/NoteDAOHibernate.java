package com.ecole.ScolarWeb.dao.hibernate;

import com.ecole.ScolarWeb.dao.NoteDAO;
import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Note;
import com.ecole.ScolarWeb.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NoteDAOHibernate implements NoteDAO {
    private final SessionFactory factory = HibernateUtil.getSessionFactory();

    @Override
    public List<Note> findByEtudiant(int etudiantId) {
        return HibernateSupport.lire(factory, "Erreur lors de la lecture des notes de l'étudiant", s ->
                s.createQuery("select n from Note n join fetch n.module where n.etudiant.id = :id "
                                + "order by n.module.code", Note.class)
                        .setParameter("id", etudiantId).getResultList());
    }

    @Override
    public List<Note> findByModule(int moduleId) {
        return HibernateSupport.lire(factory, "Erreur lors de la lecture des notes du module", s ->
                s.createQuery("select n from Note n join fetch n.etudiant where n.module.id = :id "
                                + "order by n.etudiant.id", Note.class)
                        .setParameter("id", moduleId).getResultList());
    }

    @Override
    public void saveAll(int moduleId, Map<Integer, BigDecimal> valeursParEtudiant) {
        if (valeursParEtudiant.isEmpty()) return;
        HibernateSupport.ecrire(factory, "Enregistrement des notes annulé (aucune note modifiée)", s -> {
            Map<Integer, Note> existantes = new HashMap<>();
            List<Note> trouvees = s.createQuery("select n from Note n where n.module.id = :module "
                            + "and n.etudiant.id in :etudiants", Note.class)
                    .setParameter("module", moduleId)
                    .setParameterList("etudiants", valeursParEtudiant.keySet())
                    .getResultList();
            for (Note note : trouvees) existantes.put(note.getEtudiant().getId(), note);

            Module module = s.getReference(Module.class, moduleId);
            for (Map.Entry<Integer, BigDecimal> entree : valeursParEtudiant.entrySet()) {
                Note note = existantes.get(entree.getKey());
                if (note == null) {
                    note = new Note();
                    note.setModule(module);
                    note.setEtudiant(s.getReference(Etudiant.class, entree.getKey()));
                    note.setValeur(entree.getValue());
                    s.persist(note);
                } else {
                    note.setValeur(entree.getValue());
                }
            }
            return null;
        });
    }
}
