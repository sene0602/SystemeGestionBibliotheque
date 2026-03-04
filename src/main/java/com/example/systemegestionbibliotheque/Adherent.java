package com.example.systemegestionbibliotheque;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.time.LocalDate;

@Entity
@Table(name = "adherent")
public class Adherent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String matricule;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column
    private String email;

    @Column
    private String telephone;

    @Column
    private String adresse;

    @Column(name = "date_inscription")
    private LocalDate dateInscription;

    @Column(nullable = false)
    private Boolean actif = true;

    public Adherent() {
        this.dateInscription = LocalDate.now();
        this.actif = true;
    }

    // Getters / Setters
    public Long getId() { return id; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate d) { this.dateInscription = d; }
    public Boolean isActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    // JavaFX Properties
    @Transient
    public StringProperty nomProperty() { return new SimpleStringProperty(nom); }
    @Transient
    public StringProperty prenomProperty() { return new SimpleStringProperty(prenom); }
    @Transient
    public StringProperty matriculeProperty() { return new SimpleStringProperty(matricule); }
    @Transient
    public StringProperty emailProperty() { return new SimpleStringProperty(email); }
    @Transient
    public StringProperty telephoneProperty() { return new SimpleStringProperty(telephone); }
    @Transient
    public BooleanProperty actifProperty() { return new SimpleBooleanProperty(actif != null && actif); }

    @Override
    public String toString() { return prenom + " " + nom + " (" + matricule + ")"; }
}
