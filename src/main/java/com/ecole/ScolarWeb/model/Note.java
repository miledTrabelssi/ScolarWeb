package com.ecole.ScolarWeb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Note {
    private int id;
    private BigDecimal valeur;  
    private LocalDateTime dateSaisie;
    private Etudiant etudiant;
    private Module module;

    public Note() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public BigDecimal getValeur() { return valeur; }
    public void setValeur(BigDecimal valeur) { this.valeur = valeur; }
    public LocalDateTime getDateSaisie() { return dateSaisie; }
    public void setDateSaisie(LocalDateTime dateSaisie) { this.dateSaisie = dateSaisie; }
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }
}