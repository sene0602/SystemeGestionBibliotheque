package com.example.systemegestionbibliotheque;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "emprunt")
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    @ManyToOne
    @JoinColumn(name = "adherent_id", nullable = false)
    private Adherent adherent;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @Column(name = "date_emprunt", nullable = false)
    private LocalDate dateEmprunt;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    @Column(name = "date_retour_effective")
    private LocalDate dateRetourEffective;

    @Column
    private Double penalite = 0.0;

    // Tarif pénalité par jour de retard (en FCFA)
    public static final double PENALITE_PAR_JOUR = 100.0;

    public Emprunt() {
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = LocalDate.now().plusDays(14); // 2 semaines
        this.penalite = 0.0;
    }

    // ✅ Calcul automatique de la pénalité
    public double calculerPenalite() {
        if (dateRetourEffective == null) {
            // Emprunt en cours : calculer par rapport à aujourd'hui
            if (LocalDate.now().isAfter(dateRetourPrevue)) {
                long joursRetard = ChronoUnit.DAYS.between(dateRetourPrevue, LocalDate.now());
                return joursRetard * PENALITE_PAR_JOUR;
            }
        } else {
            // Emprunt retourné : calculer par rapport à la date de retour effective
            if (dateRetourEffective.isAfter(dateRetourPrevue)) {
                long joursRetard = ChronoUnit.DAYS.between(dateRetourPrevue, dateRetourEffective);
                return joursRetard * PENALITE_PAR_JOUR;
            }
        }
        return 0.0;
    }

    public boolean estEnRetard() {
        if (dateRetourEffective != null) return false; // déjà retourné
        return LocalDate.now().isAfter(dateRetourPrevue);
    }

    // Getters / Setters
    public Long getId() { return id; }
    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }
    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate d) { this.dateEmprunt = d; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate d) { this.dateRetourPrevue = d; }
    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(LocalDate d) { this.dateRetourEffective = d; }
    public Double getPenalite() { return penalite; }
    public void setPenalite(Double penalite) { this.penalite = penalite; }

    // JavaFX Properties pour TableView
    @Transient
    public StringProperty livreProperty() {
        return new SimpleStringProperty(livre != null ? livre.getTitre() : "");
    }
    @Transient
    public StringProperty adherentProperty() {
        return new SimpleStringProperty(adherent != null ? adherent.getNom() + " " + adherent.getPrenom() : "");
    }
    @Transient
    public StringProperty dateEmpruntProperty() {
        return new SimpleStringProperty(dateEmprunt != null ? dateEmprunt.toString() : "");
    }
    @Transient
    public StringProperty dateRetourPrevueProperty() {
        return new SimpleStringProperty(dateRetourPrevue != null ? dateRetourPrevue.toString() : "");
    }
    @Transient
    public StringProperty statutProperty() {
        if (dateRetourEffective != null) return new SimpleStringProperty("Retourné");
        if (estEnRetard()) return new SimpleStringProperty("En retard");
        return new SimpleStringProperty("En cours");
    }
    @Transient
    public StringProperty penaliteProperty() {
        return new SimpleStringProperty(calculerPenalite() > 0 ? calculerPenalite() + " FCFA" : "—");
    }
}
