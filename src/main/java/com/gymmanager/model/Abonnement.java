package com.gymmanager.model;

import java.time.LocalDate;

public class Abonnement {
    
    public enum TypeAbonnement {
        MENSUEL, TRIMESTRIEL, ANNUEL
    }

    private int id;
    private Membre membre;
    private TypeAbonnement type;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private double prix;
    private boolean actif;

    public Abonnement(int id, Membre membre, TypeAbonnement type, LocalDate dateDebut) {
        this.id = id;
        this.membre = membre;
        this.type = type;
        this.dateDebut = dateDebut;
        this.actif = true;

        // Calcul automatique de la date de fin et du prix
        switch (type) {
            case MENSUEL:
                this.dateFin = dateDebut.plusMonths(1);
                this.prix = 200.0;
                break;
            case TRIMESTRIEL:
                this.dateFin = dateDebut.plusMonths(3);
                this.prix = 500.0;
                break;
            case ANNUEL:
                this.dateFin = dateDebut.plusYears(1);
                this.prix = 1500.0;
                break;
        }
    }

    // Getters
    public int getId() { return id; }
    public Membre getMembre() { return membre; }
    public TypeAbonnement getType() { return type; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public double getPrix() { return prix; }
    public boolean isActif() { return actif; }

    // Setters
    public void setActif(boolean actif) { this.actif = actif; }
    public void setPrix(double prix) { this.prix = prix; }

    public boolean estExpire() {
        return LocalDate.now().isAfter(dateFin);
    }

    @Override
    public String toString() {
        return type + " - " + membre.getPrenom() + " " + membre.getNom();
    }
}