package com.gymmanager.service;

import com.gymmanager.dao.AbonnementDAO;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Abonnement.TypeAbonnement;
import com.gymmanager.model.Membre;
import java.time.LocalDate;
import java.util.List;

/**
 * Service de gestion des abonnements.
 * Contient la logique métier liée aux abonnements.
 */
public class AbonnementService {

    private AbonnementDAO abonnementDAO = new AbonnementDAO();

    /**
     * Ajoute un nouvel abonnement pour un membre.
     * @param membre le membre concerné
     * @param type le type d'abonnement
     */
    public void ajouterAbonnement(Membre membre, TypeAbonnement type) {
        if (membre == null) throw new IllegalArgumentException("Le membre est obligatoire");
        if (type == null) throw new IllegalArgumentException("Le type est obligatoire");
        Abonnement abonnement = new Abonnement(0, membre, type, LocalDate.now());
        abonnementDAO.ajouter(abonnement);
    }

    /**
     * Retourne tous les abonnements.
     * @return liste de tous les abonnements
     */
    public List<Abonnement> getTousAbonnements() {
        return abonnementDAO.getTous();
    }

    /**
     * Retourne les abonnements actifs.
     * @return liste des abonnements actifs
     */
    public List<Abonnement> getAbonnementsActifs() {
        return abonnementDAO.getActifs();
    }

    /**
     * Retourne les abonnements expirés.
     * @return liste des abonnements expirés
     */
    public List<Abonnement> getAbonnementsExpires() {
        return abonnementDAO.getExpires();
    }

    /**
     * Retourne les abonnements d'un membre.
     * @param membre le membre concerné
     * @return liste des abonnements du membre
     */
    public List<Abonnement> getAbonnementsMembre(Membre membre) {
        return abonnementDAO.getParMembre(membre);
    }

    /**
     * Supprime un abonnement par son ID.
     * @param id identifiant de l'abonnement
     */
    public void supprimerAbonnement(int id) {
        abonnementDAO.supprimer(id);
    }

    /**
     * Retourne le nombre d'abonnements actifs.
     * @return nombre d'abonnements actifs
     */
    public int getNombreAbonnementsActifs() {
        return abonnementDAO.getNombreActifs();
    }

    /**
     * Calcule le revenu total généré par les abonnements.
     * @return revenu total
     */
    public double getRevenuTotal() {
        double total = 0;
        for (Abonnement a : abonnementDAO.getTous()) {
            total += a.getPrix();
        }
        return total;
    }
}