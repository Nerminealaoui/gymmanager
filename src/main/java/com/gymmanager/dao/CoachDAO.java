package com.gymmanager.dao;

import com.gymmanager.database.DatabaseManager;
import com.gymmanager.model.Coach;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des coachs en base de données SQLite.
 * Fournit les opérations CRUD complètes.
 */
public class CoachDAO {

    private Connection connection;

    /**
     * Constructeur — récupère la connexion depuis le DatabaseManager.
     */
    public CoachDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Ajoute un nouveau coach dans la base de données.
     * @param coach le coach à ajouter
     */
    public void ajouter(Coach coach) {
        String sql = "INSERT INTO coachs (nom, prenom, telephone, specialite, disponible) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, coach.getNom());
            stmt.setString(2, coach.getPrenom());
            stmt.setString(3, coach.getTelephone());
            stmt.setString(4, coach.getSpecialite());
            stmt.setInt(5, coach.isDisponible() ? 1 : 0);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur ajout coach : " + e.getMessage());
        }
    }

    /**
     * Retourne tous les coachs de la base de données.
     * @return liste de tous les coachs
     */
    public List<Coach> getTous() {
        List<Coach> coachs = new ArrayList<>();
        String sql = "SELECT * FROM coachs";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Coach c = new Coach(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("specialite")
                );
                c.setDisponible(rs.getInt("disponible") == 1);
                coachs.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture coachs : " + e.getMessage());
        }
        return coachs;
    }

    /**
     * Retourne un coach par son identifiant.
     * @param id identifiant du coach
     * @return le coach trouvé ou null
     */
    public Coach getParId(int id) {
        String sql = "SELECT * FROM coachs WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Coach c = new Coach(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("specialite")
                );
                c.setDisponible(rs.getInt("disponible") == 1);
                return c;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture coach : " + e.getMessage());
        }
        return null;
    }

    /**
     * Met à jour les informations d'un coach existant.
     * @param coach le coach à modifier
     */
    public void modifier(Coach coach) {
        String sql = "UPDATE coachs SET nom=?, prenom=?, telephone=?, specialite=?, disponible=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, coach.getNom());
            stmt.setString(2, coach.getPrenom());
            stmt.setString(3, coach.getTelephone());
            stmt.setString(4, coach.getSpecialite());
            stmt.setInt(5, coach.isDisponible() ? 1 : 0);
            stmt.setInt(6, coach.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur modification coach : " + e.getMessage());
        }
    }

    /**
     * Supprime un coach par son identifiant.
     * @param id identifiant du coach à supprimer
     */
    public void supprimer(int id) {
        String sql = "DELETE FROM coachs WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur suppression coach : " + e.getMessage());
        }
    }

    /**
     * Retourne la liste des coachs disponibles.
     * @return liste des coachs disponibles
     */
    public List<Coach> getDisponibles() {
        List<Coach> coachs = new ArrayList<>();
        String sql = "SELECT * FROM coachs WHERE disponible = 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Coach c = new Coach(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("specialite")
                );
                c.setDisponible(true);
                coachs.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture coachs disponibles : " + e.getMessage());
        }
        return coachs;
    }

    /**
     * Retourne le nombre total de coachs.
     * @return nombre de coachs
     */
    public int getNombreTotal() {
        String sql = "SELECT COUNT(*) FROM coachs";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur comptage coachs : " + e.getMessage());
        }
        return 0;
    }
}