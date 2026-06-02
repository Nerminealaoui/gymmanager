package com.gymmanager.controller;

import com.gymmanager.model.Coach;
import com.gymmanager.service.CoachService;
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
 * Contrôleur JavaFX pour la gestion des coachs.
 * Gère l'affichage, l'ajout, la modification et la suppression des coachs.
 */
public class CoachController {

    private CoachService coachService;
    private TableView<Coach> tableau;
    private ObservableList<Coach> donnees;

    private TextField txtNom;
    private TextField txtPrenom;
    private TextField txtTel;
    private TextField txtSpec;
    private Label lblMessage;
    private Coach coachEnCoursDeModification = null;

    /**
     * Constructeur — injecte le service des coachs.
     * @param coachService service de gestion des coachs
     */
    public CoachController(CoachService coachService) {
        this.coachService = coachService;
    }

    /**
     * Retourne la vue complète de gestion des coachs.
     * @return VBox contenant tous les composants
     */
    public VBox getVue() {
        VBox vue = new VBox(15);
        vue.setPadding(new Insets(20));

        Label titre = new Label("Gestion des Coachs");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        Button btnActualiser = new Button("🔄 Actualiser");
        btnActualiser.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");
        btnActualiser.setOnAction(e -> {
            donnees.setAll(coachService.getTousCoachs());
            viderFormulaire();
        });

        tableau = creerTableau();
        donnees = FXCollections.observableArrayList(coachService.getTousCoachs());
        tableau.setItems(donnees);

        tableau.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) remplirFormulaire(selected);
        });

        VBox formulaire = creerFormulaire();

        vue.getChildren().addAll(titre, btnActualiser, tableau, formulaire);
        return vue;
    }

    /**
     * Crée le tableau d'affichage des coachs.
     * @return TableView configuré
     */
    @SuppressWarnings("unchecked")
    private TableView<Coach> creerTableau() {
        TableView<Coach> table = new TableView<>();
        table.setMinHeight(250);
        table.setPrefHeight(300);
        table.setMaxHeight(350);

        TableColumn<Coach, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colId.setPrefWidth(50);

        TableColumn<Coach, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));
        colNom.setPrefWidth(130);

        TableColumn<Coach, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrenom()));
        colPrenom.setPrefWidth(130);

        TableColumn<Coach, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelephone()));
        colTel.setPrefWidth(130);

        TableColumn<Coach, String> colSpec = new TableColumn<>("Spécialité");
        colSpec.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSpecialite()));
        colSpec.setPrefWidth(150);

        TableColumn<Coach, String> colDispo = new TableColumn<>("Disponible");
        colDispo.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().isDisponible() ? "✅ Oui" : "❌ Non"));
        colDispo.setPrefWidth(90);

        table.getColumns().addAll(colId, colNom, colPrenom, colTel, colSpec, colDispo);
        return table;
    }

    /**
     * Crée le formulaire d'ajout et de modification.
     * @return VBox contenant le formulaire
     */
    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: #F8F9FA; -fx-background-radius: 8;");

        Label titrForm = new Label("Ajouter / Modifier un coach");
        titrForm.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);

        txtNom = new TextField();
        txtNom.setPromptText("Nom");
        txtPrenom = new TextField();
        txtPrenom.setPromptText("Prénom");
        txtTel = new TextField();
        txtTel.setPromptText("Téléphone");
        txtSpec = new TextField();
        txtSpec.setPromptText("Spécialité");

        grille.add(new Label("Nom :"), 0, 0);
        grille.add(txtNom, 1, 0);
        grille.add(new Label("Prénom :"), 2, 0);
        grille.add(txtPrenom, 3, 0);
        grille.add(new Label("Téléphone :"), 0, 1);
        grille.add(txtTel, 1, 1);
        grille.add(new Label("Spécialité :"), 2, 1);
        grille.add(txtSpec, 3, 1);

        lblMessage = new Label();

        HBox boutons = new HBox(10);

        Button btnAjouter = new Button("➕ Ajouter");
        btnAjouter.setStyle("-fx-background-color: #2C3E50; -fx-text-fill: white; -fx-font-size: 13px;");

        Button btnModifier = new Button("✏️ Modifier");
        btnModifier.setStyle("-fx-background-color: #E67E22; -fx-text-fill: white; -fx-font-size: 13px;");

        Button btnSupprimer = new Button("🗑 Supprimer");
        btnSupprimer.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-size: 13px;");

        Button btnVider = new Button("🔲 Vider");
        btnVider.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-font-size: 13px;");

        btnAjouter.setOnAction(e -> {
            try {
                coachService.ajouterCoach(
                    txtNom.getText(), txtPrenom.getText(),
                    txtTel.getText(), txtSpec.getText()
                );
                donnees.setAll(coachService.getTousCoachs());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Coach ajouté avec succès !");
            } catch (Exception ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ " + ex.getMessage());
            }
        });

        btnModifier.setOnAction(e -> {
            if (coachEnCoursDeModification == null) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Sélectionnez un coach à modifier !");
                return;
            }
            try {
                coachEnCoursDeModification.setNom(txtNom.getText());
                coachEnCoursDeModification.setPrenom(txtPrenom.getText());
                coachEnCoursDeModification.setTelephone(txtTel.getText());
                coachEnCoursDeModification.setSpecialite(txtSpec.getText());
                coachService.modifierCoach(coachEnCoursDeModification);
                donnees.setAll(coachService.getTousCoachs());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Coach modifié avec succès !");
            } catch (Exception ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ " + ex.getMessage());
            }
        });

        btnSupprimer.setOnAction(e -> {
            Coach selectionne = tableau.getSelectionModel().getSelectedItem();
            if (selectionne != null) {
                coachService.supprimerCoach(selectionne.getId());
                donnees.setAll(coachService.getTousCoachs());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Coach supprimé !");
            } else {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Sélectionnez un coach à supprimer !");
            }
        });

        btnVider.setOnAction(e -> viderFormulaire());

        boutons.getChildren().addAll(btnAjouter, btnModifier, btnSupprimer, btnVider);
        form.getChildren().addAll(titrForm, grille, boutons, lblMessage);
        return form;
    }

    /**
     * Remplit le formulaire avec les données du coach sélectionné.
     * @param coach le coach sélectionné
     */
    private void remplirFormulaire(Coach coach) {
        coachEnCoursDeModification = coach;
        txtNom.setText(coach.getNom());
        txtPrenom.setText(coach.getPrenom());
        txtTel.setText(coach.getTelephone());
        txtSpec.setText(coach.getSpecialite());
        lblMessage.setText("");
    }

    /**
     * Vide tous les champs du formulaire.
     */
    private void viderFormulaire() {
        coachEnCoursDeModification = null;
        txtNom.clear();
        txtPrenom.clear();
        txtTel.clear();
        txtSpec.clear();
        tableau.getSelectionModel().clearSelection();
        lblMessage.setText("");
    }
}