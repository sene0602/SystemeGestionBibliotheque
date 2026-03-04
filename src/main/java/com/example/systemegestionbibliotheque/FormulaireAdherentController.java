package com.example.systemegestionbibliotheque;
import jakarta.persistence.EntityManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;
public class FormulaireAdherentController {
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtAdresse;
    @FXML private TextField txtMatricule;
    @FXML private Label lblTitre;
    private Adherent adherent;
    private AdherentDAO adherentDAO;
    private EntityManager em;
    @FXML
    public void initialize() {
        em = HibernateUtil.getEntityManager();
        adherentDAO = new AdherentDAO(em);
        if (txtMatricule != null) {
            txtMatricule.setText(adherentDAO.genererMatricule());
            txtMatricule.setEditable(false);
            txtMatricule.setStyle("-fx-background-color:#f0ede5;");
        }
    }
    public void setAdherent(Adherent a) {
        this.adherent = a;
        if (a != null) {
            if (lblTitre != null) lblTitre.setText("Modifier l'adherent");
            txtNom.setText(a.getNom());
            txtPrenom.setText(a.getPrenom());
            if (txtEmail != null) txtEmail.setText(a.getEmail() != null ? a.getEmail() : "");
            if (txtTelephone != null) txtTelephone.setText(a.getTelephone() != null ? a.getTelephone() : "");
            if (txtAdresse != null) txtAdresse.setText(a.getAdresse() != null ? a.getAdresse() : "");
            if (txtMatricule != null) txtMatricule.setText(a.getMatricule());
        }
    }
    @FXML
    public void enregistrer() {
        if (txtNom.getText().isEmpty() || txtPrenom.getText().isEmpty()) {
            alerte(Alert.AlertType.ERROR, "Erreur", "Nom et prenom sont obligatoires.");
            return;
        }
        try {
            if (adherent == null) {
                Adherent n = new Adherent();
                n.setMatricule(txtMatricule != null ? txtMatricule.getText() : adherentDAO.genererMatricule());
                n.setNom(txtNom.getText().trim());
                n.setPrenom(txtPrenom.getText().trim());
                n.setEmail(txtEmail != null ? txtEmail.getText().trim() : "");
                n.setTelephone(txtTelephone != null ? txtTelephone.getText().trim() : "");
                n.setAdresse(txtAdresse != null ? txtAdresse.getText().trim() : "");
                n.setDateInscription(LocalDate.now());
                n.setActif(true);
                adherentDAO.inserer(n);
                alerte(Alert.AlertType.INFORMATION, "Succes", "Adherent ajoute avec succes !");
            } else {
                adherent.setNom(txtNom.getText().trim());
                adherent.setPrenom(txtPrenom.getText().trim());
                if (txtEmail != null) adherent.setEmail(txtEmail.getText().trim());
                if (txtTelephone != null) adherent.setTelephone(txtTelephone.getText().trim());
                if (txtAdresse != null) adherent.setAdresse(txtAdresse.getText().trim());
                adherentDAO.modifier(adherent);
                alerte(Alert.AlertType.INFORMATION, "Succes", "Adherent modifie avec succes !");
            }
            fermer();
        } catch (Exception e) {
            e.printStackTrace();
            alerte(Alert.AlertType.ERROR, "Erreur", "Erreur : " + e.getMessage());
        }
    }
    @FXML public void annuler() { fermer(); }
    private void fermer() {
        if (em != null && em.isOpen()) em.close();
        ((Stage) txtNom.getScene().getWindow()).close();
    }
    private void alerte(Alert.AlertType t, String ti, String m) {
        Alert a = new Alert(t); a.setTitle(ti); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
}

