module com.example.systemegestionbibliotheque {

    requires javafx.controls;
    requires javafx.fxml;

    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;

    // ✅ BCrypt pour le hashage des mots de passe
    requires jbcrypt;

    opens com.example.systemegestionbibliotheque
            to javafx.fxml, org.hibernate.orm.core;

    exports com.example.systemegestionbibliotheque;
}