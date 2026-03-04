package com.example.systemegestionbibliotheque;

public class Session {

    private static Utilisateur utilisateurConnecte;

    public static void setUtilisateur(Utilisateur utilisateur) {
        utilisateurConnecte = utilisateur;
    }

    public static Utilisateur getUtilisateur() {
        return utilisateurConnecte;
    }

    public static void deconnexion() {
        utilisateurConnecte = null;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    // ✅ Vérifier si l'utilisateur connecté est Admin
    public static boolean estAdmin() {
        return estConnecte() &&
                Profil.ADMIN.name().equals(utilisateurConnecte.getProfil());
    }

    // ✅ Vérifier si l'utilisateur connecté est Bibliothécaire
    public static boolean estBibliothecaire() {
        return estConnecte() &&
                Profil.BIBLIOTHECAIRE.name().equals(utilisateurConnecte.getProfil());
    }
}