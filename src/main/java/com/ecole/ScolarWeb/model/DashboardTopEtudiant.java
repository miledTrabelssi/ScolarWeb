package com.ecole.ScolarWeb.model;

import java.math.BigDecimal;

public class DashboardTopEtudiant {
    private final String matricule;
    private final String nom;
    private final String prenom;
    private final String filiereCode;
    private final BigDecimal moyenne;
    private final long nombreModulesNotes;
    private final long nombreModulesFiliere;

    public DashboardTopEtudiant(String matricule, String nom, String prenom, String filiereCode,
                                BigDecimal moyenne, long nombreModulesNotes, long nombreModulesFiliere) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.filiereCode = filiereCode;
        this.moyenne = moyenne;
        this.nombreModulesNotes = nombreModulesNotes;
        this.nombreModulesFiliere = nombreModulesFiliere;
    }

    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getFiliereCode() { return filiereCode; }
    public BigDecimal getMoyenne() { return moyenne; }
    public long getNombreModulesNotes() { return nombreModulesNotes; }
    public long getNombreModulesFiliere() { return nombreModulesFiliere; }
}
