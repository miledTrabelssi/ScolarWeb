package com.ecole.ScolarWeb.dao;

import com.ecole.ScolarWeb.model.Note;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface NoteDAO {
    List<Note> findByEtudiant(int etudiantId);   // each note with its module loaded
    List<Note> findByModule(int moduleId);
    /** Saves all grades of a module in ONE transaction (all or nothing).
     *  Key = student id, value = grade. Existing grades are updated, new ones created. */
    void saveAll(int moduleId, Map<Integer, BigDecimal> valeursParEtudiant);
}