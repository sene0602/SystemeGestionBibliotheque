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
public class DashboardAdminController {
    @FXML private Label lblBienvenue;
    @FXML private Label lblNbLivres;
    @FXML private Label lblNbAdherents;
    @FXML private Label lblNbEmprunts;
    @FXML private Label lblNbRetards;
    @FXML
    public void initialize() {
        Utilisateur u = Session.getUtilisateur();
        if (u != null && lblBienvenue != null)
            lblBienvenue.setText("Bienvenue, " + u.getPrenom() + " " + u.getNom());
        chargerStats();
    }
    private void chargerStats() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            long nbLivres = em.createQuery("SELECT COUNT(l) FROM Livre l", Long.class).getSingleResult();
            long nbAdherents = new AdherentDAO(em).countTotal();
            long nbEmprunts = new EmpruntDAO(em).countDuMois();
            long nbRetards = new EmpruntDAO(em).countRetards();
            if (lblNbLivres != null) lblNbLivres.setText(String.valueOf(nbLivres));
            if (lblNbAdherents != null) lblNbAdherents.setText(String.valueOf(nbAdherents));
            if (lblNbEmprunts != null) lblNbEmprunts.setText(String.valueOf(nbEmprunts));
            if (lblNbRetards != null) lblNbRetards.setText(String.valueOf(nbRetards));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
    @FXML private void ouvrirDashboard(ActionEvent e) { go(e, "dashboard_admin.fxml", "Dashboard"); }
    @FXML private void ouvrirUtilisateurs(ActionEvent e) { go(e, "utilisateurs.fxml", "Utilisateurs"); }
    @FXML private void ouvrirLivres(ActionEvent e) { go(e, "livres.fxml", "Livres"); }
    @FXML private void ouvrirAdherents(ActionEvent e) { go(e, "adherents.fxml", "Adherents"); }
    @FXML private void ouvrirEmprunts(ActionEvent e) { go(e, "emprunts.fxml", "Emprunts"); }
    @FXML private void deconnexion(ActionEvent e) { Session.deconnexion(); go(e, "login.fxml", "Connexion"); }
    private void go(ActionEvent event, String fxml, String titre) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(HelloApplication.class.getResource("/style.css").toExternalForm());
            stage.setTitle("Bibliotheque — " + titre);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ex) { ex.printStackTrace(); }
    }
}
