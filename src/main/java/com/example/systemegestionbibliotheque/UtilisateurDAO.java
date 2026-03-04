package com.example.systemegestionbibliotheque;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
public class UtilisateurDAO {
    private final EntityManager em;
    public UtilisateurDAO(EntityManager em) { this.em = em; }
    public Utilisateur login(String login, String mdpClair) {
        try {
            Utilisateur user = em.createQuery("SELECT u FROM Utilisateur u WHERE u.login=:l AND u.actif=true",Utilisateur.class).setParameter("l",login).getSingleResult();
            if (PasswordUtil.verifier(mdpClair, user.getMotDePasse())) {
                em.getTransaction().begin();
                user.setDerniereConnexion(LocalDateTime.now());
                em.merge(user);
                em.getTransaction().commit();
                return user;
            }
            return null;
        } catch (NoResultException e) { return null; }
        catch (Exception e) { if(em.getTransaction().isActive()) em.getTransaction().rollback(); e.printStackTrace(); return null; }
    }
    public List<Utilisateur> findAll() { return em.createQuery("SELECT u FROM Utilisateur u ORDER BY u.nom",Utilisateur.class).getResultList(); }
    public Utilisateur findById(Long id) { return em.find(Utilisateur.class,id); }
    public boolean loginExiste(String login) { return em.createQuery("SELECT COUNT(u) FROM Utilisateur u WHERE u.login=:l",Long.class).setParameter("l",login).getSingleResult()>0; }
    public boolean loginExisteSaufId(String login,Long id) { return em.createQuery("SELECT COUNT(u) FROM Utilisateur u WHERE u.login=:l AND u.id<>:id",Long.class).setParameter("l",login).setParameter("id",id).getSingleResult()>0; }
    public void inserer(Utilisateur u) {
        try { em.getTransaction().begin(); u.setMotDePasse(PasswordUtil.hasher(u.getMotDePasse())); u.setDateCreation(LocalDateTime.now()); em.persist(u); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void modifier(Utilisateur u) {
        try { em.getTransaction().begin(); em.merge(u); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void mettreAJour(Utilisateur u) { modifier(u); }
    public void supprimer(Utilisateur u) {
        try { em.getTransaction().begin(); em.remove(em.contains(u)?u:em.merge(u)); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void reinitialiserMotDePasse(Utilisateur u, String mdpClair) {
        try { em.getTransaction().begin(); u.setMotDePasse(PasswordUtil.hasher(mdpClair)); u.setDoitChangerMotDePasse(true); em.merge(u); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
    public void changerEtat(Utilisateur u) {
        try { em.getTransaction().begin(); u.setActif(!u.isActif()); em.merge(u); em.getTransaction().commit(); }
        catch(Exception e){ if(em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
    }
}