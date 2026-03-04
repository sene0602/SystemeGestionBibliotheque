package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;

public class AdherentDAO {

    private final EntityManager em;

    public AdherentDAO(EntityManager em) { this.em = em; }

    // ✅ Générer matricule automatique : ADH-2024-0001
    public String genererMatricule() {
        int annee = LocalDate.now().getYear();
        Long count = em.createQuery("SELECT COUNT(a) FROM Adherent a", Long.class)
                .getSingleResult();
        return String.format("ADH-%d-%04d", annee, count + 1);
    }

    public List<Adherent> findAll() {
        return em.createQuery("SELECT a FROM Adherent a ORDER BY a.nom", Adherent.class)
                .getResultList();
    }

    public Adherent findById(Long id) {
        return em.find(Adherent.class, id);
    }

    public List<Adherent> rechercher(String motCle) {
        return em.createQuery(
                        "SELECT a FROM Adherent a WHERE " +
                                "LOWER(a.nom) LIKE :mc OR LOWER(a.prenom) LIKE :mc OR " +
                                "LOWER(a.matricule) LIKE :mc OR LOWER(a.email) LIKE :mc",
                        Adherent.class)
                .setParameter("mc", "%" + motCle.toLowerCase() + "%")
                .getResultList();
    }

    public boolean matriculeExiste(String matricule) {
        Long count = em.createQuery(
                        "SELECT COUNT(a) FROM Adherent a WHERE a.matricule = :m", Long.class)
                .setParameter("m", matricule).getSingleResult();
        return count > 0;
    }

    public void inserer(Adherent a) {
        try {
            em.getTransaction().begin();
            if (a.getDateInscription() == null) a.setDateInscription(LocalDate.now());
            em.persist(a);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        }
    }

    public void modifier(Adherent a) {
        try {
            em.getTransaction().begin();
            em.merge(a);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        }
    }

    public void supprimer(Adherent a) {
        try {
            em.getTransaction().begin();
            em.remove(em.contains(a) ? a : em.merge(a));
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        }
    }

    public void changerEtat(Adherent a) {
        try {
            em.getTransaction().begin();
            a.setActif(!a.isActif());
            em.merge(a);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        }
    }

    public long countTotal() {
        return em.createQuery("SELECT COUNT(a) FROM Adherent a", Long.class)
                .getSingleResult();
    }
}

