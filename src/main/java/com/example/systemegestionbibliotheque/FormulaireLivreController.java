package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.util.List;

public class FormulaireLivreController {

    @FXML private TextField txtIsbn;
    @FXML private TextField txtTitre;
    @FXML private TextField txtAuteur;
    @FXML private ComboBox<String> comboCategorie;
    @FXML private TextField txtAnnee;
    @FXML private TextField txtExemplaires;
    @FXML private Label lblTitre;

    private Livre livre;
    private LivreDAO livreDAO;
    private EntityManager em;

    @FXML
    public void initialize() {
        em = HibernateUtil.getEntityManager();
        livreDAO = new LivreDAO(em);

        // Charger les catégories depuis la BDD
        CategorieDAO categorieDAO = new CategorieDAO(em);
        categorieDAO.initialiserCategories(); // crée les défauts si vide
        List<Categorie> categories = categorieDAO.findAll();
        List<String> libelles = categories.stream()
                .map(Categorie::getLibelle).toList();
        comboCategorie.setItems(FXCollections.observableArrayList(libelles));
        if (!libelles.isEmpty()) comboCategorie.getSelectionModel().selectFirst();

        // Valeur par défaut exemplaires
        txtExemplaires.setText("1");
    }

    public void setLivre(Livre l) {
        this.livre = l;
        if (l != null) {
            if (lblTitre != null) lblTitre.setText("Modifier le livre");
            if (txtIsbn != null) txtIsbn.setText(l.getIsbn() != null ? l.getIsbn() : "");
            txtTitre.setText(l.getTitre());
            txtAuteur.setText(l.getAuteur());
            comboCategorie.setValue(l.getCategorie());
            txtAnnee.setText(String.valueOf(l.getAnneePublication()));
            txtExemplaires.setText(String.valueOf(l.getNombreExemplaires()));
        }
    }

    @FXML
    public void enregistrer() {
        // Validations
        if (txtTitre.getText().trim().isEmpty()) {
            alerte(Alert.AlertType.ERROR, "Erreur", "Le titre est obligatoire."); return;
        }
        if (txtAuteur.getText().trim().isEmpty()) {
            alerte(Alert.AlertType.ERROR, "Erreur", "L'auteur est obligatoire."); return;
        }
        int nbExemplaires;
        try {
            nbExemplaires = Integer.parseInt(txtExemplaires.getText().trim());
            if (nbExemplaires < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            alerte(Alert.AlertType.ERROR, "Erreur",
                    "Le nombre d'exemplaires doit etre un entier positif."); return;
        }
        int annee = 0;
        if (!txtAnnee.getText().trim().isEmpty()) {
            try { annee = Integer.parseInt(txtAnnee.getText().trim()); }
            catch (NumberFormatException e) {
                alerte(Alert.AlertType.ERROR, "Erreur", "L'annee doit etre un nombre."); return;
            }
        }

        try {
            if (livre == null) {
                // MODE AJOUT
                Livre n = new Livre();
                n.setIsbn(txtIsbn.getText().trim());
                n.setTitre(txtTitre.getText().trim());
                n.setAuteur(txtAuteur.getText().trim());
                n.setCategorie(comboCategorie.getValue());
                n.setAnneePublication(annee);
                n.setNombreExemplaires(nbExemplaires);
                n.setDisponible(true);
                livreDAO.inserer(n);
                alerte(Alert.AlertType.INFORMATION, "Succes", "Livre ajoute avec succes !");
            } else {
                // MODE MODIFICATION
                livre.setIsbn(txtIsbn.getText().trim());
                livre.setTitre(txtTitre.getText().trim());
                livre.setAuteur(txtAuteur.getText().trim());
                livre.setCategorie(comboCategorie.getValue());
                livre.setAnneePublication(annee);
                livre.setNombreExemplaires(nbExemplaires);
                livreDAO.modifier(livre);
                alerte(Alert.AlertType.INFORMATION, "Succes", "Livre modifie avec succes !");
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
        ((Stage) txtTitre.getScene().getWindow()).close();
    }

    private void alerte(Alert.AlertType type, String titre, String message) {
        Alert a = new Alert(type);
        a.setTitle(titre); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }
}
