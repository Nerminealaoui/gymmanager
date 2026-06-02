package com.gymmanager.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Seance {

    public enum TypeSeance {
        YOGA, CARDIO, MUSCULATION, PILATES, BOXE, NATATION
    }

    private int id;
    private String titre;
    private TypeSeance type;
    private Coach coach;
    private LocalDateTime dateHeure;
    private int dureeMinutes;
    private int capaciteMax;
    private List<Membre> membres;

    public Seance(int id, String titre, TypeSeance type, Coach coach,
                  LocalDateTime dateHeure, int dureeMinutes, int capaciteMax) {
        this.id = id;
        this.titre = titre;
        this.type = type;
        this.coach = coach;
        this.dateHeure = dateHeure;
        this.dureeMinutes = dureeMinutes;
        this.capaciteMax = capaciteMax;
        this.membres = new ArrayList<>();
    }

    // Getters
    public int getId() { return id; }
    public String getTitre() { return titre; }
    public TypeSeance getType() { return type; }
    public Coach getCoach() { return coach; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public int getDureeMinutes() { return dureeMinutes; }
    public int getCapaciteMax() { return capaciteMax; }
    public List<Membre> getMembres() { return membres; }

    // Setters
    public void setTitre(String titre) { this.titre = titre; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    public void setCoach(Coach coach) { this.coach = coach; }

    // Méthodes métier
    public boolean ajouterMembre(Membre membre) {
        if (membres.size() < capaciteMax && !membres.contains(membre)) {
            membres.add(membre);
            return true;
        }
        return false;
    }

    public boolean retirerMembre(Membre membre) {
        return membres.remove(membre);
    }

    public int getPlacesRestantes() {
        return capaciteMax - membres.size();
    }

    public boolean estComplete() {
        return membres.size() >= capaciteMax;
    }

    @Override
    public String toString() {
        return titre + " - " + coach.getPrenom() + " " + coach.getNom();
    }
}