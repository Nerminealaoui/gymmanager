package com.gymmanager.service;

import com.gymmanager.dao.CoachDAO;
import com.gymmanager.model.Coach;
import java.util.List;

/**
 * Service de gestion des coachs.
 * Contient la logique métier liée aux coachs.
 */
public class CoachService {

    private CoachDAO coachDAO = new CoachDAO();

    /**
     * Ajoute un nouveau coach après validation.
     * @param nom nom du coach
     * @param prenom prénom du coach
     * @param telephone téléphone du coach
     * @param specialite spécialité du coach
     */
    public void ajouterCoach(String nom, String prenom, String telephone, String specialite) {
        if (nom == null || nom.isEmpty()) throw new IllegalArgumentException("Le nom est obligatoire");
        if (prenom == null || prenom.isEmpty()) throw new IllegalArgumentException("Le prénom est obligatoire");
        if (specialite == null || specialite.isEmpty()) throw new IllegalArgumentException("La spécialité est obligatoire");

        Coach coach = new Coach(0, nom, prenom, telephone, specialite);
        coachDAO.ajouter(coach);
    }

    /**
     * Retourne tous les coachs.
     * @return liste de tous les coachs
     */
    public List<Coach> getTousCoachs() {
        return coachDAO.getTous();
    }

    /**
     * Retourne un coach par son ID.
     * @param id identifiant du coach
     * @return le coach trouvé ou null
     */
    public Coach getCoachParId(int id) {
        return coachDAO.getParId(id);
    }

    /**
     * Modifie les informations d'un coach.
     * @param coach le coach à modifier
     */
    public void modifierCoach(Coach coach) {
        if (coach.getNom() == null || coach.getNom().isEmpty())
            throw new IllegalArgumentException("Le nom est obligatoire");
        coachDAO.modifier(coach);
    }

    /**
     * Supprime un coach par son ID.
     * @param id identifiant du coach à supprimer
     */
    public void supprimerCoach(int id) {
        coachDAO.supprimer(id);
    }

    /**
     * Retourne les coachs disponibles.
     * @return liste des coachs disponibles
     */
    public List<Coach> getCoachsDisponibles() {
        return coachDAO.getDisponibles();
    }

    /**
     * Retourne le nombre total de coachs.
     * @return nombre de coachs
     */
    public int getNombreCoachs() {
        return coachDAO.getNombreTotal();
    }
}