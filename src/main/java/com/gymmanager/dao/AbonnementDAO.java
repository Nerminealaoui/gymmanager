package com.gymmanager.dao;

import com.gymmanager.database.DatabaseManager;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Abonnement.TypeAbonnement;
import com.gymmanager.model.Membre;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des abonnements en base de données SQLite.
 * Fournit les opérations CRUD complètes.
 */
public class AbonnementDAO {

    private Connection connection;
    private MembreDAO membreDAO;

    /**
     * Constructeur — récupère la connexion depuis le DatabaseManager.
     */
    public AbonnementDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
        this.membreDAO = new MembreDAO();
    }

    /**
     * Ajoute un nouvel abonnement dans la base de données.
     * @param abonnement l'abonnement à ajouter
     */
    public void ajouter(Abonnement abonnement) {
        String sql = "INSERT INTO abonnements (membre_id, type, date_debut, date_fin, prix, actif) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, abonnement.getMembre().getId());
            stmt.setString(2, abonnement.getType().toString());
            stmt.setString(3, abonnement.getDateDebut().toString());
            stmt.setString(4, abonnement.getDateFin().toString());
            stmt.setDouble(5, abonnement.getPrix());
            stmt.setInt(6, abonnement.isActif() ? 1 : 0);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur ajout abonnement : " + e.getMessage());
        }
    }

    /**
     * Retourne tous les abonnements de la base de données.
     * @return liste de tous les abonnements
     */
    public List<Abonnement> getTous() {
        List<Abonnement> abonnements = new ArrayList<>();
        String sql = "SELECT * FROM abonnements";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Membre membre = membreDAO.getParId(rs.getInt("membre_id"));
                if (membre == null) continue;
                Abonnement a = new Abonnement(
                    rs.getInt("id"),
                    membre,
                    TypeAbonnement.valueOf(rs.getString("type")),
                    LocalDate.parse(rs.getString("date_debut"))
                );
                a.setActif(rs.getInt("actif") == 1);
                abonnements.add(a);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture abonnements : " + e.getMessage());
        }
        return abonnements;
    }

    /**
     * Retourne un abonnement par son identifiant.
     * @param id identifiant de l'abonnement
     * @return l'abonnement trouvé ou null
     */
    public Abonnement getParId(int id) {
        String sql = "SELECT * FROM abonnements WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Membre membre = membreDAO.getParId(rs.getInt("membre_id"));
                if (membre == null) return null;
                Abonnement a = new Abonnement(
                    rs.getInt("id"),
                    membre,
                    TypeAbonnement.valueOf(rs.getString("type")),
                    LocalDate.parse(rs.getString("date_debut"))
                );
                a.setActif(rs.getInt("actif") == 1);
                return a;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture abonnement : " + e.getMessage());
        }
        return null;
    }

    /**
     * Supprime un abonnement par son identifiant.
     * @param id identifiant de l'abonnement à supprimer
     */
    public void supprimer(int id) {
        String sql = "DELETE FROM abonnements WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur suppression abonnement : " + e.getMessage());
        }
    }

    /**
     * Retourne les abonnements d'un membre.
     * @param membre le membre concerné
     * @return liste des abonnements du membre
     */
    public List<Abonnement> getParMembre(Membre membre) {
        List<Abonnement> abonnements = new ArrayList<>();
        String sql = "SELECT * FROM abonnements WHERE membre_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, membre.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Abonnement a = new Abonnement(
                    rs.getInt("id"),
                    membre,
                    TypeAbonnement.valueOf(rs.getString("type")),
                    LocalDate.parse(rs.getString("date_debut"))
                );
                a.setActif(rs.getInt("actif") == 1);
                abonnements.add(a);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture abonnements membre : " + e.getMessage());
        }
        return abonnements;
    }

    /**
     * Retourne les abonnements actifs.
     * @return liste des abonnements non expirés
     */
    public List<Abonnement> getActifs() {
        List<Abonnement> tous = getTous();
        List<Abonnement> actifs = new ArrayList<>();
        for (Abonnement a : tous) {
            if (!a.estExpire() && a.isActif()) actifs.add(a);
        }
        return actifs;
    }

    /**
     * Retourne les abonnements expirés.
     * @return liste des abonnements expirés
     */
    public List<Abonnement> getExpires() {
        List<Abonnement> tous = getTous();
        List<Abonnement> expires = new ArrayList<>();
        for (Abonnement a : tous) {
            if (a.estExpire()) expires.add(a);
        }
        return expires;
    }

    /**
     * Retourne le nombre total d'abonnements actifs.
     * @return nombre d'abonnements actifs
     */
    public int getNombreActifs() {
        return getActifs().size();
    }
}