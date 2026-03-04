package com.example.systemegestionbibliotheque;

        import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire pour le hashage et la vérification des mots de passe avec BCrypt.
 */
public class PasswordUtil {

    public static String hasher(String motDePasseClair) {
        return BCrypt.hashpw(motDePasseClair, BCrypt.gensalt(12));
    }

    public static boolean verifier(String motDePasseClair, String hash) {
        if (motDePasseClair == null || hash == null) return false;
        try {
            return BCrypt.checkpw(motDePasseClair, hash);
        } catch (Exception e) {
            return false;
        }
    }
}