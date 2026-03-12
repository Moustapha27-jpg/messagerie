package isi.sn.messagerie.repository;

import isi.sn.messagerie.entity.Message;
import isi.sn.messagerie.enumeration.MessageStatut;

import java.util.Optional;
import java.util.List;

public interface IMessageRepository {
    public void insertMessage(Message message);

    // READ
    Optional<Message> findById(Long id);
    List<Message> findConversation(Long senderId, Long receiverId);
    List<Message> findPendingMessages(Long receiverId);
    List<Message> findAllByReceiver(Long receiverId);
    List<Message> findAllBySender(Long senderId);

    // UPDATE
    void updateStatut(Long messageId, MessageStatut statut);
    void markAllAsRead(Long senderId, Long receiverId);
}
