package com.example.systemegestionbibliotheque;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // ✅ Création automatique de la BDD + compte admin par défaut
        HibernateUtil.initialiserAdmin();

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("login.fxml")
        );

        Scene scene = new Scene(loader.load(), 700, 600);

        scene.getStylesheets().add(
                HelloApplication.class
                        .getResource("/style.css")
                        .toExternalForm()
        );

        stage.setTitle("Bibliothèque Municipale de Dakar");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    // ✅ Fermeture propre de la connexion BDD à la fin
    @Override
    public void stop() throws Exception {
        HibernateUtil.shutdown();
        super.stop();
    }

    public static void main(String[] args) {
        launch();
    }
}