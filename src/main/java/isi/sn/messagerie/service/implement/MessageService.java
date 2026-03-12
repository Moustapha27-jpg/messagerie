package isi.sn.messagerie.service.implement;

import isi.sn.messagerie.entity.Message;
import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.enumeration.MessageStatut;
import isi.sn.messagerie.enumeration.UserStatus;
import isi.sn.messagerie.repository.IMessageRepository;
import isi.sn.messagerie.repository.IUserRepository;
import isi.sn.messagerie.repository.implement.MessageRepository;
import isi.sn.messagerie.repository.implement.UserRepository;
import isi.sn.messagerie.service.IMessageService;

import java.util.List;

public class MessageService implements IMessageService {

    private final IMessageRepository messageRepository = new MessageRepository();
    private final IUserRepository    userRepository    = new UserRepository();

    // ──────────────────────────────────────────
    // ENVOYER UN MESSAGE
    // ──────────────────────────────────────────

    @Override
    public void sendMessage(Long senderId, Long receiverId, String contenu) {

        // RG7 : contenu non vide
        if (contenu == null || contenu.isBlank()) {
            throw new IllegalArgumentException(
                    "Le message ne peut pas être vide.");
        }

        // RG7 : contenu max 1000 caractères
        if (contenu.length() > 1000) {
            throw new IllegalArgumentException(
                    "Le message ne doit pas dépasser 1000 caractères.");
        }

        // RG5 : vérifier que l'expéditeur existe et est connecté
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Expéditeur introuvable."));

        if (sender.getStatus() != UserStatus.ONLINE) {
            throw new IllegalStateException(
                    "L'expéditeur doit être connecté.");
        }

        // RG5 : vérifier que le destinataire existe
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Destinataire introuvable."));

        // Construire le message avec le Builder de Lombok
        Message message = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .contenu(contenu.trim())
                .statut(MessageStatut.ENVOYE)
                .build();

        // Enregistrer en base de données
        messageRepository.insertMessage(message);

        // RG6 : si le destinataire est en ligne → passer à RECU
        if (receiver.getStatus() == UserStatus.ONLINE) {
            messageRepository.updateStatut(message.getId(), MessageStatut.RECU);
        }
        // Sinon : reste ENVOYE et sera livré à sa prochaine connexion
    }

    // ──────────────────────────────────────────
    // HISTORIQUE CONVERSATION
    // ──────────────────────────────────────────

    @Override
    public List<Message> getConversation(Long senderId, Long receiverId) {
        // RG8 : ordre chronologique géré dans le repository
        return messageRepository.findConversation(senderId, receiverId);
    }

    // ──────────────────────────────────────────
    // LIVRAISON MESSAGES HORS LIGNE (RG6)
    // ──────────────────────────────────────────

    @Override
    public List<Message> deliverPendingMessages(Long receiverId) {

        // Récupérer tous les messages ENVOYE pour cet utilisateur
        List<Message> pending =
                messageRepository.findPendingMessages(receiverId);

        // Passer tous ces messages à RECU
        pending.forEach(msg ->
                messageRepository.updateStatut(msg.getId(), MessageStatut.RECU)
        );

        return pending;
    }

    // ──────────────────────────────────────────
    // MARQUER COMME LU
    // ──────────────────────────────────────────

    @Override
    public void markAsRead(Long senderId, Long receiverId) {
        messageRepository.markAllAsRead(senderId, receiverId);
    }

    @Override
    public void updateStatut(Long messageId, MessageStatut statut) {
        messageRepository.updateStatut(messageId, statut);
    }
}