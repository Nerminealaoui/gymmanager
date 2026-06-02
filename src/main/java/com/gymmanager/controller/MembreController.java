package com.gymmanager.controller;

import com.gymmanager.model.Membre;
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
 * Contrôleur JavaFX pour la gestion des membres.
 * Gère l'affichage, l'ajout, la modification et la suppression des membres.
 */
public class MembreController {

    private MembreService membreService;
    private TableView<Membre> tableau;
    private ObservableList<Membre> donnees;

    // Champs du formulaire
    private TextField txtNom;
    private TextField txtPrenom;
    private TextField txtTel;
    private TextField txtEmail;
    private Label lblMessage;
    private Membre membreEnCoursDeModification = null;

    /**
     * Constructeur — injecte le service des membres.
     * @param membreService service de gestion des membres
     */
    public MembreController(MembreService membreService) {
        this.membreService = membreService;
    }

    /**
     * Retourne la vue complète de gestion des membres.
     * @return VBox contenant tous les composants
     */
    public VBox getVue() {
        VBox vue = new VBox(15);
        vue.setPadding(new Insets(20));

        Label titre = new Label("Gestion des Membres");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        HBox barreActions = creerBarreActions();
        tableau = creerTableau();
        VBox formulaire = creerFormulaire();

        donnees = FXCollections.observableArrayList(membreService.getTousMembres());
        tableau.setItems(donnees);

        // Remplir le formulaire au clic sur une ligne
        tableau.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) remplirFormulaire(selected);
        });

        vue.getChildren().addAll(titre, barreActions, tableau, formulaire);
        return vue;
    }

    /**
     * Crée la barre de recherche et d'actions.
     * @return HBox contenant les boutons d'action
     */
    private HBox creerBarreActions() {
        HBox barre = new HBox(10);
        barre.setAlignment(Pos.CENTER_LEFT);

        TextField recherche = new TextField();
        recherche.setPromptText("Rechercher un membre...");
        recherche.setPrefWidth(250);

        Button btnRechercher = new Button("🔍 Rechercher");
        btnRechercher.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        btnRechercher.setOnAction(e -> {
            String terme = recherche.getText();
            if (terme.isEmpty()) {
                donnees.setAll(membreService.getTousMembres());
            } else {
                donnees.setAll(membreService.rechercherMembres(terme));
            }
        });

        Button btnActualiser = new Button("🔄 Actualiser");
        btnActualiser.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");
        btnActualiser.setOnAction(e -> {
            donnees.setAll(membreService.getTousMembres());
            viderFormulaire();
        });

        barre.getChildren().addAll(recherche, btnRechercher, btnActualiser);
        return barre;
    }

    /**
     * Crée le tableau d'affichage des membres.
     * @return TableView configuré
     */
    @SuppressWarnings("unchecked")
    private TableView<Membre> creerTableau() {
        TableView<Membre> table = new TableView<>();
        table.setMinHeight(250);
        table.setPrefHeight(300);
        table.setMaxHeight(350);

        TableColumn<Membre, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colId.setPrefWidth(50);

        TableColumn<Membre, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));
        colNom.setPrefWidth(120);

        TableColumn<Membre, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrenom()));
        colPrenom.setPrefWidth(120);

        TableColumn<Membre, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelephone()));
        colTel.setPrefWidth(120);

        TableColumn<Membre, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colEmail.setPrefWidth(180);

        TableColumn<Membre, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().isActif() ? "✅ Actif" : "❌ Inactif"));
        colStatut.setPrefWidth(80);

        table.getColumns().addAll(colId, colNom, colPrenom, colTel, colEmail, colStatut);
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

        Label titrForm = new Label("Ajouter / Modifier un membre");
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
        txtEmail = new TextField();
        txtEmail.setPromptText("Email");

        grille.add(new Label("Nom :"), 0, 0);
        grille.add(txtNom, 1, 0);
        grille.add(new Label("Prénom :"), 2, 0);
        grille.add(txtPrenom, 3, 0);
        grille.add(new Label("Téléphone :"), 0, 1);
        grille.add(txtTel, 1, 1);
        grille.add(new Label("Email :"), 2, 1);
        grille.add(txtEmail, 3, 1);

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
                membreService.ajouterMembre(
                    txtNom.getText(), txtPrenom.getText(),
                    txtTel.getText(), txtEmail.getText()
                );
                donnees.setAll(membreService.getTousMembres());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Membre ajouté avec succès !");
            } catch (Exception ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ " + ex.getMessage());
            }
        });

        btnModifier.setOnAction(e -> {
            if (membreEnCoursDeModification == null) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Sélectionnez un membre à modifier !");
                return;
            }
            try {
                membreEnCoursDeModification.setNom(txtNom.getText());
                membreEnCoursDeModification.setPrenom(txtPrenom.getText());
                membreEnCoursDeModification.setTelephone(txtTel.getText());
                membreEnCoursDeModification.setEmail(txtEmail.getText());
                membreService.modifierMembre(membreEnCoursDeModification);
                donnees.setAll(membreService.getTousMembres());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Membre modifié avec succès !");
            } catch (Exception ex) {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ " + ex.getMessage());
            }
        });

        btnSupprimer.setOnAction(e -> {
            Membre selectionne = tableau.getSelectionModel().getSelectedItem();
            if (selectionne != null) {
                membreService.supprimerMembre(selectionne.getId());
                donnees.setAll(membreService.getTousMembres());
                viderFormulaire();
                lblMessage.setTextFill(Color.GREEN);
                lblMessage.setText("✅ Membre supprimé !");
            } else {
                lblMessage.setTextFill(Color.RED);
                lblMessage.setText("❌ Sélectionnez un membre à supprimer !");
            }
        });

        btnVider.setOnAction(e -> viderFormulaire());

        boutons.getChildren().addAll(btnAjouter, btnModifier, btnSupprimer, btnVider);
        form.getChildren().addAll(titrForm, grille, boutons, lblMessage);
        return form;
    }

    /**
     * Remplit le formulaire avec les données du membre sélectionné.
     * @param membre le membre sélectionné
     */
    private void remplirFormulaire(Membre membre) {
        membreEnCoursDeModification = membre;
        txtNom.setText(membre.getNom());
        txtPrenom.setText(membre.getPrenom());
        txtTel.setText(membre.getTelephone());
        txtEmail.setText(membre.getEmail());
        lblMessage.setText("");
    }

    /**
     * Vide tous les champs du formulaire.
     */
    private void viderFormulaire() {
        membreEnCoursDeModification = null;
        txtNom.clear();
        txtPrenom.clear();
        txtTel.clear();
        txtEmail.clear();
        tableau.getSelectionModel().clearSelection();
        lblMessage.setText("");
    }
}