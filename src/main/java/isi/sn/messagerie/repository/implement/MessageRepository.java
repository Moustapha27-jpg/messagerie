package isi.sn.messagerie.repository.implement;

import isi.sn.messagerie.entity.Message;
import isi.sn.messagerie.enumeration.MessageStatut;
import isi.sn.messagerie.repository.IMessageRepository;
import isi.sn.messagerie.utils.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class MessageRepository implements IMessageRepository {

    ///Enregistrer et envoyer un nouveau message
    @Override
    public void insertMessage(Message message) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(message);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    /// Lire un message apres l'avoir afficher
    @Override
    public Optional<Message> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return Optional.ofNullable(em.find(Message.class, id));
        } finally {
            em.close();
        }
    }

    /// Historique conversation (RG8 - ordre chronologique)
    @Override
    public List<Message> findConversation(Long senderId, Long receiverId) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Message m WHERE " +
                                    "(m.sender.id = :senderId AND m.receiver.id = :receiverId) OR " +
                                    "(m.sender.id = :receiverId AND m.receiver.id = :senderId) " +
                                    "ORDER BY m.dateEnvoi ASC", Message.class)
                    .setParameter("senderId", senderId)
                    .setParameter("receiverId", receiverId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /// Recuperer la liste des Messages en attente (RG6)
    @Override
    public List<Message> findPendingMessages(Long receiverId) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Message m WHERE m.receiver.id = :receiverId " +
                                    "AND m.statut = :statut " +
                                    "ORDER BY m.dateEnvoi ASC", Message.class)
                    .setParameter("receiverId", receiverId)
                    .setParameter("statut", MessageStatut.ENVOYE)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    /// pour selectionner un message par le recepteur
    @Override
    public List<Message> findAllByReceiver(Long receiverId) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Message m WHERE m.receiver.id = :receiverId " +
                                    "ORDER BY m.dateEnvoi ASC", Message.class)
                    .setParameter("receiverId", receiverId)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    /// pour selectionner un message par l'envoyeur
    @Override
    public List<Message> findAllBySender(Long senderId) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Message m WHERE m.sender.id = :senderId " +
                                    "ORDER BY m.dateEnvoi ASC", Message.class)
                    .setParameter("senderId", senderId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /// pour modifier le statut d'un message
    @Override
    public void updateStatut(Long messageId, MessageStatut statut) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery(
                            "UPDATE Message m SET m.statut = :statut WHERE m.id = :id")
                    .setParameter("statut", statut)
                    .setParameter("id", messageId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    @Override
    public void markAllAsRead(Long senderId, Long receiverId) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery(
                            "UPDATE Message m SET m.statut = :statut " +
                                    "WHERE m.sender.id = :senderId " +
                                    "AND m.receiver.id = :receiverId " +
                                    "AND m.statut != :lu")
                    .setParameter("statut", MessageStatut.LU)
                    .setParameter("senderId", senderId)
                    .setParameter("receiverId", receiverId)
                    .setParameter("lu", MessageStatut.LU)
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