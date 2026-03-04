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
public class AdherentController {
    @FXML private TableView<Adherent> tableAdherents;
    @FXML private TableColumn<Adherent,String> colMatricule;
    @FXML private TableColumn<Adherent,String> colNom;
    @FXML private TableColumn<Adherent,String> colPrenom;
    @FXML private TableColumn<Adherent,String> colEmail;
    @FXML private TableColumn<Adherent,String> colTelephone;
    @FXML private TableColumn<Adherent,Boolean> colActif;
    @FXML private TextField txtRecherche;
    @FXML private Label lblTotal;
    private AdherentDAO adherentDAO;
    private EntityManager em;
    private ObservableList<Adherent> adherentsList;
    @FXML
    public void initialize() {
        em = HibernateUtil.getEntityManager();
        adherentDAO = new AdherentDAO(em);
        if (colMatricule!=null) colMatricule.setCellValueFactory(c->c.getValue().matriculeProperty());
        if (colNom!=null) colNom.setCellValueFactory(c->c.getValue().nomProperty());
        if (colPrenom!=null) colPrenom.setCellValueFactory(c->c.getValue().prenomProperty());
        if (colEmail!=null) colEmail.setCellValueFactory(c->c.getValue().emailProperty());
        if (colTelephone!=null) colTelephone.setCellValueFactory(c->c.getValue().telephoneProperty());
        if (colActif!=null) {
            colActif.setCellValueFactory(c->c.getValue().actifProperty());
            colActif.setCellFactory(col->new TableCell<>() {
                protected void updateItem(Boolean item,boolean empty) {
                    super.updateItem(item,empty);
                    if (empty||item==null) { setText(null); setStyle(""); }
                    else { setText(item?"Actif":"Suspendu"); setStyle(item?"-fx-text-fill:green;":"-fx-text-fill:red;"); }
                }
            });
        }
        chargerAdherents();
    }
    private void chargerAdherents() {
        List<Adherent> list = adherentDAO.findAll();
        adherentsList = FXCollections.observableArrayList(list);
        if (tableAdherents!=null) tableAdherents.setItems(adherentsList);
        if (lblTotal!=null) lblTotal.setText("Total : "+list.size()+" adherent(s)");
    }
    @FXML private void ajouterAdherent() { ouvrirFormulaire(null); }
    @FXML private void modifierAdherent() {
        Adherent sel = tableAdherents.getSelectionModel().getSelectedItem();
        if (sel==null) { alerte("Erreur","Selectionnez un adherent."); return; }
        ouvrirFormulaire(sel);
    }
    private void ouvrirFormulaire(Adherent adherent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("formulaire_adherent.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(HelloApplication.class.getResource("/style.css").toExternalForm());
            FormulaireAdherentController ctrl = loader.getController();
            if (adherent!=null) ctrl.setAdherent(adherent);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(adherent==null?"Ajouter un adherent":"Modifier l'adherent");
            stage.setScene(scene);
            stage.showAndWait();
            chargerAdherents();
        } catch (IOException e) { e.printStackTrace(); alerte("Erreur","Impossible d'ouvrir le formulaire."); }
    }
    @FXML private void supprimerAdherent() {
        Adherent sel = tableAdherents.getSelectionModel().getSelectedItem();
        if (sel==null) { alerte("Erreur","Selectionnez un adherent."); return; }
        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Confirmation"); c.setHeaderText(null);
        c.setContentText("Supprimer "+sel.getNom()+" "+sel.getPrenom()+" ?");
        c.showAndWait().ifPresent(r->{ if(r==ButtonType.OK){adherentDAO.supprimer(sel);chargerAdherents();}});
    }
    @FXML private void changerEtat() {
        Adherent sel = tableAdherents.getSelectionModel().getSelectedItem();
        if (sel==null) { alerte("Erreur","Selectionnez un adherent."); return; }
        adherentDAO.changerEtat(sel); chargerAdherents();
    }
    @FXML private void voirHistorique() {
        Adherent sel = tableAdherents.getSelectionModel().getSelectedItem();
        if (sel==null) { alerte("Erreur","Selectionnez un adherent."); return; }
        alerte("Info","Historique de "+sel.getPrenom()+" "+sel.getNom()+" : voir module Emprunts.");
    }
    @FXML private void rechercherAdherent() {
        String mc = txtRecherche!=null?txtRecherche.getText().trim():"";
        List<Adherent> list = mc.isEmpty()?adherentDAO.findAll():adherentDAO.rechercher(mc);
        adherentsList = FXCollections.observableArrayList(list);
        if (tableAdherents!=null) tableAdherents.setItems(adherentsList);
        if (lblTotal!=null) lblTotal.setText("Total : "+list.size()+" adherent(s)");
    }
    @FXML private void retourDashboard(ActionEvent event) {
        try {
            javafx.scene.Parent root = FXMLLoader.load(getClass().getResource("dashboard_admin.fxml"));
            Stage stage = (Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(HelloApplication.class.getResource("/style.css").toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) { e.printStackTrace(); }
    }
    private void alerte(String t,String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
}
