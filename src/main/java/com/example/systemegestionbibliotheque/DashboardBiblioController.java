package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.io.IOException;

public class DashboardBiblioController {

    @FXML private Label lblBienvenue;
    @FXML private Label lblNbEmprunts;
    @FXML private Label lblNbRetards;

    @FXML
    public void initialize() {
        // Afficher le nom de l'utilisateur connecté
        Utilisateur u = Session.getUtilisateur();
        if (u != null && lblBienvenue != null)
            lblBienvenue.setText("Bienvenue, " + u.getPrenom() + " " + u.getNom());

        // Charger les statistiques
        chargerStats();
    }

    private void chargerStats() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            EmpruntDAO empruntDAO = new EmpruntDAO(em);
            if (lblNbEmprunts != null)
                lblNbEmprunts.setText(String.valueOf(empruntDAO.countDuMois()));
            if (lblNbRetards != null)
                lblNbRetards.setText(String.valueOf(empruntDAO.countRetards()));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // ✅ Bouton "Tableau de bord" de la sidebar
    @FXML
    private void ouvrirDashboard(ActionEvent e) {
        go(e, "dashboard_biblio.fxml", "Dashboard");
    }

    // ✅ Consultation livres (pas de suppression pour le bibliothécaire)
    @FXML
    private void ouvrirLivres(ActionEvent e) {
        go(e, "livres.fxml", "Livres");
    }

    // ✅ Gestion adhérents
    @FXML
    private void ouvrirAdherents(ActionEvent e) {
        go(e, "adherents.fxml", "Adherents");
    }

    // ✅ Gestion emprunts
    @FXML
    private void ouvrirEmprunts(ActionEvent e) {
        go(e, "emprunts.fxml", "Emprunts");
    }

    // ✅ Déconnexion — efface la session et retourne au login
    @FXML
    private void deconnexion(ActionEvent e) {
        Session.deconnexion();
        go(e, "login.fxml", "Connexion");
    }

    // ✅ Méthode centrale de navigation
    private void go(ActionEvent event, String fxml, String titre) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    HelloApplication.class.getResource("/style.css").toExternalForm()
            );
            stage.setTitle("Bibliotheque — " + titre);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}