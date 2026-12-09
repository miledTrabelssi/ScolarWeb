package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.dao.EtudiantDAO;
import com.ecole.ScolarWeb.dao.FiliereDAO;
import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Filiere;
import com.ecole.ScolarWeb.model.Utilisateur;
import com.ecole.ScolarWeb.util.DAOFactory;
import com.ecole.ScolarWeb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

@WebServlet("/etudiants")
public class EtudiantServlet extends HttpServlet {

    private static final String LISTE = "/WEB-INF/views/etudiants/liste.jsp";
    private static final String FORMULAIRE = "/WEB-INF/views/etudiants/formulaire.jsp";
    private static final int PAR_PAGE = 10;
        private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final int AGE_MINIMUM = 16;

    private static final Pattern MATRICULE = Pattern.compile("ETU\\d{5}");               // RG1
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    // ---------- GET ----------

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("nouveau".equals(action) || "modifier".equals(action)) {
            if (!estAdmin(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            if ("nouveau".equals(action)) {
                Etudiant nouveau = new Etudiant();
                nouveau.setMatricule(DAOFactory.getEtudiantDAO().prochainMatricule());
                afficherFormulaire(request, response, nouveau, "", 0, null);
            } else {
                Optional<Etudiant> e = DAOFactory.getEtudiantDAO().findById(entier(request.getParameter("id")));
                if (e.isEmpty()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                Etudiant etu = e.get();
                                String date = etu.getDateNaissance() == null ? "" : etu.getDateNaissance().format(FORMAT_DATE);
                                afficherFormulaire(request, response, etu, date, etu.getFiliere().getId(), null);
            }
            return;
        }
        afficherListe(request, response);
    }

    private void afficherListe(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EtudiantDAO dao = DAOFactory.getEtudiantDAO();

        String motCle = texte(request, "q");
        int fid = entier(request.getParameter("filiere"));
        Integer filiereId = fid == 0 ? null : fid;
        String tri = request.getParameter("tri");
        if (tri == null || !java.util.Set.of("matricule", "nom", "prenom", "email", "filiere").contains(tri)) tri = "nom";
        String direction = "desc".equalsIgnoreCase(request.getParameter("direction")) ? "desc" : "asc";

        long total = dao.compter(motCle, filiereId);
        int nbPages = (int) Math.max(1, (total + PAR_PAGE - 1) / PAR_PAGE);
        int page = Math.min(Math.max(1, entier(request.getParameter("page"))), nbPages);

        request.setAttribute("etudiants", dao.rechercher(motCle, filiereId,
                (page - 1) * PAR_PAGE, PAR_PAGE, tri, direction));
        request.setAttribute("filieres", DAOFactory.getFiliereDAO().findAll());
        request.setAttribute("q", motCle);
        request.setAttribute("filiereId", fid);
        request.setAttribute("page", page);
        request.setAttribute("nbPages", nbPages);
        request.setAttribute("total", total);
        request.setAttribute("tri", tri);
        request.setAttribute("direction", direction);
        request.getRequestDispatcher(LISTE).forward(request, response);
    }

    // ---------- POST ----------

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!estAdmin(request)) {                       // every modification is ADMIN only
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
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
        EtudiantDAO dao = DAOFactory.getEtudiantDAO();
        FiliereDAO filiereDao = DAOFactory.getFiliereDAO();

        int id = entier(request.getParameter("id"));
        String matricule = texte(request, "matricule").toUpperCase();
        String nom = texte(request, "nom");
        String prenom = texte(request, "prenom");
        String email = texte(request, "email");
        String dateTexte = texte(request, "dateNaissance");
        int filiereId = entier(request.getParameter("filiereId"));

        if (id != 0 && dao.findById(id).isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Map<String, String> erreurs = new LinkedHashMap<>();

        if (matricule.isEmpty()) {
            erreurs.put("matricule", "Le matricule est obligatoire.");
        } else if (!MATRICULE.matcher(matricule).matches()) {
            erreurs.put("matricule", "Format attendu : ETU suivi de 5 chiffres (ex. ETU00042).");
        } else if (dao.matriculeExiste(matricule, id)) {
            erreurs.put("matricule", "Ce matricule existe déjà.");
        }

        if (nom.isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (nom.length() > 50) {
            erreurs.put("nom", "Le nom ne doit pas dépasser 50 caractères.");
        }
        if (prenom.isEmpty()) {
            erreurs.put("prenom", "Le prénom est obligatoire.");
        } else if (prenom.length() > 50) {
            erreurs.put("prenom", "Le prénom ne doit pas dépasser 50 caractères.");
        }

        if (email.isEmpty()) {
            erreurs.put("email", "L'e-mail est obligatoire.");
        } else if (email.length() > 100 || !EMAIL.matcher(email).matches()) {
            erreurs.put("email", "Adresse e-mail invalide.");
        } else if (dao.emailExiste(email, id)) {
            erreurs.put("email", "Cet e-mail existe déjà.");
        }

        LocalDate date = null;
        if (!dateTexte.isEmpty()) {
            try {
                date = LocalDate.parse(dateTexte, FORMAT_DATE);
                LocalDate aujourdhui = LocalDate.now();
                if (date.isAfter(aujourdhui.minusYears(AGE_MINIMUM))) {
                    erreurs.put("dateNaissance", "L'étudiant doit avoir au moins " + AGE_MINIMUM + " ans.");
                } else if (date.isBefore(aujourdhui.minusYears(100))) {
                    erreurs.put("dateNaissance", "Date de naissance invalide.");
                }
            } catch (DateTimeParseException e) {
                erreurs.put("dateNaissance", "Format attendu : jj/mm/aaaa (ex. 25/07/2004).");
            }
        }

        Optional<Filiere> filiere = filiereId == 0 ? Optional.empty() : filiereDao.findById(filiereId);
        if (filiere.isEmpty()) {
            erreurs.put("filiereId", "Veuillez choisir une filière.");
        }

        Etudiant e = new Etudiant();
        e.setId(id);
        e.setMatricule(matricule);
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setDateNaissance(date);
        filiere.ifPresent(e::setFiliere);

        if (!erreurs.isEmpty()) {
            afficherFormulaire(request, response, e, dateTexte, filiereId, erreurs);   // keep typed values
            return;
        }

        dao.save(e);
        Flash.succes(request, "Étudiant « " + matricule + " » enregistré.");
        response.sendRedirect(request.getContextPath() + "/etudiants");               // Post/Redirect/Get
    }

    private void supprimer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        EtudiantDAO dao = DAOFactory.getEtudiantDAO();
        Optional<Etudiant> e = dao.findById(entier(request.getParameter("id")));

        if (e.isEmpty()) {
            Flash.erreur(request, "Cet étudiant n'existe plus.");
        } else {
            dao.delete(e.get().getId());
            Flash.succes(request, "Étudiant « " + e.get().getMatricule() + " » supprimé.");
        }
        response.sendRedirect(request.getContextPath() + "/etudiants");
    }

    // ---------- helpers ----------

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response,
                                    Etudiant etudiant, String dateTexte, int filiereId,
                                    Map<String, String> erreurs) throws ServletException, IOException {
        request.setAttribute("etudiant", etudiant);
        request.setAttribute("dateTexte", dateTexte);
        request.setAttribute("filiereIdSel", filiereId);
        request.setAttribute("filieres", DAOFactory.getFiliereDAO().findAll());
        request.setAttribute("erreurs", erreurs);
        request.getRequestDispatcher(FORMULAIRE).forward(request, response);
    }

    private static boolean estAdmin(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        Utilisateur u = s == null ? null : (Utilisateur) s.getAttribute("utilisateur");
        return u != null && "ADMIN".equals(u.getRole());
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
