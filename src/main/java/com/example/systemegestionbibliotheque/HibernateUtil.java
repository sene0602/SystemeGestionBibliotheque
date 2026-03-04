package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.List;

public class HibernateUtil {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("biblioPU");

    public static EntityManagerFactory getEntityManagerFactory() { return emf; }
    public static EntityManager getEntityManager() { return emf.createEntityManager(); }

    public static void shutdown() {
        if (emf != null && emf.isOpen()) emf.close();
    }

    public static void initialiserAdmin() {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            List<Utilisateur> liste = em
                    .createQuery("SELECT u FROM Utilisateur u", Utilisateur.class)
                    .getResultList();

            if (liste.isEmpty()) {
                Utilisateur admin = new Utilisateur();
                admin.setLogin("admin");
                // ✅ MOT DE PASSE HASHÉ AVEC BCRYPT
                admin.setMotDePasse(PasswordUtil.hasher("admin123"));
                admin.setNom("Admin");
                admin.setPrenom("Principal");
                admin.setEmail("admin@bibliotheque.sn");
                admin.setProfil(Profil.ADMIN.name());
                admin.setActif(true);
                admin.setDateCreation(LocalDateTime.now());
                admin.setDoitChangerMotDePasse(false);

                em.persist(admin);
                System.out.println("✅ Admin créé avec mot de passe hashé BCrypt");
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}