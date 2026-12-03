package com.ecole.ScolarWeb.dao;

import com.ecole.ScolarWeb.model.Utilisateur;
import java.util.List;
import java.util.Optional;

public interface UtilisateurDAO {
    Optional<Utilisateur> findByLogin(String login);
    Optional<Utilisateur> findById(int id);
    List<Utilisateur> findByRole(String role);   // e.g. teachers for the module form
    boolean updateMotDePasse(int id, String nouveauHash);   // F10
}