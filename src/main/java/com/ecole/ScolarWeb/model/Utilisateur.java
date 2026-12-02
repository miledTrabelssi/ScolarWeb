package com.ecole.ScolarWeb.model;

public class Utilisateur {
    private int id;
    private String login;
    private String motDePasse;   // SHA-256 hash, 64 hex chars
    private String nomComplet;
    private String role;         // "ADMIN" or "ENSEIGNANT"

    public Utilisateur() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}