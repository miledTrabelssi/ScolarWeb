package com.ecole.ScolarWeb.dao;

import com.ecole.ScolarWeb.model.Module;
import java.util.List;
import java.util.Optional;

public interface ModuleDAO {
    List<Module> findAll();
    List<Module> findByFiliere(int filiereId);
    List<Module> findByEnseignant(int enseignantId);
    Optional<Module> findById(int id);
    Module save(Module m);                     // insert if id == 0, update otherwise
    boolean delete(int id);
    boolean codeExiste(String code, int idExclu);
    boolean aDesNotes(int moduleId);           // RG9
}