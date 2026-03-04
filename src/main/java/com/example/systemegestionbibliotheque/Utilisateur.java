package com.example.systemegestionbibliotheque;

import jakarta.persistence.*;
import javafx.beans.property.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String login;

    @Column(nullable = false)
    private String motDePasse;

    @Column(nullable = false)
    private String profil;

    @Column
    private String email;

    @Column(nullable = false)
    private Boolean actif;

    // ✅ Ajout des champs manquants selon l'énoncé
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    // ✅ Champ pour forcer le changement de mot de passe à la 1ère connexion
    @Column(name = "doit_changer_mdp")
    private Boolean doitChangerMotDePasse = false;

    // ======= Constructeur =======
    public Utilisateur() {
        this.nom = "";
        this.prenom = "";
        this.login = "";
        this.motDePasse = "";
        this.profil = Profil.BIBLIOTHECAIRE.name();
        this.email = "";
        this.actif = true;
        this.dateCreation = LocalDateTime.now();
        this.doitChangerMotDePasse = false;
    }

    // ======= GETTERS / SETTERS =======
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getProfil() { return profil; }
    public void setProfil(String profil) { this.profil = profil; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Boolean isActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(LocalDateTime derniereConnexion) { this.derniereConnexion = derniereConnexion; }

    public Boolean isDoitChangerMotDePasse() { return doitChangerMotDePasse; }
    public void setDoitChangerMotDePasse(Boolean doitChangerMotDePasse) { this.doitChangerMotDePasse = doitChangerMotDePasse; }

    // ======= JavaFX Properties =======
    // ✅ Déclarées comme champs @Transient pour éviter de recréer des instances à chaque appel

    @Transient private final SimpleStringProperty nomProp = new SimpleStringProperty();
    @Transient private final SimpleStringProperty prenomProp = new SimpleStringProperty();
    @Transient private final SimpleStringProperty loginProp = new SimpleStringProperty();
    @Transient private final SimpleStringProperty emailProp = new SimpleStringProperty();
    @Transient private final SimpleStringProperty profilProp = new SimpleStringProperty();
    @Transient private final SimpleBooleanProperty actifProp = new SimpleBooleanProperty();

    public StringProperty nomProperty() {
        nomProp.set(nom);
        return nomProp;
    }

    public StringProperty prenomProperty() {
        prenomProp.set(prenom);
        return prenomProp;
    }

    public StringProperty loginProperty() {
        loginProp.set(login);
        return loginProp;
    }

    public StringProperty emailProperty() {
        emailProp.set(email);
        return emailProp;
    }

    public StringProperty profilProperty() {
        profilProp.set(profil);
        return profilProp;
    }

    public BooleanProperty actifProperty() {
        actifProp.set(actif != null && actif);
        return actifProp;
    }

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + login + ")";
    }
}