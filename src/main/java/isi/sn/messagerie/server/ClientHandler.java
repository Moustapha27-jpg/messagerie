package isi.sn.messagerie.server;

import isi.sn.messagerie.entity.Message;
import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.protocol.Request;
import isi.sn.messagerie.protocol.Response;
import isi.sn.messagerie.service.implement.MessageService;
import isi.sn.messagerie.service.implement.UserService;
import isi.sn.messagerie.service.IMessageService;
import isi.sn.messagerie.service.IUserService;

import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * Classe qui gère la communication avec UN client connecté.
 * Chaque client connecté a son propre ClientHandler dans son propre thread.
 *
 * Implements Runnable = peut être exécuté dans un Thread.
 * La méthode run() est appelée automatiquement quand le thread démarre.
 */
public class ClientHandler implements Runnable {

    private final Socket       clientSocket;  // Connexion avec le client
    private ObjectOutputStream output;        // Pour envoyer au client
    private ObjectInputStream  input;         // Pour recevoir du client
    private User               connectedUser; // L'utilisateur connecté sur ce socket

    // Services pour accéder à la logique métier
    private final IUserService    userService    = new UserService();
    private final IMessageService messageService = new MessageService();

    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    // ──────────────────────────────────────────
    // RUN — méthode principale du thread
    // ──────────────────────────────────────────

    /**
     * Méthode exécutée dans le thread.
     * Tourne en boucle et attend les requêtes du client.
     */
    @Override
    public void run() {
        try {
            // Initialiser les flux d'entrée/sortie
            output = new ObjectOutputStream(clientSocket.getOutputStream());
            input  = new ObjectInputStream(clientSocket.getInputStream());

            // Boucle infinie : on attend les requêtes du client
            while (true) {
                // Lire la requête envoyée par le client
                Request request = (Request) input.readObject();

                // Traiter la requête
                handleRequest(request);
            }

        } catch (IOException e) {
            // EOFException = le client s'est déconnecté brutalement (RG10)
            System.out.println("⚠️ Client déconnecté : "
                    + (connectedUser != null
                    ? connectedUser.getUsername() : "inconnu"));
            handleDisconnect();

        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            // Toujours fermer la connexion à la fin
            closeConnection();
        }
    }

    // ──────────────────────────────────────────
    // ROUTER — redirige vers la bonne méthode
    // ──────────────────────────────────────────

    /**
     * Lit le type de la requête et appelle la méthode correspondante.
     */
    private void handleRequest(Request request) {
        switch (request.getType()) {
            case LOGIN            -> handleLogin(request);
            case REGISTER         -> handleRegister(request);
            case LOGOUT           -> handleLogout();
            case SEND_MESSAGE     -> handleSendMessage(request);
            case GET_CONVERSATION -> handleGetConversation(request);
            case GET_ONLINE_USERS -> handleGetOnlineUsers();
            case GET_ALL_USERS    -> handleGetAllUsers();
            default -> sendResponse(
                    new Response(false, "Requête inconnue.", null));
        }
    }

    // ──────────────────────────────────────────
    // LOGIN
    // ──────────────────────────────────────────

    private void handleLogin(Request request) {
        try {
            // RG3 : vérifier qu'il n'est pas déjà connecté
            if (SessionManager.isOnline(request.getSenderUsername())) {
                sendResponse(new Response(false,
                        "Utilisateur déjà connecté.", null));
                return;
            }

            // Appeler le service pour vérifier identifiant/mot de passe
            User user = userService.login(
                    request.getSenderUsername(),
                    request.getContent()
            );

            // Sauvegarder l'utilisateur connecté sur ce socket
            connectedUser = user;

            // Enregistrer la session dans le SessionManager
            SessionManager.addSession(user.getUsername(), this);

            // RG6 : livrer les messages reçus pendant qu'il était hors ligne
            List<Message> pending =
                    messageService.deliverPendingMessages(user.getId());

            // Envoyer la réponse de succès avec l'objet User
            sendResponse(new Response(true, "Connexion réussie.", user));

            // Si des messages en attente → les envoyer aussi
            if (!pending.isEmpty()) {
                sendResponse(new Response(true, "PENDING_MESSAGES", pending));
            }

            // RG12 : journaliser la connexion
            System.out.println("📥 [LOGIN] " + user.getUsername());

        } catch (Exception e) {
            sendResponse(new Response(false, e.getMessage(), null));
        }
    }

    // ──────────────────────────────────────────
    // REGISTER
    // ──────────────────────────────────────────

    private void handleRegister(Request request) {
        try {
            // content = mot de passe, data = rôle
            userService.register(
                    request.getSenderUsername(),
                    request.getContent(),
                    (String) request.getData()
            );

            sendResponse(new Response(true, "Inscription réussie.", null));
            System.out.println("📝 [REGISTER] " + request.getSenderUsername());

        } catch (Exception e) {
            sendResponse(new Response(false, e.getMessage(), null));
        }
    }

