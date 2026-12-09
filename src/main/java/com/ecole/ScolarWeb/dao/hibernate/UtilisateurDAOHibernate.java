package com.ecole.ScolarWeb.dao.hibernate;

import com.ecole.ScolarWeb.dao.UtilisateurDAO;
import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class UtilisateurDAOHibernate implements UtilisateurDAO {
    private final SessionFactory factory = HibernateUtil.getSessionFactory();

    @Override
    public Optional<Utilisateur> findByLogin(String login) {
        return HibernateSupport.lire(factory, "Erreur lors de la recherche de l'utilisateur", s ->
                s.createQuery("from Utilisateur u where u.login = :login", Utilisateur.class)
                        .setParameter("login", login).uniqueResultOptional());
    }

    @Override
    public Optional<Utilisateur> findById(int id) {
        return HibernateSupport.lire(factory, "Erreur lors de la recherche de l'utilisateur", s ->
                Optional.ofNullable(s.find(Utilisateur.class, id)));
    }

    @Override
    public List<Utilisateur> findByRole(String role) {
        return HibernateSupport.lire(factory, "Erreur lors de la liste des utilisateurs", s ->
                s.createQuery("from Utilisateur u where u.role = :role order by u.nomComplet", Utilisateur.class)
                        .setParameter("role", role).getResultList());
    }

    @Override
    public boolean updateMotDePasse(int id, String nouveauHash) {
        return HibernateSupport.ecrire(factory, "Erreur lors du changement de mot de passe", s ->
                s.createMutationQuery("update Utilisateur u set u.motDePasse = :hash where u.id = :id")
                        .setParameter("hash", nouveauHash).setParameter("id", id).executeUpdate() == 1);
    }
}
