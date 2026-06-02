package com.gymmanager;

import com.gymmanager.controller.CoachController;
import com.gymmanager.controller.MembreController;
import com.gymmanager.controller.AbonnementController;
import com.gymmanager.controller.SeanceController;
import com.gymmanager.service.AbonnementService;
import com.gymmanager.service.CoachService;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.SeanceService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;



public class MainApp extends Application {

    private MembreService membreService = new MembreService();
    private CoachService coachService = new CoachService();
    private AbonnementService abonnementService = new AbonnementService();
    private SeanceService seanceService = new SeanceService();

    private BorderPane root;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        root = new BorderPane();
        HBox navbar = creerNavbar();
        root.setTop(navbar);
        afficherDashboard();
        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("GymManager — Gestion Salle de Sport");
        stage.setScene(scene);
        stage.show();
    }

    private HBox creerNavbar() {
        HBox navbar = new HBox(10);
        navbar.setPadding(new Insets(15));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #2C3E50;");

        Label titre = new Label("💪 GymManager");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titre.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnDashboard = creerBoutonNav("Dashboard");
        Button btnMembres = creerBoutonNav("Membres");
        Button btnCoachs = creerBoutonNav("Coachs");
        Button btnAbonnements = creerBoutonNav("Abonnements");
        Button btnSeances = creerBoutonNav("Séances");

        btnDashboard.setOnAction(e -> afficherDashboard());
        btnMembres.setOnAction(e -> afficherMembres());
        btnCoachs.setOnAction(e -> afficherCoachs());
        btnAbonnements.setOnAction(e -> afficherAbonnements());
        btnSeances.setOnAction(e -> afficherSeances());

        navbar.getChildren().addAll(titre, spacer,
            btnDashboard, btnMembres, btnCoachs, btnAbonnements, btnSeances);
        return navbar;
    }

    private Button creerBoutonNav(String texte) {
        Button btn = new Button(texte);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                     "-fx-font-size: 13px; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: #3D5166; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-cursor: hand;"));
        return btn;
    }

    private void afficherDashboard() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(30));
        dashboard.setAlignment(Pos.TOP_CENTER);

        Label titre = new Label("Tableau de bord");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        HBox cartes = new HBox(20);
        cartes.setAlignment(Pos.CENTER);
        cartes.getChildren().addAll(
            creerCarte("👥 Membres", String.valueOf(membreService.getNombreMembres()), "#3498DB"),
            creerCarte("🏋️ Coachs", String.valueOf(coachService.getNombreCoachs()), "#2ECC71"),
            creerCarte("📋 Abonnements actifs", String.valueOf(abonnementService.getNombreAbonnementsActifs()), "#E67E22"),
            creerCarte("📅 Séances", String.valueOf(seanceService.getNombreSeances()), "#9B59B6")
        );

        dashboard.getChildren().addAll(titre, cartes);
        root.setCenter(dashboard);
    }

    private VBox creerCarte(String titre, String valeur, String couleur) {
        VBox carte = new VBox(10);
        carte.setPadding(new Insets(20));
        carte.setAlignment(Pos.CENTER);
        carte.setPrefSize(180, 120);
        carte.setStyle("-fx-background-color: " + couleur + "; -fx-background-radius: 10;");

        Label lblTitre = new Label(titre);
        lblTitre.setTextFill(Color.WHITE);
        lblTitre.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        lblTitre.setWrapText(true);
        lblTitre.setAlignment(Pos.CENTER);

        Label lblValeur = new Label(valeur);
        lblValeur.setTextFill(Color.WHITE);
        lblValeur.setFont(Font.font("Arial", FontWeight.BOLD, 36));

        carte.getChildren().addAll(lblTitre, lblValeur);
        return carte;
    }

    private void afficherMembres() {
        MembreController controller = new MembreController(membreService);
        VBox vue = controller.getVue();
        ScrollPane scroll = new ScrollPane(vue);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);
        root.setCenter(scroll);
    }

    private void afficherCoachs() {
        CoachController controller = new CoachController(coachService);
        ScrollPane scroll = new ScrollPane(controller.getVue());
        scroll.setFitToWidth(true);
        root.setCenter(scroll);
    }

    private void afficherAbonnements() {
        AbonnementController controller = new AbonnementController(abonnementService, membreService);
        ScrollPane scroll = new ScrollPane(controller.getVue());
        scroll.setFitToWidth(true);
        root.setCenter(scroll);
    }

    private void afficherSeances() {
        SeanceController controller = new SeanceController(seanceService, coachService);
        ScrollPane scroll = new ScrollPane(controller.getVue());
        scroll.setFitToWidth(true);
        root.setCenter(scroll);
    }

    public static void main(String[] args) {
        launch(args);
    }
}