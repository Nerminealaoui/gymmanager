package com.gymmanager.service;

import com.gymmanager.dao.SeanceDAO;
import com.gymmanager.model.Coach;
import com.gymmanager.model.Membre;
import com.gymmanager.model.Seance;
import com.gymmanager.model.Seance.TypeSeance;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de gestion des séances.
 * Contient la logique métier liée aux séances.
 */
public class SeanceService {

    private SeanceDAO seanceDAO = new SeanceDAO();

    /**
     * Ajoute une nouvelle séance après validation.
     * @param titre titre de la séance
     * @param type type de séance
     * @param coach coach responsable
     * @param dateHeure date et heure de la séance
     * @param duree durée en minutes
     * @param capacite capacité maximale
     */
    public void ajouterSeance(String titre, TypeSeance type, Coach coach,
                               LocalDateTime dateHeure, int duree, int capacite) {
        if (titre == null || titre.isEmpty()) throw new IllegalArgumentException("Le titre est obligatoire");
        if (coach == null) throw new IllegalArgumentException("Le coach est obligatoire");
        if (duree <= 0) throw new IllegalArgumentException("La durée doit être positive");
        if (capacite <= 0) throw new IllegalArgumentException("La capacité doit être positive");

        Seance seance = new Seance(0, titre, type, coach, dateHeure, duree, capacite);
        seanceDAO.ajouter(seance);
    }

    /**
     * Modifie une séance existante.
     * @param seance la séance à modifier
     */
    public void modifierSeance(Seance seance) {
        if (seance.getTitre() == null || seance.getTitre().isEmpty())
            throw new IllegalArgumentException("Le titre est obligatoire");
        if (seance.getCoach() == null)
            throw new IllegalArgumentException("Le coach est obligatoire");
        seanceDAO.modifier(seance);
    }

    /**
     * Retourne toutes les séances.
     * @return liste de toutes les séances
     */
    public List<Seance> getToutesSeances() {
        return seanceDAO.getTous();
    }

    /**
     * Retourne les séances disponibles.
     * @return liste des séances non complètes
     */
    public List<Seance> getSeancesDisponibles() {
        return seanceDAO.getDisponibles();
    }

    /**
     * Retourne les séances d'un coach.
     * @param coach le coach concerné
     * @return liste des séances du coach
     */
    public List<Seance> getSeancesCoach(Coach coach) {
        return seanceDAO.getParCoach(coach);
    }

    /**
     * Inscrit un membre à une séance.
     * @param seanceId identifiant de la séance
     * @param membre le membre à inscrire
     * @return true si inscription réussie
     */
    public boolean inscrireMembre(int seanceId, Membre membre) {
        Seance seance = seanceDAO.getParId(seanceId);
        if (seance == null) throw new IllegalArgumentException("Séance introuvable");
        if (seance.estComplete()) throw new IllegalStateException("La séance est complète");
        boolean ok = seance.ajouterMembre(membre);
        if (ok) seanceDAO.modifier(seance);
        return ok;
    }

    /**
     * Supprime une séance par son ID.
     * @param id identifiant de la séance
     */
    public void supprimerSeance(int id) {
        seanceDAO.supprimer(id);
    }

    /**
     * Retourne le nombre total de séances.
     * @return nombre de séances
     */
    public int getNombreSeances() {
        return seanceDAO.getNombreTotal();
    }
}