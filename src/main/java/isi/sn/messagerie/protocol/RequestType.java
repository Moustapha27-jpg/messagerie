package isi.sn.messagerie.protocol;

/**
 * Enumération qui liste tous les types de requêtes possibles
 * entre le client JavaFX et le serveur socket.
 *
 * Chaque action de l'utilisateur correspond à un type de requête.
 */
public enum RequestType {

    LOGIN,           // Connexion d'un utilisateur
    REGISTER,        // Inscription d'un nouvel utilisateur
    LOGOUT,          // Déconnexion d'un utilisateur
    SEND_MESSAGE,    // Envoi d'un message à un autre utilisateur
    GET_CONVERSATION,// Récupérer l'historique avec un utilisateur
    GET_ONLINE_USERS,// Récupérer la liste des utilisateurs connectés
    GET_ALL_USERS    // Récupérer tous les membres (ORGANISATEUR seulement)
}