package com.example.systemegestionbibliotheque;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import jakarta.persistence.EntityManager;
import java.net.URL;

public class HelloController {

    @FXML private TextField txtLogin;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblErreur;

    @FXML
    protected void onHelloButtonClick(ActionEvent event) {
        String login = txtLogin.getText().trim();
        String motDePasse = txtPassword.getText().trim();

        if (login.isEmpty() || motDePasse.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs !");
            return;
        }

        EntityManager em = HibernateUtil.getEntityManager();
        try {
            UtilisateurDAO dao = new UtilisateurDAO(em);

            System.out.println(">>> [LOGIN] Tentative pour login='" + login + "'");
            Utilisateur user = dao.login(login, motDePasse);
            System.out.println(">>> [LOGIN] Résultat : " + (user != null ? "OK profil=" + user.getProfil() : "ECHEC"));

            if (user != null) {
                Session.setUtilisateur(user);
                Profil profil = Profil.valueOf(user.getProfil());
                System.out.println(">>> [PROFIL] " + profil);

                switch (profil) {
                    case ADMIN -> {
                        System.out.println(">>> Ouverture dashboard_admin.fxml...");
                        ouvrirFenetre(event, "dashboard_admin.fxml", "Dashboard Admin");
                    }
                    case BIBLIOTHECAIRE -> {
                        System.out.println(">>> Ouverture dashboard_biblio.fxml...");
                        ouvrirFenetre(event, "dashboard_biblio.fxml", "Dashboard Bibliothécaire");
                    }
                }
            } else {
                afficherErreur("Login ou mot de passe incorrect !");
                txtPassword.clear();
            }

        } catch (Exception e) {
            System.out.println(">>> [ERREUR GLOBALE] :");
            e.printStackTrace();
            afficherErreur("Erreur : " + e.getMessage());
        } finally {
            try { em.close(); } catch (Exception ignored) {}
        }
    }

    private void ouvrirFenetre(ActionEvent event, String fxml, String titre) {
        try {
            URL ressource = getClass().getResource(fxml);
            System.out.println(">>> [FXML] URL = " + ressource);

            if (ressource == null) {
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setContentText("FXML introuvable : " + fxml);
                a.showAndWait();
                return;
            }

            FXMLLoader loader = new FXMLLoader(ressource);
            Parent root = loader.load();

            Stage stage = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();

            Scene scene = new Scene(root);
            URL css = HelloApplication.class.getResource("/style.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            stage.setTitle("Bibliothèque — " + titre);
            stage.setResizable(true);
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            System.out.println(">>> [ERREUR ouvrirFenetre] " + fxml + " :");
            e.printStackTrace();
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Erreur navigation");
            a.setHeaderText("Impossible d'ouvrir : " + fxml);
            a.setContentText(e.getClass().getSimpleName() + " : " + e.getMessage());
            a.showAndWait();
        }
    }

    private void afficherErreur(String message) {
        if (lblErreur != null) {
            lblErreur.setText(message);
            lblErreur.setVisible(true);
            lblErreur.setManaged(true);
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }
}


