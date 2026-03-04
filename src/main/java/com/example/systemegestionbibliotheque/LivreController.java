package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class LivreController {

    @FXML private TableView<Livre> tableLivres;
    @FXML private TableColumn<Livre, String>  colIsbn;
    @FXML private TableColumn<Livre, String>  colTitre;
    @FXML private TableColumn<Livre, String>  colAuteur;
    @FXML private TableColumn<Livre, String>  colCategorie;
    @FXML private TableColumn<Livre, Integer> colExemplaires;
    @FXML private TableColumn<Livre, Boolean> colDisponible;
    @FXML private TextField txtRecherche;

    private LivreDAO livreDAO;
    private EntityManager em;
    private ObservableList<Livre> livresList;

    @FXML
    public void initialize() {
        em = HibernateUtil.getEntityManager();
        livreDAO = new LivreDAO(em);

        if (colIsbn != null)
            colIsbn.setCellValueFactory(c ->
                    new javafx.beans.property.SimpleStringProperty(c.getValue().getIsbn()));
        if (colTitre != null)
            colTitre.setCellValueFactory(c ->
                    new javafx.beans.property.SimpleStringProperty(c.getValue().getTitre()));
        if (colAuteur != null)
            colAuteur.setCellValueFactory(c ->
                    new javafx.beans.property.SimpleStringProperty(c.getValue().getAuteur()));
        if (colCategorie != null)
            colCategorie.setCellValueFactory(c ->
                    new javafx.beans.property.SimpleStringProperty(c.getValue().getCategorie()));
        if (colExemplaires != null)
            colExemplaires.setCellValueFactory(c ->
                    new javafx.beans.property.SimpleIntegerProperty(
                            c.getValue().getNombreExemplaires()).asObject());
        if (colDisponible != null) {
            colDisponible.setCellValueFactory(c ->
                    new javafx.beans.property.SimpleBooleanProperty(
                            c.getValue().isDisponible()).asObject());
            colDisponible.setCellFactory(col -> new TableCell<>() {
                protected void updateItem(Boolean item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) { setText(null); setStyle(""); }
                    else {
                        setText(item ? "Disponible" : "Indisponible");
                        setStyle(item ? "-fx-text-fill:green;" : "-fx-text-fill:red;");
                    }
                }
            });
        }

        chargerLivres();
    }

    private void chargerLivres() {
        List<Livre> list = livreDAO.listerTous();
        livresList = FXCollections.observableArrayList(list);
        if (tableLivres != null) tableLivres.setItems(livresList);
    }

    @FXML
    private void ajouterLivre() {
        // ✅ Le bibliothécaire ne peut pas ajouter de livre
        if (Session.estBibliothecaire()) {
            alerte("Acces refuse", "Les bibliothecaires ne peuvent pas ajouter de livres.");
            return;
        }
        ouvrirFormulaire(null);
    }

    @FXML
    private void modifierLivre() {
        // ✅ Le bibliothécaire ne peut pas modifier de livre
        if (Session.estBibliothecaire()) {
            alerte("Acces refuse", "Les bibliothecaires ne peuvent pas modifier de livres.");
            return;
        }
        Livre sel = tableLivres != null
                ? tableLivres.getSelectionModel().getSelectedItem() : null;
        if (sel == null) { alerte("Erreur", "Selectionnez un livre."); return; }
        ouvrirFormulaire(sel);
    }

    private void ouvrirFormulaire(Livre livre) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("formulaire_livre.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    HelloApplication.class.getResource("/style.css").toExternalForm());
            FormulaireLivreController ctrl = loader.getController();
            if (livre != null) ctrl.setLivre(livre);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(livre == null ? "Ajouter un livre" : "Modifier le livre");
            stage.setScene(scene);
            stage.showAndWait();
            chargerLivres();
        } catch (IOException e) {
            e.printStackTrace();
            alerte("Erreur", "Impossible d'ouvrir le formulaire.");
        }
    }

    @FXML
    private void supprimerLivre() {
        // ✅ Vérification du profil — bibliothécaire bloqué
        if (Session.estBibliothecaire()) {
            alerte("Acces refuse", "Les bibliothecaires ne peuvent pas supprimer des livres.");
            return;
        }

        Livre sel = tableLivres != null
                ? tableLivres.getSelectionModel().getSelectedItem() : null;
        if (sel == null) { alerte("Erreur", "Selectionnez un livre."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer le livre \"" + sel.getTitre() + "\" ?");
        Optional<ButtonType> r = confirm.showAndWait();
        if (r.isPresent() && r.get() == ButtonType.OK) {
            livreDAO.supprimer(sel);
            chargerLivres();
        }
    }

    @FXML
    private void rechercherLivre() {
        String mc = txtRecherche != null ? txtRecherche.getText().trim() : "";
        List<Livre> list = mc.isEmpty()
                ? livreDAO.listerTous() : livreDAO.rechercher(mc);
        livresList = FXCollections.observableArrayList(list);
        if (tableLivres != null) tableLivres.setItems(livresList);
    }

    @FXML
    private void retourDashboard(ActionEvent event) {
        // ✅ Retour vers le bon dashboard selon le profil connecté
        String fxml = Session.estAdmin() ? "dashboard_admin.fxml" : "dashboard_biblio.fxml";
        try {
            javafx.scene.Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    HelloApplication.class.getResource("/style.css").toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void alerte(String titre, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titre); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }
}