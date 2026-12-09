package com.ecole.ScolarWeb.dao;

import com.ecole.ScolarWeb.model.Etudiant;
import java.util.List;
import java.util.Optional;

public interface EtudiantDAO {
    List<Etudiant> rechercher(String motCle, Integer filiereId, int offset, int limite,
                             String tri, String direction);
    long compter(String motCle, Integer filiereId);
    List<Etudiant> findByFiliere(int filiereId);
    Optional<Etudiant> findById(int id);
    Etudiant save(Etudiant e);                 // insert if id == 0, update otherwise
    boolean delete(int id);
    boolean matriculeExiste(String matricule, int idExclu);
    boolean emailExiste(String email, int idExclu);
    String prochainMatricule();
}
