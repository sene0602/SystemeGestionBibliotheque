package com.example.systemegestionbibliotheque;
import jakarta.persistence.EntityManager;
import java.util.List;
public class CategorieDAO {
    private final EntityManager em;
    public CategorieDAO(EntityManager em) { this.em = em; }
    public List<Categorie> findAll() {
        return em.createQuery("SELECT c FROM Categorie c ORDER BY c.libelle", Categorie.class).getResultList();
    }
    public void inserer(Categorie c) {
        try { em.getTransaction().begin(); em.persist(c); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void modifier(Categorie c) {
        try { em.getTransaction().begin(); em.merge(c); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void supprimer(Categorie c) {
        try { em.getTransaction().begin(); em.remove(em.contains(c)?c:em.merge(c)); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void initialiserCategories() {
        Long count = em.createQuery("SELECT COUNT(c) FROM Categorie c", Long.class).getSingleResult();
        if (count == 0) {
            String[][] cats = {{"Roman","Fiction litteraire"},{"Science","Sciences naturelles"},{"Histoire","Histoire et geographie"},{"Informatique","Informatique et technologies"},{"Philosophie","Philosophie et sciences humaines"},{"Jeunesse","Livres pour enfants"},{"Droit","Droit et jurisprudence"},{"Economie","Economie et gestion"},{"Art","Arts et culture"},{"Autre","Autres categories"}};
            try {
                em.getTransaction().begin();
                for (String[] c : cats) em.persist(new Categorie(c[0], c[1]));
                em.getTransaction().commit();
                System.out.println("Categories par defaut creees");
            } catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); }
        }
    }
}

