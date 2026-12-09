package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Note;
import com.ecole.ScolarWeb.model.Releve;
import com.ecole.ScolarWeb.service.ReleveService;
import com.ecole.ScolarWeb.util.DAOFactory;
import com.ecole.ScolarWeb.util.CsvUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@WebServlet("/releve")
public class ReleveServlet extends HttpServlet {

    private final ReleveService service = new ReleveService();       // stateless: safe to share

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = entier(request.getParameter("etudiant"));
        Optional<Etudiant> opt = DAOFactory.getEtudiantDAO().findById(id);
        if (opt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Etudiant etudiant = opt.get();

        List<Module> modules = DAOFactory.getModuleDAO().findByFiliere(etudiant.getFiliere().getId());
        List<Note> notes = DAOFactory.getNoteDAO().findByEtudiant(id);
        Releve releve = service.calculer(etudiant, modules, notes);

        if ("csv".equalsIgnoreCase(request.getParameter("format"))) {
            exporterCsv(response, releve, modules, notes);
            return;
        }

        Map<Integer, Note> notesParModule = new HashMap<>();         // key = module id
        for (Note n : notes) {
            notesParModule.put(n.getModule().getId(), n);
        }

        request.setAttribute("releve", releve);
        request.setAttribute("modules", modules);
        request.setAttribute("notesParModule", notesParModule);
        request.getRequestDispatcher("/WEB-INF/views/etudiants/releve.jsp").forward(request, response);
    }

    private static void exporterCsv(HttpServletResponse response, Releve releve,
                                    List<Module> modules, List<Note> notes) throws IOException {
        Map<Integer, Note> notesParModule = new HashMap<>();
        for (Note note : notes) notesParModule.put(note.getModule().getId(), note);

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"releve-"
                + releve.getEtudiant().getMatricule() + ".csv\"");
        PrintWriter out = response.getWriter();
        out.write('\uFEFF');
        CsvUtil.ligne(out, "Étudiant", "Matricule", "Nom", "Prénom", "Filière");
        CsvUtil.ligne(out, "", releve.getEtudiant().getMatricule(), releve.getEtudiant().getNom(),
                releve.getEtudiant().getPrenom(), releve.getEtudiant().getFiliere().getCode());
        CsvUtil.ligne(out, "Code module", "Module", "Coefficient", "Note /20");
        for (Module module : modules) {
            Note note = notesParModule.get(module.getId());
            CsvUtil.ligne(out, module.getCode(), module.getIntitule(), module.getCoefficient(),
                    note == null ? "" : note.getValeur());
        }
        CsvUtil.ligne(out);
        CsvUtil.ligne(out, "Moyenne", "Décision", "Mention");
        CsvUtil.ligne(out, releve.getMoyenne(), releve.getDecision(), releve.getMention());
        out.flush();
    }

    private static int entier(String valeur) {
        try {
            return valeur == null ? 0 : Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