    // ──────────────────────────────────────────
    // LOGOUT
    // ──────────────────────────────────────────

    private void handleLogout() {
        if (connectedUser != null) {
            // RG4 : passer le statut à OFFLINE
            userService.logout(connectedUser.getId());
            SessionManager.removeSession(connectedUser.getUsername());
            System.out.println("🚪 [LOGOUT] " + connectedUser.getUsername());
            connectedUser = null;
        }
        sendResponse(new Response(true, "Déconnexion réussie.", null));
    }

    // ──────────────────────────────────────────
    // SEND MESSAGE
    // ──────────────────────────────────────────

    private void handleSendMessage(Request request) {
        try {
            // Trouver le destinataire dans la BDD
            User receiver = userService
                    .findByUsername(request.getReceiverUsername())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Destinataire introuvable."));

            // Enregistrer le message en BDD
            messageService.sendMessage(
                    connectedUser.getId(),
                    receiver.getId(),
                    request.getContent()
            );

            sendResponse(new Response(true, "Message envoyé.", null));

            // Notifier le destinataire en temps réel s'il est connecté
            ClientHandler receiverHandler =
                    SessionManager.getHandler(request.getReceiverUsername());

            if (receiverHandler != null) {
                // Le destinataire est connecté → on lui envoie le message
                receiverHandler.sendResponse(
                        new Response(true, "NEW_MESSAGE", request.getContent())
                );
            }
            // Sinon : RG6, le message est en BDD et sera livré à sa connexion

            System.out.println("💬 [MSG] " + connectedUser.getUsername()
                    + " → " + request.getReceiverUsername());

        } catch (Exception e) {
            sendResponse(new Response(false, e.getMessage(), null));
        }
    }

    // ──────────────────────────────────────────
    // GET CONVERSATION
    // ──────────────────────────────────────────

    private void handleGetConversation(Request request) {
        try {
            User receiver = userService
                    .findByUsername(request.getReceiverUsername())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Utilisateur introuvable."));

            // Récupérer l'historique (RG8 : ordre chronologique)
            List<Message> conversation = messageService
                    .getConversation(connectedUser.getId(), receiver.getId());

            // Marquer les messages comme lus
            messageService.markAsRead(receiver.getId(), connectedUser.getId());

            sendResponse(new Response(true,
                    "Conversation récupérée.", conversation));

        } catch (Exception e) {
            sendResponse(new Response(false, e.getMessage(), null));
        }
    }

    // ──────────────────────────────────────────
    // GET ONLINE USERS
    // ──────────────────────────────────────────

    private void handleGetOnlineUsers() {
        try {
            sendResponse(new Response(
                    true,
                    "Utilisateurs en ligne.",
                    userService.getOnlineUsers()
            ));
        } catch (Exception e) {
            sendResponse(new Response(false, e.getMessage(), null));
        }
    }

    // ──────────────────────────────────────────
    // GET ALL USERS (RG13 - ORGANISATEUR)
    // ──────────────────────────────────────────

    private void handleGetAllUsers() {
        try {
            sendResponse(new Response(
                    true,
                    "Liste des membres.",
                    userService.getAllUsers()
            ));
        } catch (Exception e) {
            sendResponse(new Response(false, e.getMessage(), null));
        }
    }

    // ──────────────────────────────────────────
    // DÉCONNEXION INATTENDUE (RG10)
    // ──────────────────────────────────────────

    /**
     * Appelée quand le client se déconnecte sans faire de LOGOUT.
     * Par exemple : fermeture brutale de l'application.
     */
    private void handleDisconnect() {
        if (connectedUser != null) {
            // RG4 : passer en OFFLINE même sans LOGOUT explicite
            userService.logout(connectedUser.getId());
            SessionManager.removeSession(connectedUser.getUsername());
            System.out.println("💔 [DISCONNECT] " + connectedUser.getUsername());
        }
    }

    // ──────────────────────────────────────────
    // UTILITAIRES
    // ──────────────────────────────────────────

    /**
     * Envoie une réponse au client.
     * synchronized = thread-safe, évite les conflits si plusieurs
     * threads essaient d'écrire en même temps.
     */
    public synchronized void sendResponse(Response response) {
        try {
            output.writeObject(response);
            output.flush();
        } catch (IOException e) {
            System.err.println("❌ Erreur envoi réponse : " + e.getMessage());
        }
    }

    /**
     * Ferme tous les flux et la connexion socket.
     * Toujours dans un bloc finally pour être sûr que c'est exécuté.
     */
    private void closeConnection() {
        try {
            if (input        != null) input.close();
            if (output       != null) output.close();
            if (clientSocket != null
                    && !clientSocket.isClosed()) clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}