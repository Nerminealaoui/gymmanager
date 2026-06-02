import os

coach = """package com.gymmanager.model;

public class Coach {
    private int id;
    private String nom;
    private String prenom;
    private String telephone;
    private String specialite;
    private boolean disponible;

    public Coach(int id, String nom, String prenom, String telephone, String specialite) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.specialite = specialite;
        this.disponible = true;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getSpecialite() { return specialite; }
    public boolean isDisponible() { return disponible; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + specialite + ")";
    }
}
"""

membre = """package com.gymmanager.model;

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
"""

base = "src/main/java/com/gymmanager/model"
with open(base + "/Coach.java", "w", encoding="utf-8", newline="\n") as f:
    f.write(coach)
    print("Coach.java cree")
with open(base + "/Membre.java", "w", encoding="utf-8", newline="\n") as f:
    f.write(membre)
    print("Membre.java cree")
