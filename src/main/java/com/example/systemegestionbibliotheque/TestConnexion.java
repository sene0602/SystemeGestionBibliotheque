package com.example.systemegestionbibliotheque;

        import jakarta.persistence.EntityManager;

public class TestConnexion {

    public static void main(String[] args) {

        try {
            EntityManager em = HibernateUtil.getEntityManagerFactory().createEntityManager();
            System.out.println("✅ Connexion Hibernate réussie !");
            em.close();
        } catch (Exception e) {
            System.err.println("❌ Échec de la connexion Hibernate !");
            e.printStackTrace();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}