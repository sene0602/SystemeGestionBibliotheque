package com.example.systemegestionbibliotheque;
import jakarta.persistence.EntityManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
public class FormulaireUtilisateurController {
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtLogin;
    @FXML private PasswordField txtMotDePasse;
    @FXML private ComboBox<String> comboProfil;
    @FXML private TextField txtEmail;
    @FXML private Label lblTitre;
    private Utilisateur utilisateur;
    private UtilisateurDAO utilisateurDAO;
    private EntityManager em;
    public void initialize() {
        em = HibernateUtil.getEntityManager();
        utilisateurDAO = new UtilisateurDAO(em);
        comboProfil.setItems(FXCollections.observableArrayList(Profil.ADMIN.name(), Profil.BIBLIOTHECAIRE.name()));
        comboProfil.getSelectionModel().select(Profil.BIBLIOTHECAIRE.name());
    }
    public void setUtilisateur(Utilisateur u) {
        this.utilisateur = u;
        if (u != null) {
            if (lblTitre != null) lblTitre.setText("Modifier l'utilisateur");
            txtNom.setText(u.getNom());
            txtPrenom.setText(u.getPrenom());
            txtLogin.setText(u.getLogin());
            txtMotDePasse.setPromptText("Laisser vide pour ne pas changer");
            if (txtEmail != null) txtEmail.setText(u.getEmail());
            comboProfil.setValue(u.getProfil());
        }
    }
    @FXML
    public void enregistrerUtilisateur() {
        if (txtNom.getText().isEmpty()||txtPrenom.getText().isEmpty()||txtLogin.getText().isEmpty()) {
            alerte(Alert.AlertType.ERROR,"Erreur","Nom, prenom et login sont obligatoires."); return;
        }
        if (comboProfil.getValue()==null) { alerte(Alert.AlertType.ERROR,"Erreur","Selectionnez un profil."); return; }
        try {
            if (utilisateur==null) {
                if (txtMotDePasse.getText().isEmpty()) { alerte(Alert.AlertType.ERROR,"Erreur","Mot de passe obligatoire."); return; }
                if (utilisateurDAO.loginExiste(txtLogin.getText().trim())) { alerte(Alert.AlertType.ERROR,"Erreur","Ce login existe deja !"); return; }
                Utilisateur n = new Utilisateur();
                n.setNom(txtNom.getText().trim()); n.setPrenom(txtPrenom.getText().trim());
                n.setLogin(txtLogin.getText().trim()); n.setMotDePasse(txtMotDePasse.getText().trim());
                n.setProfil(comboProfil.getValue()); n.setEmail(txtEmail!=null?txtEmail.getText().trim():"");
                n.setActif(true);
                utilisateurDAO.inserer(n);
                alerte(Alert.AlertType.INFORMATION,"Succes","Utilisateur ajoute !");
            } else {
                if (utilisateurDAO.loginExisteSaufId(txtLogin.getText().trim(),utilisateur.getId())) { alerte(Alert.AlertType.ERROR,"Erreur","Login deja utilise !"); return; }
                utilisateur.setNom(txtNom.getText().trim()); utilisateur.setPrenom(txtPrenom.getText().trim());
                utilisateur.setLogin(txtLogin.getText().trim()); utilisateur.setProfil(comboProfil.getValue());
                if (txtEmail!=null) utilisateur.setEmail(txtEmail.getText().trim());
                if (!txtMotDePasse.getText().isEmpty()) utilisateur.setMotDePasse(PasswordUtil.hasher(txtMotDePasse.getText().trim()));
                utilisateurDAO.modifier(utilisateur);
                alerte(Alert.AlertType.INFORMATION,"Succes","Utilisateur modifie !");
            }
            fermer();
        } catch (Exception e) { e.printStackTrace(); alerte(Alert.AlertType.ERROR,"Erreur",e.getMessage()); }
    }
    @FXML public void annuler() { fermer(); }
    private void fermer() { if(em!=null&&em.isOpen()) em.close(); ((Stage)txtNom.getScene().getWindow()).close(); }
    private void alerte(Alert.AlertType t,String ti,String m) { Alert a=new Alert(t); a.setTitle(ti); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
}