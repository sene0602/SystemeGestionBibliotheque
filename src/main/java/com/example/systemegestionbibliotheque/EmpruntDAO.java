package com.example.systemegestionbibliotheque;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
public class EmpruntDAO {
    private final EntityManager em;
    public EmpruntDAO(EntityManager em) { this.em = em; }
    public List<Emprunt> findAll() {
        return em.createQuery("SELECT e FROM Emprunt e ORDER BY e.dateEmprunt DESC", Emprunt.class).getResultList();
    }
    public List<Emprunt> findEnCours() {
        return em.createQuery("SELECT e FROM Emprunt e WHERE e.dateRetourEffective IS NULL ORDER BY e.dateRetourPrevue", Emprunt.class).getResultList();
    }
    public List<Emprunt> findEnRetard() {
        return em.createQuery("SELECT e FROM Emprunt e WHERE e.dateRetourEffective IS NULL AND e.dateRetourPrevue < :today ORDER BY e.dateRetourPrevue", Emprunt.class).setParameter("today", LocalDate.now()).getResultList();
    }
    public List<Emprunt> findDuMois() {
        LocalDate debut = LocalDate.now().withDayOfMonth(1);
        return em.createQuery("SELECT e FROM Emprunt e WHERE e.dateEmprunt >= :debut AND e.dateEmprunt < :fin", Emprunt.class).setParameter("debut", debut).setParameter("fin", debut.plusMonths(1)).getResultList();
    }
    public List<Emprunt> findByAdherent(Adherent a) {
        return em.createQuery("SELECT e FROM Emprunt e WHERE e.adherent = :a ORDER BY e.dateEmprunt DESC", Emprunt.class).setParameter("a", a).getResultList();
    }
    public boolean livreDisponible(Livre livre) {
        long actifs = em.createQuery("SELECT COUNT(e) FROM Emprunt e WHERE e.livre = :l AND e.dateRetourEffective IS NULL", Long.class).setParameter("l", livre).getSingleResult();
        return actifs < livre.getNombreExemplaires();
    }
    public void inserer(Emprunt emprunt) {
        try {
            em.getTransaction().begin();
            Livre livre = emprunt.getLivre();
            long actifs = em.createQuery("SELECT COUNT(e) FROM Emprunt e WHERE e.livre = :l AND e.dateRetourEffective IS NULL", Long.class).setParameter("l", livre).getSingleResult();
            if (actifs + 1 >= livre.getNombreExemplaires()) { livre.setDisponible(false); em.merge(livre); }
            em.persist(emprunt);
            em.getTransaction().commit();
        } catch (Exception e) { if (em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void enregistrerRetour(Emprunt emprunt) {
        try {
            em.getTransaction().begin();
            emprunt.setDateRetourEffective(LocalDate.now());
            emprunt.setPenalite(emprunt.calculerPenalite());
            Livre livre = emprunt.getLivre(); livre.setDisponible(true); em.merge(livre);
            em.merge(emprunt);
            em.getTransaction().commit();
        } catch (Exception e) { if (em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public long countEnCours() { return em.createQuery("SELECT COUNT(e) FROM Emprunt e WHERE e.dateRetourEffective IS NULL", Long.class).getSingleResult(); }
    public long countRetards() { return em.createQuery("SELECT COUNT(e) FROM Emprunt e WHERE e.dateRetourEffective IS NULL AND e.dateRetourPrevue < :today", Long.class).setParameter("today", LocalDate.now()).getSingleResult(); }
    public long countDuMois() {
        LocalDate debut = LocalDate.now().withDayOfMonth(1);
        return em.createQuery("SELECT COUNT(e) FROM Emprunt e WHERE e.dateEmprunt >= :debut AND e.dateEmprunt < :fin", Long.class).setParameter("debut", debut).setParameter("fin", debut.plusMonths(1)).getSingleResult();
    }
}

