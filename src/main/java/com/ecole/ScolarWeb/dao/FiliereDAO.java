package com.ecole.ScolarWeb.dao;

import com.ecole.ScolarWeb.model.Filiere;
import java.util.List;
import java.util.Optional;

public interface FiliereDAO {
    List<Filiere> findAll();
    Optional<Filiere> findById(int id);
    Filiere save(Filiere f);                   // insert if id == 0, update otherwise
    boolean delete(int id);
    boolean codeExiste(String code, int idExclu);
    boolean aDesEtudiants(int filiereId);      // RG9
    boolean aDesModules(int filiereId);
}