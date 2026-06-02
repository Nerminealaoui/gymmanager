package com.gymmanager.dao;

import com.gymmanager.database.DatabaseManager;
import com.gymmanager.model.Membre;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des membres en base de données SQLite.
 * Fournit les opérations CRUD complètes.
 */
public class MembreDAO {

    private Connection connection;

    /**
     * Constructeur — récupère la connexion depuis le DatabaseManager.
     */
    public MembreDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Ajoute un nouveau membre dans la base de données.
     * @param membre le membre à ajouter
     */
    public void ajouter(Membre membre) {
        String sql = "INSERT INTO membres (nom, prenom, telephone, email, date_inscription, actif) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, membre.getNom());
            stmt.setString(2, membre.getPrenom());
            stmt.setString(3, membre.getTelephone());
            stmt.setString(4, membre.getEmail());
            stmt.setString(5, membre.getDateInscription().toString());
            stmt.setInt(6, membre.isActif() ? 1 : 0);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur ajout membre : " + e.getMessage());
        }
    }

    /**
     * Retourne tous les membres de la base de données.
     * @return liste de tous les membres
     */
    public List<Membre> getTous() {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membres";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Membre m = new Membre(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("email")
                );
                m.setActif(rs.getInt("actif") == 1);
                membres.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture membres : " + e.getMessage());
        }
        return membres;
    }

    /**
     * Retourne un membre par son identifiant.
     * @param id identifiant du membre
     * @return le membre trouvé ou null
     */
    public Membre getParId(int id) {
        String sql = "SELECT * FROM membres WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Membre m = new Membre(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("email")
                );
                m.setActif(rs.getInt("actif") == 1);
                return m;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lecture membre : " + e.getMessage());
        }
        return null;
    }

    /**
     * Met à jour les informations d'un membre existant.
     * @param membre le membre à modifier
     */
    public void modifier(Membre membre) {
        String sql = "UPDATE membres SET nom=?, prenom=?, telephone=?, email=?, actif=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, membre.getNom());
            stmt.setString(2, membre.getPrenom());
            stmt.setString(3, membre.getTelephone());
            stmt.setString(4, membre.getEmail());
            stmt.setInt(5, membre.isActif() ? 1 : 0);
            stmt.setInt(6, membre.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur modification membre : " + e.getMessage());
        }
    }

    /**
     * Supprime un membre par son identifiant.
     * @param id identifiant du membre à supprimer
     */
    public void supprimer(int id) {
        String sql = "DELETE FROM membres WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur suppression membre : " + e.getMessage());
        }
    }

    /**
     * Recherche des membres par nom ou prénom.
     * @param nom terme de recherche
     * @return liste des membres correspondants
     */
    public List<Membre> rechercherParNom(String nom) {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membres WHERE LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + nom.toLowerCase() + "%");
            stmt.setString(2, "%" + nom.toLowerCase() + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Membre m = new Membre(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("email")
                );
                m.setActif(rs.getInt("actif") == 1);
                membres.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Erreur recherche membre : " + e.getMessage());
        }
        return membres;
    }

    /**
     * Retourne le nombre total de membres.
     * @return nombre de membres
     */
    public int getNombreTotal() {
        String sql = "SELECT COUNT(*) FROM membres";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur comptage membres : " + e.getMessage());
        }
        return 0;
    }
}