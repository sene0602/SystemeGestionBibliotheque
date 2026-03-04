package com.example.systemegestionbibliotheque;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;
import java.util.List;

public class LivreDAO {

    private final EntityManager em;

    public LivreDAO(EntityManager em) {
        this.em = em;
    }

    public void inserer(Livre livre) {
        em.getTransaction().begin();
        em.persist(livre);
        em.getTransaction().commit();
    }

    public void supprimer(Livre livre) {
        em.getTransaction().begin();
        Livre l = em.find(Livre.class, livre.getId());
        if (l != null) {
            em.remove(l);
        }
        em.getTransaction().commit();
    }

    public void modifier(Livre livre) {
        em.getTransaction().begin();
        em.merge(livre);
        em.getTransaction().commit();
    }

    public Livre trouverParId(Long id) {
        return em.find(Livre.class, id);
    }

    public List<Livre> listerTous() {
        TypedQuery<Livre> query = em.createQuery("SELECT l FROM Livre l", Livre.class);
        return query.getResultList();
    }

    public List<Livre> rechercher(String motCle) {
        TypedQuery<Livre> query = em.createQuery(
                "SELECT l FROM Livre l WHERE l.titre LIKE :mc OR l.auteur LIKE :mc OR l.isbn LIKE :mc",
                Livre.class
        );
        query.setParameter("mc", "%" + motCle + "%");
        return query.getResultList();
    }
}
