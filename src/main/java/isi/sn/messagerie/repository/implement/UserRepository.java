package isi.sn.messagerie.repository.implement;

import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.enumeration.UserStatus;
import isi.sn.messagerie.repository.IUserRepository;
import isi.sn.messagerie.utils.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class UserRepository implements IUserRepository {

    // Pour creer et enregistrer un utilisateur
    @Override
    public void insertUser(User user) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(user);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    //Pour rechercher un utilisateur par son id
    @Override
    public Optional<User> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return Optional.ofNullable(em.find(User.class, id));
        } finally {
            em.close();
        }
    }
    //Pour rechercher un utilisateur par son nom utilisateur
    @Override
    public Optional<User> findByUsername(String username) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
    //Pour avoir la liste de tous les utilisateurs inscrits (organisateur)
    @Override
    public List<User> findAll() {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u", User.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    //Pour avoir la liste de tous les utilisateurs en ligne
    @Override
    public List<User> findAllOnline() {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.status = :status", User.class)
                    .setParameter("status", UserStatus.ONLINE)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    //Pour savoir si un utilisateur existe est enregistre
    @Override
    public boolean existsByUsername(String username) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                    .setParameter("username", username)
                    .getSingleResult();
            return count != null && count > 0;
        } finally {
            em.close();
        }
    }

    /// pour modifier le statut d'un utilisateur
    @Override
    public void updateStatus(Long userId, UserStatus status) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery(
                            "UPDATE User u SET u.status = :status WHERE u.id = :id")
                    .setParameter("status", status)
                    .setParameter("id", userId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}