package com.ecole.ScolarWeb.model;

public class DashboardFiliereStat {
    private final String code;
    private final String libelle;
    private final long nombreEtudiants;

    public DashboardFiliereStat(String code, String libelle, long nombreEtudiants) {
        this.code = code;
        this.libelle = libelle;
        this.nombreEtudiants = nombreEtudiants;
    }

    public String getCode() { return code; }
    public String getLibelle() { return libelle; }
    public long getNombreEtudiants() { return nombreEtudiants; }
}
