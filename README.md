# Système de Gestion de la Bibliothèque Municipale de Dakar

Application desktop développée avec JavaFX et JPA/Hibernate permettant de gérer les livres, les adhérents et les emprunts d'une bibliothèque municipale.

---

## Prérequis système

| Élément | Version requise |
|---|---|
| Java JDK | 19 ou supérieur |
| MySQL Server | 8.0 ou supérieur |
| Maven | 3.8 ou supérieur |
| IDE recommandé | IntelliJ IDEA |

---

## Installation et configuration

### 1. Cloner le projet

```bash
git clone https://github.com/votre-username/SystemeGestionBibliotheque.git
cd SystemeGestionBibliotheque
```

### 2. Configurer la base de données

Assurez-vous que MySQL est démarré. La base de données se crée **automatiquement** au premier lancement grâce à JPA/Hibernate.

Si vous souhaitez la créer manuellement :

```sql
CREATE DATABASE IF NOT EXISTS bibliotheque_municipale
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

### 3. Configurer la connexion

Ouvrez le fichier `src/main/resources/META-INF/persistence.xml` et modifiez si nécessaire :

```xml
<property name="jakarta.persistence.jdbc.url"
          value="jdbc:mysql://localhost:3306/bibliotheque_municipale?serverTimezone=UTC&amp;createDatabaseIfNotExist=true"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value=""/>
```

Remplacez `root` et le mot de passe vide par vos identifiants MySQL.

### 4. Compiler et lancer

```bash
mvn clean javafx:run
```

---

## Identifiants par défaut

À la première installation, un compte administrateur est créé automatiquement :

| Champ | Valeur |
|---|---|
| Login | `admin` |
| Mot de passe | `admin123` |
| Profil | Administrateur |


---

## Structure du projet

```
src/
├── main/
│   ├── java/com/example/systemegestionbibliotheque/
│   │   ├── HelloApplication.java          # Point d'entrée
│   │   ├── HelloController.java           # Contrôleur login
│   │   ├── HibernateUtil.java             # Configuration JPA
│   │   ├── PasswordUtil.java              # Hashage BCrypt
│   │   ├── Session.java                   # Gestion session
│   │   ├── Profil.java                    # Enum profils
│   │   │
│   │   ├── Utilisateur.java               # Entité utilisateur
│   │   ├── UtilisateurDAO.java
│   │   ├── UtilisateurController.java
│   │   ├── FormulaireUtilisateurController.java
│   │   │
│   │   ├── Livre.java                     # Entité livre
│   │   ├── LivreDAO.java
│   │   ├── LivreController.java
│   │   ├── FormulaireLivreController.java
│   │   │
│   │   ├── Categorie.java                 # Entité catégorie
│   │   ├── CategorieDAO.java
│   │   │
│   │   ├── Adherent.java                  # Entité adhérent
│   │   ├── AdherentDAO.java
│   │   ├── AdherentController.java
│   │   ├── FormulaireAdherentController.java
│   │   │
│   │   ├── Emprunt.java                   # Entité emprunt
│   │   ├── EmpruntDAO.java
│   │   ├── EmpruntController.java
│   │   ├── FormulaireEmpruntController.java
│   │   │
│   │   ├── DashboardAdminController.java
│   │   └── DashboardBiblioController.java
│   │
│   └── resources/
│       ├── META-INF/persistence.xml
│       ├── style.css
│       └── com/example/systemegestionbibliotheque/
│           ├── login.fxml
│           ├── dashboard_admin.fxml
│           ├── dashboard_biblio.fxml
│           ├── utilisateurs.fxml
│           ├── formulaire_utilisateur.fxml
│           ├── livres.fxml
│           ├── formulaire_livre.fxml
│           ├── adherents.fxml
│           ├── formulaire_adherent.fxml
│           ├── emprunts.fxml
│           └── formulaire_emprunt.fxml
```

---

## Fonctionnalités

### Module Authentification
- Connexion sécurisée avec hashage BCrypt
- Gestion de session utilisateur
- Déconnexion

### Module Gestion des Utilisateurs *(Admin uniquement)*
- Créer, modifier, supprimer un utilisateur
- Attribuer un profil (Administrateur ou Bibliothécaire)
- Réinitialiser le mot de passe
- Activer / désactiver un compte

### Module Livres
- Ajouter, modifier, supprimer un livre *(Admin uniquement)*
- Rechercher par titre, auteur ou ISBN
- Afficher la disponibilité en temps réel
- Gestion des catégories

### Module Adhérents
- Inscription avec matricule auto-généré
- Modification des informations
- Suspension / réactivation
- Recherche rapide

### Module Emprunts
- Enregistrer un emprunt (vérification disponibilité automatique)
- Enregistrer un retour
- Afficher les emprunts en cours et les retards
- Calcul automatique des pénalités (100 FCFA/jour de retard)
- Filtres : Tous / En cours / Retards

### Tableau de bord
- Nombre total de livres et adhérents
- Emprunts du mois en cours
- Nombre de retards
- Statistiques adaptées selon le profil connecté

---

## Profils utilisateurs

| Fonctionnalité | Administrateur | Bibliothécaire |
|---|:---:|:---:|
| Gestion des utilisateurs | ✅ | ❌ |
| Ajouter / Modifier / Supprimer livres | ✅ | ❌ |
| Consulter les livres | ✅ | ✅ |
| Gestion des adhérents | ✅ | ✅ |
| Gestion des emprunts | ✅ | ✅ |
| Tableau de bord complet | ✅ | ❌ |
| Tableau de bord simplifié | ✅ | ✅ |

---

## Technologies utilisées

| Élément | Technologie |
|---|---|
| Interface | JavaFX 19 avec FXML |
| Persistance | JPA / Hibernate 6.4 + MySQL 8 |
| Architecture | MVC + DAO |
| Build | Maven |
| Sécurité | BCrypt (jbcrypt 0.4) |

---

## Modèle de données

### Utilisateur
`id` · `login` · `motDePasse` (BCrypt) · `nom` · `prenom` · `email` · `profil` · `actif` · `dateCreation` · `derniereConnexion` · `doitChangerMotDePasse`

### Livre
`id` · `isbn` · `titre` · `auteur` · `categorie` · `anneePublication` · `nombreExemplaires` · `disponible`

### Adherent
`id` · `matricule` · `nom` · `prenom` · `email` · `telephone` · `adresse` · `dateInscription` · `actif`

### Emprunt
`id` · `livre` · `adherent` · `utilisateur` · `dateEmprunt` · `dateRetourPrevue` · `dateRetourEffective` · `penalite`

### Categorie
`id` · `libelle` · `description`

---

## Auteur

L3RI-ISIKM /
Projet d'examen réalisé dans le cadre d'un module de développement Java — Bibliothèque Municipale de Dakar.