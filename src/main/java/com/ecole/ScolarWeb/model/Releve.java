package com.ecole.ScolarWeb.model;

import java.math.BigDecimal;
import java.util.List;

public class Releve {
    private final Etudiant etudiant;
    private final List<Note> notes;
    private BigDecimal moyenne;     // null while there are no notes
    private String decision;        // "Admis", "Rattrapage", "Ajourné", "En cours"
    private String mention;         // only when Admis, otherwise null

    public Releve(Etudiant etudiant, List<Note> notes) {
        this.etudiant = etudiant;
        this.notes = notes;
    }

    public Etudiant getEtudiant() { return etudiant; }
    public List<Note> getNotes() { return notes; }
    public BigDecimal getMoyenne() { return moyenne; }
    public void setMoyenne(BigDecimal moyenne) { this.moyenne = moyenne; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getMention() { return mention; }
    public void setMention(String mention) { this.mention = mention; }
}