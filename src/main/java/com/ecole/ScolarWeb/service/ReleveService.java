package com.ecole.ScolarWeb.service;

import com.ecole.ScolarWeb.model.Etudiant;
import com.ecole.ScolarWeb.model.Module;
import com.ecole.ScolarWeb.model.Note;
import com.ecole.ScolarWeb.model.Releve;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ReleveService {

    public static final String EN_COURS = "En cours";
    public static final String ADMIS = "Admis";
    public static final String RATTRAPAGE = "Rattrapage";
    public static final String AJOURNE = "Ajourné";

    private static final BigDecimal SIX = new BigDecimal("6");
    private static final BigDecimal HUIT = new BigDecimal("8");
    private static final BigDecimal DIX = new BigDecimal("10");
    private static final BigDecimal DOUZE = new BigDecimal("12");
    private static final BigDecimal QUATORZE = new BigDecimal("14");
    private static final BigDecimal SEIZE = new BigDecimal("16");

    /**
     * @param modulesFiliere tous les modules de la filière de l'étudiant
     * @param notes          les notes de l'étudiant (une par module au plus)
     */
    public Releve calculer(Etudiant etudiant, List<Module> modulesFiliere, List<Note> notes) {
        Releve r = new Releve(etudiant, notes);
        if (notes.isEmpty()) {
            r.setDecision(EN_COURS);
            return r;
        }

        // RG6: average over the graded modules, weighted by coefficient
        BigDecimal somme = BigDecimal.ZERO;
        int sommeCoef = 0;
        boolean noteInferieureA6 = false;
        Set<Integer> modulesNotes = new HashSet<>();
        for (Note n : notes) {
            int coef = n.getModule().getCoefficient();
            somme = somme.add(n.getValeur().multiply(BigDecimal.valueOf(coef)));
            sommeCoef += coef;
            modulesNotes.add(n.getModule().getId());
            if (n.getValeur().compareTo(SIX) < 0) {
                noteInferieureA6 = true;
            }
        }
        BigDecimal moyenne = somme.divide(BigDecimal.valueOf(sommeCoef), 2, RoundingMode.HALF_UP);
        r.setMoyenne(moyenne);

        // RG7: a decision only when EVERY module of the filière has a grade
        boolean complet = modulesFiliere.stream().allMatch(m -> modulesNotes.contains(m.getId()));
        if (!complet) {
            r.setDecision(EN_COURS);
            return r;
        }

        if (moyenne.compareTo(DIX) >= 0 && !noteInferieureA6) {
            r.setDecision(ADMIS);
            r.setMention(mention(moyenne));                      // RG8
        } else if (moyenne.compareTo(HUIT) >= 0) {
            r.setDecision(RATTRAPAGE);        // average >= 8, or >= 10 with a grade below 6
        } else {
            r.setDecision(AJOURNE);
        }
        return r;
    }

    private static String mention(BigDecimal moyenne) {
        if (moyenne.compareTo(SEIZE) >= 0) return "Très bien";
        if (moyenne.compareTo(QUATORZE) >= 0) return "Bien";
        if (moyenne.compareTo(DOUZE) >= 0) return "Assez bien";
        return "Passable";                                       // [10 ; 12[
    }
}