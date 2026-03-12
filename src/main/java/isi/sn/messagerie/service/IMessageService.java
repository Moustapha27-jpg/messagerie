package isi.sn.messagerie.service;

import isi.sn.messagerie.entity.Message;
import isi.sn.messagerie.enumeration.MessageStatut;

import java.util.List;

public interface IMessageService {
    void sendMessage(Long senderId, Long receiverId, String contenu);
    List<Message> getConversation(Long senderId, Long receiverId);
    List<Message> deliverPendingMessages(Long receiverId);
    void markAsRead(Long senderId, Long receiverId);
    void updateStatut(Long messageId, MessageStatut statut);
}