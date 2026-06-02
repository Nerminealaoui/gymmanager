package com.gymmanager.service;

import com.gymmanager.dao.MembreDAO;
import com.gymmanager.model.Membre;
import java.util.List;

/**
 * Service de gestion des membres.
 * Contient la logique métier liée aux membres.
 */
public class MembreService {

    private MembreDAO membreDAO = new MembreDAO();

    /**
     * Ajoute un nouveau membre après validation des données.
     * @param nom nom du membre
     * @param prenom prénom du membre
     * @param telephone téléphone du membre
     * @param email email du membre
     */
    public void ajouterMembre(String nom, String prenom, String telephone, String email) {
        if (nom == null || nom.isEmpty()) throw new IllegalArgumentException("Le nom est obligatoire");
        if (prenom == null || prenom.isEmpty()) throw new IllegalArgumentException("Le prénom est obligatoire");
        if (telephone == null || telephone.isEmpty()) throw new IllegalArgumentException("Le téléphone est obligatoire");

        Membre membre = new Membre(0, nom, prenom, telephone, email);
        membreDAO.ajouter(membre);
    }

    /**
     * Retourne tous les membres.
     * @return liste de tous les membres
     */
    public List<Membre> getTousMembres() {
        return membreDAO.getTous();
    }

    /**
     * Retourne un membre par son ID.
     * @param id identifiant du membre
     * @return le membre trouvé ou null
     */
    public Membre getMembreParId(int id) {
        return membreDAO.getParId(id);
    }

    /**
     * Modifie les informations d'un membre.
     * @param membre le membre à modifier
     */
    public void modifierMembre(Membre membre) {
        if (membre.getNom() == null || membre.getNom().isEmpty())
            throw new IllegalArgumentException("Le nom est obligatoire");
        membreDAO.modifier(membre);
    }

    /**
     * Supprime un membre par son ID.
     * @param id identifiant du membre à supprimer
     */
    public void supprimerMembre(int id) {
        membreDAO.supprimer(id);
    }

    /**
     * Recherche des membres par nom ou prénom.
     * @param nom terme de recherche
     * @return liste des membres correspondants
     */
    public List<Membre> rechercherMembres(String nom) {
        return membreDAO.rechercherParNom(nom);
    }

    /**
     * Retourne le nombre total de membres.
     * @return nombre de membres
     */
    public int getNombreMembres() {
        return membreDAO.getNombreTotal();
    }
}