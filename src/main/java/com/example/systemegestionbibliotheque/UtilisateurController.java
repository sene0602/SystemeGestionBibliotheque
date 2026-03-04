package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class UtilisateurController {

    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colPrenom;
    @FXML private TableColumn<Utilisateur, String> colEmail;
    @FXML private TableColumn<Utilisateur, String> colLogin;
    @FXML private TableColumn<Utilisateur, String> colProfil;
    @FXML private TableColumn<Utilisateur, Boolean> colActif;

    private ObservableList<Utilisateur> utilisateursList;
    private UtilisateurDAO utilisateurDAO;
    private EntityManager em;

    public void initialize() {
        colNom.setCellValueFactory(c -> c.getValue().nomProperty());
        colPrenom.setCellValueFactory(c -> c.getValue().prenomProperty());
        colEmail.setCellValueFactory(c -> c.getValue().emailProperty());
        colLogin.setCellValueFactory(c -> c.getValue().loginProperty());
        colProfil.setCellValueFactory(c -> c.getValue().profilProperty());
        colActif.setCellValueFactory(c -> c.getValue().actifProperty());

        // Affichage Oui/Non pour la colonne Actif
        colActif.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    setText(item ? "Actif" : "Inactif");
                    setStyle(item ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
                }
            }
        });

        // ✅ Utiliser HibernateUtil au lieu de créer un nouveau EMF
        em = HibernateUtil.getEntityManager();
        utilisateurDAO = new UtilisateurDAO(em);
        chargerUtilisateurs();
    }

    private void chargerUtilisateurs() {
        List<Utilisateur> list = utilisateurDAO.findAll();
        utilisateursList = FXCollections.observableArrayList(list);
        tableUtilisateurs.setItems(utilisateursList);
    }

    @FXML
    private void ajouterUtilisateur() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("formulaire_utilisateur.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(HelloApplication.class.getResource("/style.css").toExternalForm());
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Ajouter un utilisateur");
            stage.setScene(scene);
            stage.showAndWait();
            chargerUtilisateurs();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    private void modifierUtilisateur() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { alerte("Erreur", "Veuillez sélectionner un utilisateur."); return; }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("formulaire_utilisateur.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(HelloApplication.class.getResource("/style.css").toExternalForm());
            FormulaireUtilisateurController ctrl = loader.getController();
            ctrl.setUtilisateur(selected);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Modifier l'utilisateur");
            stage.setScene(scene);
            stage.showAndWait();
            chargerUtilisateurs();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    private void supprimerUtilisateur() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { alerte("Erreur", "Veuillez sélectionner un utilisateur."); return; }

        // ✅ Confirmation avant suppression
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer l'utilisateur " + selected.getNom() + " ?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            utilisateurDAO.supprimer(selected);
            chargerUtilisateurs();
        }
    }

    @FXML
    private void changerEtat() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { alerte("Erreur", "Veuillez sélectionner un utilisateur."); return; }
        // ✅ mettreAJour() existe maintenant dans UtilisateurDAO
        selected.setActif(!selected.isActif());
        utilisateurDAO.mettreAJour(selected);
        chargerUtilisateurs();
    }

    @FXML
    private void resetPassword() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { alerte("Erreur", "Veuillez sélectionner un utilisateur."); return; }

        // ✅ Réinitialisation avec hashage BCrypt
        String mdpDefaut = "Biblio2024!";
        utilisateurDAO.reinitialiserMotDePasse(selected, mdpDefaut);
        alerte("Succès", "Mot de passe réinitialisé à : " + mdpDefaut + "\nL'utilisateur devra le changer.");
    }

    @FXML
    private void retourDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard_admin.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(HelloApplication.class.getResource("/style.css").toExternalForm());
            Stage stage = (Stage) tableUtilisateurs.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void alerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}