package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;

public class FormulaireEmpruntController {

    @FXML private ComboBox<Livre>    comboLivre;
    @FXML private ComboBox<Adherent> comboAdherent;
    @FXML private DatePicker         dateRetourPrevue;
    @FXML private Label              lblDisponibilite;

    private EmpruntDAO  empruntDAO;
    private LivreDAO    livreDAO;
    private AdherentDAO adherentDAO;
    private EntityManager em;

    @FXML
    public void initialize() {
        em = HibernateUtil.getEntityManager();
        empruntDAO  = new EmpruntDAO(em);
        livreDAO    = new LivreDAO(em);
        adherentDAO = new AdherentDAO(em);

        // Remplir les combos
        List<Livre>    livres    = livreDAO.listerTous();
        List<Adherent> adherents = adherentDAO.findAll();

        if (comboLivre != null)
            comboLivre.setItems(FXCollections.observableArrayList(livres));
        if (comboAdherent != null)
            comboAdherent.setItems(FXCollections.observableArrayList(adherents));

        // Date retour par défaut : aujourd'hui + 14 jours
        if (dateRetourPrevue != null)
            dateRetourPrevue.setValue(LocalDate.now().plusDays(14));

        // Vérifier disponibilité quand on choisit un livre
        if (comboLivre != null) {
            comboLivre.setOnAction(e -> {
                Livre sel = comboLivre.getValue();
                if (sel != null && lblDisponibilite != null) {
                    boolean dispo = empruntDAO.livreDisponible(sel);
                    lblDisponibilite.setText(dispo ? "Disponible" : "Non disponible");
                    lblDisponibilite.setStyle(dispo
                            ? "-fx-text-fill:green;-fx-font-weight:bold;"
                            : "-fx-text-fill:red;-fx-font-weight:bold;");
                }
            });
        }
    }

    @FXML
    public void enregistrer() {
        // Validations
        if (comboLivre == null || comboLivre.getValue() == null) {
            alerte(Alert.AlertType.ERROR, "Erreur", "Veuillez choisir un livre."); return;
        }
        if (comboAdherent == null || comboAdherent.getValue() == null) {
            alerte(Alert.AlertType.ERROR, "Erreur", "Veuillez choisir un adherent."); return;
        }

        Livre    livre    = comboLivre.getValue();
        Adherent adherent = comboAdherent.getValue();

        // Vérifier disponibilité
        if (!empruntDAO.livreDisponible(livre)) {
            alerte(Alert.AlertType.ERROR, "Indisponible",
                    "Ce livre n'est plus disponible (tous les exemplaires sont empruntes).");
            return;
        }

        // Vérifier que l'adhérent est actif
        if (Boolean.FALSE.equals(adherent.isActif())) {
            alerte(Alert.AlertType.ERROR, "Erreur",
                    "Cet adherent est suspendu. Il ne peut pas emprunter.");
            return;
        }

        LocalDate dateRetour = (dateRetourPrevue != null && dateRetourPrevue.getValue() != null)
                ? dateRetourPrevue.getValue()
                : LocalDate.now().plusDays(14);

        if (dateRetour.isBefore(LocalDate.now())) {
            alerte(Alert.AlertType.ERROR, "Erreur",
                    "La date de retour prevue ne peut pas etre dans le passe."); return;
        }

        try {
            Emprunt emprunt = new Emprunt();
            emprunt.setLivre(livre);
            emprunt.setAdherent(adherent);
            emprunt.setUtilisateur(Session.getUtilisateur());
            emprunt.setDateEmprunt(LocalDate.now());
            emprunt.setDateRetourPrevue(dateRetour);

            empruntDAO.inserer(emprunt);
            alerte(Alert.AlertType.INFORMATION, "Succes",
                    "Emprunt enregistre avec succes !\n"
                            + "Livre : " + livre.getTitre()
                            + "\nRetour prevu : " + dateRetour);
            fermer();

        } catch (Exception e) {
            e.printStackTrace();
            alerte(Alert.AlertType.ERROR, "Erreur", "Erreur : " + e.getMessage());
        }
    }

    @FXML
    public void annuler() { fermer(); }

    private void fermer() {
        if (em != null && em.isOpen()) em.close();
        ((Stage) comboLivre.getScene().getWindow()).close();
    }

    private void alerte(Alert.AlertType type, String titre, String message) {
        Alert a = new Alert(type);
        a.setTitle(titre);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
