package com.ecole.ScolarWeb.util;

import com.ecole.ScolarWeb.dao.*;
import com.ecole.ScolarWeb.dao.jdbc.*;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DAOFactory implements ServletContextListener {

    private static String impl = "jdbc";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String valeur = sce.getServletContext().getInitParameter("dao.impl");
        if (valeur != null) {
            impl = valeur.trim();
        }
        System.out.println("[ScolarWeb] Couche DAO utilisée : " + impl);
    }

    public static UtilisateurDAO getUtilisateurDAO() {
        return switch (impl) {
            case "jdbc" -> new UtilisateurDAOJdbc();
            // case "hibernate" -> new UtilisateurDAOHibernate();   // Part B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static FiliereDAO getFiliereDAO() {
        return switch (impl) {
            case "jdbc" -> new FiliereDAOJdbc();
            // case "hibernate" -> new FiliereDAOHibernate();       // Part B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static EtudiantDAO getEtudiantDAO() {
        return switch (impl) {
            case "jdbc" -> new EtudiantDAOJdbc();
            // case "hibernate" -> new EtudiantDAOHibernate();      // Part B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static ModuleDAO getModuleDAO() {
        return switch (impl) {
            case "jdbc" -> new ModuleDAOJdbc();
            // case "hibernate" -> new ModuleDAOHibernate();        // Part B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static NoteDAO getNoteDAO() {
        return switch (impl) {
            case "jdbc" -> new NoteDAOJdbc();
            // case "hibernate" -> new NoteDAOHibernate();          // Part B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static DashboardDAO getDashboardDAO() {
        return switch (impl) {
            case "jdbc" -> new DashboardDAOJdbc();
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }
}
