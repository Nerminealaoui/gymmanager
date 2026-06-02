package com.gymmanager.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestionnaire de connexion à la base de données SQLite.
 * Implémente le pattern Singleton pour garantir une seule connexion.
 */
public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:gymmanager.db";
    private static DatabaseManager instance;
    private Connection connection;

    /**
     * Constructeur privé — initialise la connexion et crée les tables.
     */
    private DatabaseManager() {
        try {
            connection = DriverManager.getConnection(URL);
            creerTables();
            System.out.println("Base de données connectée !");
        } catch (SQLException e) {
            System.err.println("Erreur connexion DB : " + e.getMessage());
        }
    }

    /**
     * Retourne l'instance unique du DatabaseManager.
     * @return instance unique
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Retourne la connexion active.
     * @return connexion SQL
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Crée toutes les tables si elles n'existent pas.
     */
    private void creerTables() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS membres (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                telephone TEXT,
                email TEXT,
                date_inscription TEXT,
                actif INTEGER DEFAULT 1
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS coachs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                telephone TEXT,
                specialite TEXT,
                disponible INTEGER DEFAULT 1
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS abonnements (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                membre_id INTEGER,
                type TEXT,
                date_debut TEXT,
                date_fin TEXT,
                prix REAL,
                actif INTEGER DEFAULT 1,
                FOREIGN KEY (membre_id) REFERENCES membres(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS seances (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titre TEXT NOT NULL,
                type TEXT,
                coach_id INTEGER,
                date_heure TEXT,
                duree_minutes INTEGER,
                capacite_max INTEGER,
                FOREIGN KEY (coach_id) REFERENCES coachs(id)
            )
        """);

        stmt.close();
    }
}