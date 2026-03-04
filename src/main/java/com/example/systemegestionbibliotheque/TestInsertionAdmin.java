package com.example.systemegestionbibliotheque;

        import jakarta.persistence.EntityManager;
        import jakarta.persistence.EntityTransaction;

public class TestInsertionAdmin {

    public static void main(String[] args) {

        EntityManager em = HibernateUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            // Création de l'administrateur par défaut
            Utilisateur admin = new Utilisateur();
            admin.setLogin("admin");
            admin.setMotDePasse("admin123"); // Pour l'instant simple, hash plus tard
            admin.setNom("Super");
            admin.setPrenom("Admin");
            admin.setProfil(Profil.ADMIN.name());
            admin.setActif(true);

            em.persist(admin);

            transaction.commit();

            System.out.println("✅ Administrateur inséré avec succès !");
        } catch (Exception e) {
            transaction.rollback();
            e.printStackTrace();
        } finally {
            em.close();
            HibernateUtil.shutdown();
        }
    }
}