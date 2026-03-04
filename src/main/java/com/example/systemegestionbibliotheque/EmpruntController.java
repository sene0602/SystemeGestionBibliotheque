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

public class EmpruntController {

    @FXML private TableView<Emprunt> tableEmprunts;
    @FXML private TableColumn<Emprunt, String> colLivre;
    @FXML private TableColumn<Emprunt, String> colAdherent;
    @FXML private TableColumn<Emprunt, String> colDateEmprunt;
    @FXML private TableColumn<Emprunt, String> colDateRetourPrevue;
    @FXML private TableColumn<Emprunt, String> colStatut;
    @FXML private TableColumn<Emprunt, String> colPenalite;
    @FXML private Label lblEnCours;
    @FXML private Label lblRetards;

    private EmpruntDAO empruntDAO;
    private EntityManager em;

    @FXML
    public void initialize() {
        em = HibernateUtil.getEntityManager();
        empruntDAO = new EmpruntDAO(em);

        if (colLivre != null)
            colLivre.setCellValueFactory(c -> c.getValue().livreProperty());
        if (colAdherent != null)
            colAdherent.setCellValueFactory(c -> c.getValue().adherentProperty());
        if (colDateEmprunt != null)
            colDateEmprunt.setCellValueFactory(c -> c.getValue().dateEmpruntProperty());
        if (colDateRetourPrevue != null)
            colDateRetourPrevue.setCellValueFactory(c -> c.getValue().dateRetourPrevueProperty());
        if (colStatut != null) {
            colStatut.setCellValueFactory(c -> c.getValue().statutProperty());
            colStatut.setCellFactory(col -> new TableCell<>() {
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) { setText(null); setStyle(""); }
                    else {
                        setText(item);
                        switch (item) {
                            case "En retard" -> setStyle("-fx-text-fill:red;-fx-font-weight:bold;");
                            case "Retourne"  -> setStyle("-fx-text-fill:green;");
                            default          -> setStyle("-fx-text-fill:#1A2A4A;");
                        }
                    }
                }
            });
        }
        if (colPenalite != null)
            colPenalite.setCellValueFactory(c -> c.getValue().penaliteProperty());

        chargerTous();
        majCompteurs();
    }

    private void chargerTous() { charger(empruntDAO.findAll()); }

    @FXML private void filtrerTous()     { charger(empruntDAO.findAll()); }
    @FXML private void filtrerEnCours()  { charger(empruntDAO.findEnCours()); }
    @FXML private void filtrerRetards()  { charger(empruntDAO.findEnRetard()); }

    private void charger(List<Emprunt> list) {
        ObservableList<Emprunt> ol = FXCollections.observableArrayList(list);
        if (tableEmprunts != null) tableEmprunts.setItems(ol);
    }

    private void majCompteurs() {
        if (lblEnCours != null) lblEnCours.setText("En cours : " + empruntDAO.countEnCours());
        if (lblRetards != null) lblRetards.setText("Retards : " + empruntDAO.countRetards());
    }

    @FXML
    private void nouvelEmprunt(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("formulaire_emprunt.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    HelloApplication.class.getResource("/style.css").toExternalForm());
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvel emprunt");
            stage.setScene(scene);
            stage.showAndWait();
            chargerTous();
            majCompteurs();
        } catch (IOException e) {
            e.printStackTrace();
            alerte("Erreur", "Impossible d'ouvrir le formulaire d'emprunt.");
        }
    }

    @FXML
    private void enregistrerRetour() {
        if (tableEmprunts == null) return;
        Emprunt sel = tableEmprunts.getSelectionModel().getSelectedItem();
        if (sel == null) { alerte("Erreur", "Selectionnez un emprunt dans la liste."); return; }
        if (sel.getDateRetourEffective() != null) {
            alerte("Info", "Cet emprunt a deja ete retourne."); return;
        }

        double penalite = sel.calculerPenalite();
        String msg = "Confirmer le retour de \"" + sel.getLivre().getTitre() + "\" ?"
                + (penalite > 0 ? "\nPenalite calculee : " + penalite + " FCFA" : "\nAucune penalite.");

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer le retour");
        confirm.setHeaderText(null);
        confirm.setContentText(msg);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                empruntDAO.enregistrerRetour(sel);
                chargerTous();
                majCompteurs();
                alerte("Succes", "Retour enregistre !"
                        + (penalite > 0 ? "\nPenalite : " + penalite + " FCFA" : ""));
            }
        });
    }

    @FXML
    private void retourDashboard(ActionEvent event) {
        try {
            javafx.scene.Parent root = FXMLLoader.load(
                    getClass().getResource("dashboard_admin.fxml"));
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
        a.setTitle(titre);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
