package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.dao.ModuleDAO;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Utilisateur;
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

@WebServlet("/modules")
public class ModuleServlet extends HttpServlet {

    private static final String LISTE = "/WEB-INF/views/modules/liste.jsp";
    private static final String FORMULAIRE = "/WEB-INF/views/modules/formulaire.jsp";

    // ---------- GET ----------

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ModuleDAO dao = DAOFactory.getModuleDAO();
        String action = request.getParameter("action");

        if ("nouveau".equals(action)) {
            afficherFormulaire(request, response, new Module(), "1", 0, 0, null);

        } else if ("modifier".equals(action)) {
            Optional<Module> m = dao.findById(entier(request.getParameter("id")));
            if (m.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            Module mod = m.get();
            int ens = mod.getEnseignant() == null ? 0 : mod.getEnseignant().getId();
            afficherFormulaire(request, response, mod, String.valueOf(mod.getCoefficient()),
                    mod.getFiliere().getId(), ens, null);

        } else {
            String tri = request.getParameter("tri");
            if (tri == null || !java.util.Set.of("code", "intitule", "coefficient", "filiere", "enseignant").contains(tri)) tri = "code";
            String direction = "desc".equalsIgnoreCase(request.getParameter("direction")) ? "desc" : "asc";
            List<Module> modules = dao.findAll();
            Comparator<Module> ordre = switch (tri) {
                case "intitule" -> Comparator.comparing(Module::getIntitule, String.CASE_INSENSITIVE_ORDER);
                case "coefficient" -> Comparator.comparingInt(Module::getCoefficient);
                case "filiere" -> Comparator.comparing(m -> m.getFiliere().getCode(), String.CASE_INSENSITIVE_ORDER);
                case "enseignant" -> Comparator.comparing(m -> m.getEnseignant() == null ? "" : m.getEnseignant().getNomComplet(), String.CASE_INSENSITIVE_ORDER);
                default -> Comparator.comparing(Module::getCode, String.CASE_INSENSITIVE_ORDER);
            };
            if ("desc".equals(direction)) ordre = ordre.reversed();
            modules.sort(ordre);
            request.setAttribute("modules", modules);
            request.setAttribute("tri", tri);
            request.setAttribute("direction", direction);
            request.getRequestDispatcher(LISTE).forward(request, response);
        }
    }

    // ---------- POST ----------

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("enregistrer".equals(action)) {
            enregistrer(request, response);
        } else if ("supprimer".equals(action)) {
            supprimer(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ModuleDAO dao = DAOFactory.getModuleDAO();

        int id = entier(request.getParameter("id"));
        String code = texte(request, "code").toUpperCase();
        String intitule = texte(request, "intitule");
        String coefTexte = texte(request, "coefficient");
        int filiereId = entier(request.getParameter("filiereId"));
        int enseignantId = entier(request.getParameter("enseignantId"));

        Optional<Module> existant = id == 0 ? Optional.empty() : dao.findById(id);
        if (id != 0 && existant.isEmpty()) {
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

        if (intitule.isEmpty()) {
            erreurs.put("intitule", "L'intitulé est obligatoire.");
        } else if (intitule.length() > 100) {
            erreurs.put("intitule", "L'intitulé ne doit pas dépasser 100 caractères.");
        }

        int coefficient = 0;                                            // RG5
        try {
            coefficient = Integer.parseInt(coefTexte);
            if (coefficient < 1 || coefficient > 6) {
                erreurs.put("coefficient", "Le coefficient doit être un entier entre 1 et 6.");
            }
        } catch (NumberFormatException e) {
            erreurs.put("coefficient", "Le coefficient doit être un entier entre 1 et 6.");
        }

        Optional<Filiere> filiere = filiereId == 0 ? Optional.empty() : DAOFactory.getFiliereDAO().findById(filiereId);
        if (filiere.isEmpty()) {
            erreurs.put("filiereId", "Veuillez choisir une filière.");
        } else if (existant.isPresent()
                && existant.get().getFiliere().getId() != filiereId
                && dao.aDesNotes(id)) {
            erreurs.put("filiereId", "Impossible de changer la filière : ce module possède déjà des notes.");
        }

        Utilisateur enseignant = null;
        if (enseignantId != 0) {
            Optional<Utilisateur> u = DAOFactory.getUtilisateurDAO().findById(enseignantId);
            if (u.isEmpty() || !"ENSEIGNANT".equals(u.get().getRole())) {
                erreurs.put("enseignantId", "Enseignant invalide.");
            } else {
                enseignant = u.get();
            }
        }

        Module m = new Module();
        m.setId(id);
        m.setCode(code);
        m.setIntitule(intitule);
        m.setCoefficient(coefficient);
        filiere.ifPresent(m::setFiliere);
        m.setEnseignant(enseignant);

        if (!erreurs.isEmpty()) {
            afficherFormulaire(request, response, m, coefTexte, filiereId, enseignantId, erreurs);
            return;
        }

        dao.save(m);
        Flash.succes(request, "Module « " + code + " » enregistré.");
        response.sendRedirect(request.getContextPath() + "/modules");          // Post/Redirect/Get
    }

    private void supprimer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        ModuleDAO dao = DAOFactory.getModuleDAO();
        int id = entier(request.getParameter("id"));
        Optional<Module> m = dao.findById(id);

        if (m.isEmpty()) {
            Flash.erreur(request, "Ce module n'existe plus.");
        } else if (dao.aDesNotes(id)) {                                         // RG9
            Flash.erreur(request, "Impossible de supprimer le module « " + m.get().getCode()
                    + " » : il possède des notes.");
        } else {
            dao.delete(id);
            Flash.succes(request, "Module « " + m.get().getCode() + " » supprimé.");
        }
        response.sendRedirect(request.getContextPath() + "/modules");
    }

    // ---------- helpers ----------

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response,
                                    Module module, String coefTexte, int filiereId, int enseignantId,
                                    Map<String, String> erreurs) throws ServletException, IOException {
        request.setAttribute("module", module);
        request.setAttribute("coefTexte", coefTexte);
        request.setAttribute("filiereIdSel", filiereId);
        request.setAttribute("enseignantIdSel", enseignantId);
        request.setAttribute("filieres", DAOFactory.getFiliereDAO().findAll());
        request.setAttribute("enseignants", DAOFactory.getUtilisateurDAO().findByRole("ENSEIGNANT"));
        request.setAttribute("erreurs", erreurs);
        request.getRequestDispatcher(FORMULAIRE).forward(request, response);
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
