package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Note;
import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.DAOFactory;
import com.ecole.ScolarWeb.util.CsvUtil;
import com.ecole.ScolarWeb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@WebServlet("/notes")
public class NoteServlet extends HttpServlet {

    private static final String CHOIX = "/WEB-INF/views/notes/choix.jsp";
    private static final String SAISIE = "/WEB-INF/views/notes/saisie.jsp";

    /** 1 or 2 digits, optionally followed by a dot and 1 or 2 digits (RG3). */
    private static final Pattern FORMAT_NOTE = Pattern.compile("\\d{1,2}(\\.\\d{1,2})?");
    private static final BigDecimal VINGT = new BigDecimal("20");

    // ---------- GET ----------

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int moduleId = entier(request.getParameter("module"));

        if (moduleId == 0) {                                         // no module: list my modules
            Utilisateur u = utilisateur(request);
            if (!"ENSEIGNANT".equals(u.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            request.setAttribute("modules", DAOFactory.getModuleDAO().findByEnseignant(u.getId()));
            request.getRequestDispatcher(CHOIX).forward(request, response);
            return;
        }

        if ("csv".equalsIgnoreCase(request.getParameter("export"))) {
            Optional<Module> module = DAOFactory.getModuleDAO().findById(moduleId);
            if (module.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            exporterCsv(response, module.get());
            return;
        }

        Module module = moduleAutorise(request, response, moduleId);   // RG4 for grade entry
        if (module == null) {
            return;
        }
        afficherSaisie(request, response, module, null, null);
    }

    private static void exporterCsv(HttpServletResponse response, Module module) throws IOException {
        List<Etudiant> etudiants = DAOFactory.getEtudiantDAO().findByFiliere(module.getFiliere().getId());
        Map<Integer, Note> notes = new HashMap<>();
        for (Note note : DAOFactory.getNoteDAO().findByModule(module.getId())) {
            notes.put(note.getEtudiant().getId(), note);
        }

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"notes-module-"
                + module.getId() + ".csv\"");
        PrintWriter out = response.getWriter();
        out.write('\uFEFF');
        CsvUtil.ligne(out, "Module", module.getCode(), module.getIntitule());
        CsvUtil.ligne(out, "Matricule", "Nom", "Prénom", "Note /20");
        for (Etudiant etudiant : etudiants) {
            Note note = notes.get(etudiant.getId());
            CsvUtil.ligne(out, etudiant.getMatricule(), etudiant.getNom(), etudiant.getPrenom(),
                    note == null ? "" : note.getValeur());
        }
        out.flush();
    }

    // ---------- POST ----------

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int moduleId = entier(request.getParameter("module"));
        Module module = moduleAutorise(request, response, moduleId);   // RG4, checked again on POST
        if (module == null) {
            return;
        }

        List<Etudiant> etudiants = DAOFactory.getEtudiantDAO().findByFiliere(module.getFiliere().getId());

        Map<Integer, String> saisies = new LinkedHashMap<>();           // what was typed, to redisplay
        Map<Integer, String> erreurs = new LinkedHashMap<>();
        Map<Integer, BigDecimal> valeurs = new LinkedHashMap<>();       // valid grades only

        for (Etudiant e : etudiants) {
            String brut = texte(request, "note_" + e.getId());
            saisies.put(e.getId(), brut);
            if (brut.isEmpty()) {
                continue;                                               // empty = no change
            }
            String normalise = brut.replace(',', '.');                  // "12,5" -> "12.5"
            if (!FORMAT_NOTE.matcher(normalise).matches()) {
                erreurs.put(e.getId(), "Note invalide : nombre de 0 à 20, 2 décimales au plus.");
                continue;
            }
            BigDecimal v = new BigDecimal(normalise);
            if (v.compareTo(VINGT) > 0) {
                erreurs.put(e.getId(), "La note doit être comprise entre 0 et 20.");
                continue;
            }
            valeurs.put(e.getId(), v.setScale(2));                      // pads to 2 decimals, never rounds
        }

        if (!erreurs.isEmpty()) {                                       // save nothing, show every error
            request.setAttribute("erreurGlobale",
                    "Aucune note n'a été enregistrée : corrigez les champs en erreur.");
            afficherSaisie(request, response, module, saisies, erreurs);
            return;
        }

        if (valeurs.isEmpty()) {
            Flash.succes(request, "Aucune note saisie : rien à enregistrer.");
        } else {
            DAOFactory.getNoteDAO().saveAll(module.getId(), valeurs);   // one transaction
            Flash.succes(request, valeurs.size() + " note(s) enregistrée(s) pour « " + module.getCode() + " ».");
        }
        response.sendRedirect(request.getContextPath() + "/notes?module=" + module.getId());   // Post/Redirect/Get
    }

    // ---------- helpers ----------

    /** Returns the module if it exists and the logged-in user is its teacher; otherwise sends 404/403 and returns null. */
    private Module moduleAutorise(HttpServletRequest request, HttpServletResponse response, int moduleId)
            throws IOException {
        Optional<Module> m = DAOFactory.getModuleDAO().findById(moduleId);
        if (m.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        Utilisateur u = utilisateur(request);
        boolean responsable = "ENSEIGNANT".equals(u.getRole())
                && m.get().getEnseignant() != null
                && m.get().getEnseignant().getId() == u.getId();
        if (!responsable) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return m.get();
    }

    private void afficherSaisie(HttpServletRequest request, HttpServletResponse response, Module module,
                                Map<Integer, String> saisies, Map<Integer, String> erreurs)
            throws ServletException, IOException {
        List<Etudiant> etudiants = DAOFactory.getEtudiantDAO().findByFiliere(module.getFiliere().getId());
        Map<Integer, Note> notes = new HashMap<>();                      // key = student id
        for (Note n : DAOFactory.getNoteDAO().findByModule(module.getId())) {
            notes.put(n.getEtudiant().getId(), n);
        }
        request.setAttribute("module", module);
        request.setAttribute("etudiants", etudiants);
        request.setAttribute("notes", notes);
        request.setAttribute("saisies", saisies);
        request.setAttribute("erreurs", erreurs);
        request.getRequestDispatcher(SAISIE).forward(request, response);
    }

    private static Utilisateur utilisateur(HttpServletRequest request) {
        return (Utilisateur) request.getSession().getAttribute("utilisateur");   // AuthFilter guarantees it exists
    }

    private static String texte(HttpServletRequest request, String nom) {
        String v = request.getParameter(nom);
        return v == null ? "" : v.trim();
    }

    private static int entier(String valeur) {
        try {
            return valeur == null ? 0 : Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
