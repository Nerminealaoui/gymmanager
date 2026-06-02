package com.gymmanager.model;

import java.time.LocalDate;

public class Membre {
    private int id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private LocalDate dateInscription;
    private boolean actif;

    public Membre(int id, String nom, String prenom, String telephone, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
        this.dateInscription = LocalDate.now();
        this.actif = true;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }
    public LocalDate getDateInscription() { return dateInscription; }
    public boolean isActif() { return actif; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setEmail(String email) { this.email = email; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}
