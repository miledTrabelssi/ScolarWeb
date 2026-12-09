package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.DAOFactory;
import com.ecole.ScolarWeb.util.Flash;
import com.ecole.ScolarWeb.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/mot-de-passe")
public class MotDePasseServlet extends HttpServlet {
    private static final String VUE = "/WEB-INF/views/profil/mot-de-passe.jsp";
    private static final int LONGUEUR_MIN = 8;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(VUE).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur sessionUser = (Utilisateur) request.getSession().getAttribute("utilisateur");
        String actuel = valeur(request, "motDePasseActuel");
        String nouveau = valeur(request, "nouveauMotDePasse");
        String confirmation = valeur(request, "confirmation");
        Map<String, String> erreurs = new LinkedHashMap<>();

        Optional<Utilisateur> compte = DAOFactory.getUtilisateurDAO().findById(sessionUser.getId());
        if (compte.isEmpty() || !PasswordUtil.verifier(actuel, compte.get().getMotDePasse())) {
            erreurs.put("motDePasseActuel", "Le mot de passe actuel est incorrect.");
        }
        if (nouveau.length() < LONGUEUR_MIN) {
            erreurs.put("nouveauMotDePasse", "Le nouveau mot de passe doit contenir au moins 8 caractères.");
        } else if (nouveau.equals(actuel)) {
            erreurs.put("nouveauMotDePasse", "Choisissez un mot de passe différent de l'ancien.");
        }
        if (!nouveau.equals(confirmation)) {
            erreurs.put("confirmation", "La confirmation ne correspond pas au nouveau mot de passe.");
        }

        if (!erreurs.isEmpty()) {
            request.setAttribute("erreurs", erreurs);
            request.getRequestDispatcher(VUE).forward(request, response);
            return;
        }

        DAOFactory.getUtilisateurDAO().updateMotDePasse(sessionUser.getId(), PasswordUtil.hasher(nouveau));
        Flash.succes(request, "Votre mot de passe a été modifié.");
        response.sendRedirect(request.getContextPath() + "/mot-de-passe");
    }

    private static String valeur(HttpServletRequest request, String nom) {
        String v = request.getParameter(nom);
        return v == null ? "" : v;
    }
}
