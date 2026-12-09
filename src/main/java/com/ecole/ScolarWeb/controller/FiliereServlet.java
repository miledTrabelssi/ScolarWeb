package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.dao.FiliereDAO;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.util.DAOFactory;
import com.ecole.ScolarWeb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@WebServlet("/filieres")
public class FiliereServlet extends HttpServlet {

    private static final String LISTE = "/WEB-INF/views/filieres/liste.jsp";
    private static final String FORMULAIRE = "/WEB-INF/views/filieres/formulaire.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FiliereDAO dao = DAOFactory.getFiliereDAO();
        String action = request.getParameter("action");

        if ("nouveau".equals(action)) {
            request.setAttribute("filiere", new Filiere());
            request.getRequestDispatcher(FORMULAIRE).forward(request, response);

        } else if ("modifier".equals(action)) {
            Optional<Filiere> f = dao.findById(entier(request.getParameter("id")));
            if (f.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("filiere", f.get());
            request.getRequestDispatcher(FORMULAIRE).forward(request, response);

        } else {
            String tri = request.getParameter("tri");
            if (!"libelle".equals(tri)) tri = "code";
            String direction = "desc".equalsIgnoreCase(request.getParameter("direction")) ? "desc" : "asc";
            List<Filiere> filieres = dao.findAll();
            Comparator<Filiere> ordre = "libelle".equals(tri)
                    ? Comparator.comparing(Filiere::getLibelle, String.CASE_INSENSITIVE_ORDER)
                    : Comparator.comparing(Filiere::getCode, String.CASE_INSENSITIVE_ORDER);
            if ("desc".equals(direction)) ordre = ordre.reversed();
            filieres.sort(ordre);
            request.setAttribute("filieres", filieres);
            request.setAttribute("tri", tri);
            request.setAttribute("direction", direction);
            request.getRequestDispatcher(LISTE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FiliereDAO dao = DAOFactory.getFiliereDAO();
        String action = request.getParameter("action");

        if ("enregistrer".equals(action)) {
            enregistrer(request, response, dao);
        } else if ("supprimer".equals(action)) {
            supprimer(request, response, dao);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response, FiliereDAO dao)
            throws ServletException, IOException {
        int id = entier(request.getParameter("id"));
        String code = texte(request, "code");
        String libelle = texte(request, "libelle");

        if (id != 0 && dao.findById(id).isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Map<String, String> erreurs = new LinkedHashMap<>();
        if (code.isEmpty()) {
            erreurs.put("code", "Le code est obligatoire.");
        } else if (code.length() > 10) {
            erreurs.put("code", "Le code ne doit pas dépasser 10 caractères.");
        } else if (dao.codeExiste(code, id)) {
            erreurs.put("code", "Ce code existe déjà.");
        }
        if (libelle.isEmpty()) {
            erreurs.put("libelle", "Le libellé est obligatoire.");
        } else if (libelle.length() > 100) {
            erreurs.put("libelle", "Le libellé ne doit pas dépasser 100 caractères.");
        }

        Filiere f = new Filiere();
        f.setId(id);
        f.setCode(code);
        f.setLibelle(libelle);

        if (!erreurs.isEmpty()) {
            request.setAttribute("filiere", f);        // redisplay what was typed
            request.setAttribute("erreurs", erreurs);
            request.getRequestDispatcher(FORMULAIRE).forward(request, response);
            return;
        }

        dao.save(f);
        Flash.succes(request, "Filière « " + code + " » enregistrée.");
        response.sendRedirect(request.getContextPath() + "/filieres");   // Post/Redirect/Get
    }

    private void supprimer(HttpServletRequest request, HttpServletResponse response, FiliereDAO dao)
            throws IOException {
        int id = entier(request.getParameter("id"));
        Optional<Filiere> f = dao.findById(id);

        if (f.isEmpty()) {
            Flash.erreur(request, "Cette filière n'existe plus.");
        } else if (dao.aDesEtudiants(id)) {                               // RG9
            Flash.erreur(request, "Impossible de supprimer la filière « " + f.get().getCode()
                    + " » : elle contient des étudiants.");
        } else if (dao.aDesModules(id)) {
            Flash.erreur(request, "Impossible de supprimer la filière « " + f.get().getCode()
                    + " » : elle contient des modules.");
        } else {
            dao.delete(id);
            Flash.succes(request, "Filière « " + f.get().getCode() + " » supprimée.");
        }
        response.sendRedirect(request.getContextPath() + "/filieres");
    }

    private static String texte(HttpServletRequest request, String nom) {
        String v = request.getParameter(nom);
        return v == null ? "" : v.trim();
    }

    /** Parses an int, returns 0 if missing or invalid (0 = "no id"). */
    private static int entier(String valeur) {
        try {
            return valeur == null ? 0 : Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
