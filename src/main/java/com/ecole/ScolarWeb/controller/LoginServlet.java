package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.DAOFactory;
import com.ecole.ScolarWeb.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VUE = "/WEB-INF/views/fragments/login.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("utilisateur") != null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        request.getRequestDispatcher(VUE).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String login = valeur(request, "login");
        String motDePasse = request.getParameter("motDePasse");
        if (motDePasse == null) {
            motDePasse = "";
        }

        String erreur;
        if (login.isEmpty() || motDePasse.isEmpty()) {
            erreur = "Veuillez saisir votre login et votre mot de passe.";
        } else {
            Optional<Utilisateur> opt = DAOFactory.getUtilisateurDAO().findByLogin(login);
            if (opt.isPresent() && PasswordUtil.verifier(motDePasse, opt.get().getMotDePasse())) {
                Utilisateur u = opt.get();
                u.setMotDePasse(null);                 // never keep the hash in the session
                HttpSession session = request.getSession();
                request.changeSessionId();             // new session id after login
                session.setAttribute("utilisateur", u);
                response.sendRedirect(request.getContextPath() + "/");   // Post/Redirect/Get
                return;
            }
            erreur = "Login ou mot de passe incorrect.";
        }

        request.setAttribute("erreur", erreur);
        request.setAttribute("login", login);          // redisplay what was typed (not the password)
        request.getRequestDispatcher(VUE).forward(request, response);
    }

    private static String valeur(HttpServletRequest request, String nom) {
        String v = request.getParameter(nom);
        return v == null ? "" : v.trim();
    }
}