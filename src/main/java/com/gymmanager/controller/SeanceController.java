package com.gymmanager.controller;

import com.gymmanager.model.Coach;
import com.gymmanager.model.Seance;
import com.gymmanager.model.Seance.TypeSeance;
import com.gymmanager.service.CoachService;
import com.gymmanager.service.SeanceService;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Contrôleur JavaFX pour la gestion des séances.
 * Gère l'affichage, l'ajout, la modification et la suppression des séances.
 */
public class SeanceController {

    private SeanceService seanceService;
    private CoachService coachService;
    private TableView<Seance> tableau;
    private ObservableList<Seance> donnees;

    private TextField txtTitre;
    private TextField txtDuree;
    private TextField txtCapacite;
    private ComboBox<TypeSeance> cbType;
    private ComboBox<Coach> cbCoach;
    private Label lblMessage;
    private Seance seanceEnCoursDeModification = null;

    /**
     * Constructeur — injecte les services nécessaires.
     * @param seanceService service de gestion des séances
     * @param coachService service de gestion des coachs
     */
    public SeanceController(SeanceService seanceService, CoachService coachService) {
        this.seanceService = seanceService;
        this.coachService = coachService;
    }

    /**
     * Retourne la vue complète de gestion des séances.
     * @return VBox contenant tous les composants
     */
    public VBox getVue() {
        VBox vue = new VBox(15);
        vue.setPadding(new Insets(20));

        Label titre = new Label("Gestion des Séances");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        Button btnActualiser = new Button("🔄 Actualiser");
        btnActualiser.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");
        btnActualiser.setOnAction(e -> {
            donnees.setAll(seanceService.getToutesSeances());
            viderFormulaire();
        });

        tableau = creerTableau();
        donnees = FXCollections.observableArrayList(seanceService.getToutesSeances());
        tableau.setItems(donnees);

        tableau.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) remplirFormulaire(selected);
        });

        VBox formulaire = creerFormulaire();

        vue.getChildren().addAll(titre, btnActualiser, tableau, formulaire);
        return vue;
    }

    /**
     * Crée le tableau d'affichage des séances.
     * @return TableView configuré
     */
    @SuppressWarnings("unchecked")
    private TableView<Seance> creerTableau() {
        TableView<Seance> table = new TableView<>();
        table.setMinHeight(250);
        table.setPrefHeight(300);
        table.setMaxHeight(350);

        TableColumn<Seance, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colId.setPrefWidth(40);

        TableColumn<Seance, String> colTitre = new TableColumn<>("Titre");
        colTitre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitre()));
        colTitre.setPrefWidth(130);

        TableColumn<Seance, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().toString()));
        colType.setPrefWidth(100);

        TableColumn<Seance, String> colCoach = new TableColumn<>("Coach");
        colCoach.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCoach().toString()));
        colCoach.setPrefWidth(150);

        TableColumn<Seance, String> colDate = new TableColumn<>("Date & Heure");
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getDateHeure().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        colDate.setPrefWidth(130);

        TableColumn<Seance, String> colDuree = new TableColumn<>("Durée (min)");
        colDuree.setCellValueFactory(d -> new SimpleStringProperty(
            String.valueOf(d.getValue().getDureeMinutes())));
        colDuree.setPrefWidth(90);

        TableColumn<Seance, String> colPlaces = new TableColumn<>("Places");
        colPlaces.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getMembres().size() + "/" + d.getValue().getCapaciteMax()));
        colPlaces.setPrefWidth(70);

        table.getColumns().addAll(colId, colTitre, colType, colCoach, colDate, colDuree, colPlaces);
        return table;
    }

    /**
     * Crée le formulaire d'ajout et de modification des séances.
     * @return VBox contenant le formulaire
     */
    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: #F8F9FA; -fx-background-radius: 8;");

        Label titrForm = new Label("Ajouter / Modifier une séance");
        titrForm.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);

        txtTitre = new TextField();
        txtTitre.setPromptText("Titre de la séance");

        cbType = new ComboBox<>();
        cbType.setItems(FXCollections.observableArrayList(TypeSeance.values()));
        cbType.setPromptText("Type de séance");

        cbCoach = new ComboBox<>();
        cbCoach.setItems(FXCollections.observableArrayList(coachService.getTousCoachs()));
        cbCoach.setPromptText("Sélectionner un coach");

        txtDuree = new TextField();
        txtDuree.setPromptText("Durée (minutes)");

        txtCapacite = new TextField();
        txtCapacite.setPromptText("Capacité max");

        grille.add(new Label("Titre :"), 0, 0);
        grille.add(txtTitre, 1, 0);
        grille.add(new Label("Type :"), 2, 0);
        grille.add(cbType, 3, 0);
        grille.add(new Label("Coach :"), 0, 1);
        grille.add(cbCoach, 1, 1);
        grille.add(new Label("Durée (min) :"), 2, 1);
        grille.add(txtDuree, 3, 1);
        grille.add(new Label("Capacité :"), 0, 2);
        grille.add(txtCapacite, 1, 2);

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
                if (cbCoach.getValue() == null) throw new IllegalArgumentException("Sélectionnez un coach");
                if (cbType.getValue() == null) throw new IllegalArgumentException("Sélectionnez un type");
                int duree = Integer.parseInt(txtDuree.getText());
                int capacite = Integer.parseInt(txtCapacite.getText());
                seanceService.ajouterSeance(
                    txtTitre.getText(), cbType.getValue(),
                    cbCoach.getValue(), LocalDateTime.now().plusDays(1),
                    duree, capacite
                );
                donnees.setAll(seanceService.getToutesSeances());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Séance ajoutée avec succès !");
            } catch (NumberFormatException ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Durée et capacité doivent être des nombres !");
            } catch (Exception ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ " + ex.getMessage());
            }
        });

        btnModifier.setOnAction(e -> {
            if (seanceEnCoursDeModification == null) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Sélectionnez une séance à modifier !");
                return;
            }
            try {
                int duree = Integer.parseInt(txtDuree.getText());
                int capacite = Integer.parseInt(txtCapacite.getText());
                seanceEnCoursDeModification.setTitre(txtTitre.getText());
                seanceEnCoursDeModification.setCoach(cbCoach.getValue());
                seanceEnCoursDeModification.setDateHeure(LocalDateTime.now().plusDays(1));
                seanceService.modifierSeance(seanceEnCoursDeModification);
                donnees.setAll(seanceService.getToutesSeances());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Séance modifiée avec succès !");
            } catch (NumberFormatException ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Durée et capacité doivent être des nombres !");
            } catch (Exception ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ " + ex.getMessage());
            }
        });

        btnSupprimer.setOnAction(e -> {
            Seance selectionne = tableau.getSelectionModel().getSelectedItem();
            if (selectionne != null) {
                seanceService.supprimerSeance(selectionne.getId());
                donnees.setAll(seanceService.getToutesSeances());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Séance supprimée !");
            } else {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Sélectionnez une séance à supprimer !");
            }
        });

        btnVider.setOnAction(e -> viderFormulaire());

        boutons.getChildren().addAll(btnAjouter, btnModifier, btnSupprimer, btnVider);
        form.getChildren().addAll(titrForm, grille, boutons, lblMessage);
        return form;
    }

    /**
     * Remplit le formulaire avec les données de la séance sélectionnée.
     * @param seance la séance sélectionnée
     */
    private void remplirFormulaire(Seance seance) {
        seanceEnCoursDeModification = seance;
        txtTitre.setText(seance.getTitre());
        cbType.setValue(seance.getType());
        cbCoach.setValue(seance.getCoach());
        txtDuree.setText(String.valueOf(seance.getDureeMinutes()));
        txtCapacite.setText(String.valueOf(seance.getCapaciteMax()));
        lblMessage.setText("");
    }

    /**
     * Vide tous les champs du formulaire.
     */
    private void viderFormulaire() {
        seanceEnCoursDeModification = null;
        txtTitre.clear();
        cbType.setValue(null);
        cbCoach.setValue(null);
        txtDuree.clear();
        txtCapacite.clear();
        tableau.getSelectionModel().clearSelection();
        lblMessage.setText("");
    }
}