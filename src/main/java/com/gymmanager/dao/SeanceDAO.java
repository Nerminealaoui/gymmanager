package com.gymmanager.dao;

import com.gymmanager.database.DatabaseManager;
import com.gymmanager.model.Coach;
import com.gymmanager.model.Seance;
import com.gymmanager.model.Seance.TypeSeance;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des séances en base de données SQLite.
 * Fournit les opérations CRUD complètes.
 */
public class SeanceDAO {

    private Connection connection;
    private CoachDAO coachDAO;

    /**
     * Constructeur — récupère la connexion depuis le DatabaseManager.
     */
    public SeanceDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
        this.coachDAO = new CoachDAO();
    }

    /**
     * Ajoute une nouvelle séance dans la base de données.
     * @param seance la séance à ajouter
     */
    public void ajouter(Seance seance) {
        String sql = "INSERT INTO seances (titre, type, coach_id, date_heure, duree_minutes, capacite_max) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, seance.getTitre());
            stmt.setString(2, seance.getType().toString());
            stmt.setInt(3, seance.getCoach().getId());
            stmt.setString(4, seance.getDateHeure().toString());
            stmt.setInt(5, seance.getDureeMinutes());
            stmt.setInt(6, seance.getCapaciteMax());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur ajout séance : " + e.getMessage());
        }
    }

    /**
     * Retourne toutes les séances de la base de données.
     * @return liste de toutes les séances
     */
    public List<Seance> getTous() {
        List<Seance> seances = new ArrayList<>();
        String sql = "SELECT * FROM seances";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Coach coach = coachDAO.getParId(rs.getInt("coach_id"));
                if (coach == null) continue;
                Seance s = new Seance(
                    rs.getInt("id"),
                    rs.getString("titre"),
                    TypeSeance.valueOf(rs.getString("type")),
                    coach,
                    LocalDateTime.parse(rs.getString("date_heure")),
                    rs.getInt("duree_minutes"),
                    rs.getInt("capacite_max")
                );
                seances.add(s);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture séances : " + e.getMessage());
        }
        return seances;
    }

    /**
     * Retourne une séance par son identifiant.
     * @param id identifiant de la séance
     * @return la séance trouvée ou null
     */
    public Seance getParId(int id) {
        String sql = "SELECT * FROM seances WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Coach coach = coachDAO.getParId(rs.getInt("coach_id"));
                if (coach == null) return null;
                return new Seance(
                    rs.getInt("id"),
                    rs.getString("titre"),
                    TypeSeance.valueOf(rs.getString("type")),
                    coach,
                    LocalDateTime.parse(rs.getString("date_heure")),
                    rs.getInt("duree_minutes"),
                    rs.getInt("capacite_max")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture séance : " + e.getMessage());
        }
        return null;
    }

    /**
     * Met à jour une séance existante.
     * @param seance la séance à modifier
     */
    public void modifier(Seance seance) {
        String sql = "UPDATE seances SET titre=?, type=?, coach_id=?, date_heure=?, duree_minutes=?, capacite_max=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, seance.getTitre());
            stmt.setString(2, seance.getType().toString());
            stmt.setInt(3, seance.getCoach().getId());
            stmt.setString(4, seance.getDateHeure().toString());
            stmt.setInt(5, seance.getDureeMinutes());
            stmt.setInt(6, seance.getCapaciteMax());
            stmt.setInt(7, seance.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur modification séance : " + e.getMessage());
        }
    }

    /**
     * Supprime une séance par son identifiant.
     * @param id identifiant de la séance à supprimer
     */
    public void supprimer(int id) {
        String sql = "DELETE FROM seances WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur suppression séance : " + e.getMessage());
        }
    }

    /**
     * Retourne les séances d'un coach.
     * @param coach le coach concerné
     * @return liste des séances du coach
     */
    public List<Seance> getParCoach(Coach coach) {
        List<Seance> seances = new ArrayList<>();
        String sql = "SELECT * FROM seances WHERE coach_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, coach.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Seance s = new Seance(
                    rs.getInt("id"),
                    rs.getString("titre"),
                    TypeSeance.valueOf(rs.getString("type")),
                    coach,
                    LocalDateTime.parse(rs.getString("date_heure")),
                    rs.getInt("duree_minutes"),
                    rs.getInt("capacite_max")
                );
                seances.add(s);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture séances coach : " + e.getMessage());
        }
        return seances;
    }

    /**
     * Retourne les séances non complètes.
     * @return liste des séances disponibles
     */
    public List<Seance> getDisponibles() {
        List<Seance> disponibles = new ArrayList<>();
        for (Seance s : getTous()) {
            if (!s.estComplete()) disponibles.add(s);
        }
        return disponibles;
    }

    /**
     * Retourne le nombre total de séances.
     * @return nombre de séances
     */
    public int getNombreTotal() {
        String sql = "SELECT COUNT(*) FROM seances";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur comptage séances : " + e.getMessage());
        }
        return 0;
    }
}