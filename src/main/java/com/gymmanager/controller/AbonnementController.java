package com.gymmanager.controller;

import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Abonnement.TypeAbonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.service.AbonnementService;
import com.gymmanager.service.MembreService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Contrôleur JavaFX pour la gestion des abonnements.
 * Gère l'affichage, l'ajout et la suppression des abonnements.
 */
public class AbonnementController {

    private AbonnementService abonnementService;
    private MembreService membreService;
    private TableView<Abonnement> tableau;
    private ObservableList<Abonnement> donnees;

    private ComboBox<Membre> cbMembre;
    private ComboBox<TypeAbonnement> cbType;
    private Label lblMessage;

    /**
     * Constructeur — injecte les services nécessaires.
     * @param abonnementService service de gestion des abonnements
     * @param membreService service de gestion des membres
     */
    public AbonnementController(AbonnementService abonnementService, MembreService membreService) {
        this.abonnementService = abonnementService;
        this.membreService = membreService;
    }

    /**
     * Retourne la vue complète de gestion des abonnements.
     * @return VBox contenant tous les composants
     */
    public VBox getVue() {
        VBox vue = new VBox(15);
        vue.setPadding(new Insets(20));

        Label titre = new Label("Gestion des Abonnements");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        HBox barreActions = creerBarreActions();
        tableau = creerTableau();
        donnees = FXCollections.observableArrayList(abonnementService.getTousAbonnements());
        tableau.setItems(donnees);

        VBox formulaire = creerFormulaire();

        vue.getChildren().addAll(titre, barreActions, tableau, formulaire);
        return vue;
    }

    /**
     * Crée la barre d'actions avec les filtres.
     * @return HBox contenant les boutons de filtre
     */
    private HBox creerBarreActions() {
        HBox barre = new HBox(10);
        barre.setAlignment(Pos.CENTER_LEFT);

        Button btnTous = new Button("📋 Tous");
        btnTous.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        btnTous.setOnAction(e -> donnees.setAll(abonnementService.getTousAbonnements()));

        Button btnActifs = new Button("✅ Actifs");
        btnActifs.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");
        btnActifs.setOnAction(e -> donnees.setAll(abonnementService.getAbonnementsActifs()));

        Button btnExpires = new Button("❌ Expirés");
        btnExpires.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
        btnExpires.setOnAction(e -> donnees.setAll(abonnementService.getAbonnementsExpires()));

        Button btnActualiser = new Button("🔄 Actualiser");
        btnActualiser.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white;");
        btnActualiser.setOnAction(e -> donnees.setAll(abonnementService.getTousAbonnements()));

        barre.getChildren().addAll(btnTous, btnActifs, btnExpires, btnActualiser);
        return barre;
    }

    /**
     * Crée le tableau d'affichage des abonnements.
     * @return TableView configuré
     */
    @SuppressWarnings("unchecked")
    private TableView<Abonnement> creerTableau() {
        TableView<Abonnement> table = new TableView<>();
        table.setMinHeight(250);
        table.setPrefHeight(300);
        table.setMaxHeight(350);

        TableColumn<Abonnement, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colId.setPrefWidth(50);

        TableColumn<Abonnement, String> colMembre = new TableColumn<>("Membre");
        colMembre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMembre().toString()));
        colMembre.setPrefWidth(160);

        TableColumn<Abonnement, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().toString()));
        colType.setPrefWidth(120);

        TableColumn<Abonnement, String> colDebut = new TableColumn<>("Début");
        colDebut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDateDebut().toString()));
        colDebut.setPrefWidth(100);

        TableColumn<Abonnement, String> colFin = new TableColumn<>("Fin");
        colFin.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDateFin().toString()));
        colFin.setPrefWidth(100);

        TableColumn<Abonnement, String> colPrix = new TableColumn<>("Prix (DH)");
        colPrix.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getPrix())));
        colPrix.setPrefWidth(90);

        TableColumn<Abonnement, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().estExpire() ? "❌ Expiré" : "✅ Actif"));
        colStatut.setPrefWidth(90);

        table.getColumns().addAll(colId, colMembre, colType, colDebut, colFin, colPrix, colStatut);
        return table;
    }

    /**
     * Crée le formulaire d'ajout d'abonnement.
     * @return VBox contenant le formulaire
     */
    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: #F8F9FA; -fx-background-radius: 8;");

        Label titrForm = new Label("Ajouter un abonnement");
        titrForm.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);

        cbMembre = new ComboBox<>();
        cbMembre.setItems(FXCollections.observableArrayList(membreService.getTousMembres()));
        cbMembre.setPromptText("Sélectionner un membre");
        cbMembre.setPrefWidth(200);

        cbType = new ComboBox<>();
        cbType.setItems(FXCollections.observableArrayList(TypeAbonnement.values()));
        cbType.setPromptText("Type d'abonnement");
        cbType.setPrefWidth(200);

        grille.add(new Label("Membre :"), 0, 0);
        grille.add(cbMembre, 1, 0);
        grille.add(new Label("Type :"), 2, 0);
        grille.add(cbType, 3, 0);

        lblMessage = new Label();

        HBox boutons = new HBox(10);

        Button btnAjouter = new Button("➕ Ajouter");
        btnAjouter.setStyle("-fx-background-color: #2C3E50; -fx-text-fill: white; -fx-font-size: 13px;");

        Button btnSupprimer = new Button("🗑 Supprimer");
        btnSupprimer.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-size: 13px;");

        Button btnVider = new Button("🔲 Vider");
        btnVider.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-font-size: 13px;");

        btnAjouter.setOnAction(e -> {
            try {
                Membre membre = cbMembre.getValue();
                TypeAbonnement type = cbType.getValue();
                if (membre == null) throw new IllegalArgumentException("Sélectionnez un membre");
                if (type == null) throw new IllegalArgumentException("Sélectionnez un type");
                abonnementService.ajouterAbonnement(membre, type);
                donnees.setAll(abonnementService.getTousAbonnements());
                cbMembre.setValue(null);
                cbType.setValue(null);
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Abonnement ajouté avec succès !");
            } catch (Exception ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ " + ex.getMessage());
            }
        });

        btnSupprimer.setOnAction(e -> {
            Abonnement selectionne = tableau.getSelectionModel().getSelectedItem();
            if (selectionne != null) {
                abonnementService.supprimerAbonnement(selectionne.getId());
                donnees.setAll(abonnementService.getTousAbonnements());
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Abonnement supprimé !");
            } else {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Sélectionnez un abonnement à supprimer !");
            }
        });

        btnVider.setOnAction(e -> {
            cbMembre.setValue(null);
            cbType.setValue(null);
            tableau.getSelectionModel().clearSelection();
            lblMessage.setText("");
        });

        boutons.getChildren().addAll(btnAjouter, btnSupprimer, btnVider);
        form.getChildren().addAll(titrForm, grille, boutons, lblMessage);
        return form;
    }
}