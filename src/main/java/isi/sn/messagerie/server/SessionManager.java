package isi.sn.messagerie.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Classe qui gère les sessions actives côté SERVEUR.
 * Elle garde en mémoire tous les utilisateurs actuellement connectés.
 *
 * ConcurrentHashMap : une Map thread-safe.
 * Thread-safe = peut être utilisée par plusieurs threads en même temps
 * sans provoquer d'erreurs (important car chaque client a son propre thread).
 */
public class SessionManager {

    /**
     * Map qui associe chaque username à son ClientHandler.
     * username → ClientHandler
     *
     * Exemple : "alice" → ClientHandler(socketAlice)
     */
    private static final Map<String, ClientHandler> sessions
            = new ConcurrentHashMap<>();

    /**
     * Ajoute une session quand un utilisateur se connecte.
     *
     * @param username : nom de l'utilisateur connecté
     * @param handler  : le thread qui gère ce client
     */
    public static void addSession(String username, ClientHandler handler) {
        sessions.put(username, handler);
        System.out.println("🟢 [SESSION] " + username
                + " connecté | total : " + sessions.size());
    }

    /**
     * Supprime une session quand un utilisateur se déconnecte.
     *
     * @param username : nom de l'utilisateur déconnecté
     */
    public static void removeSession(String username) {
        sessions.remove(username);
        System.out.println("🔴 [SESSION] " + username
                + " déconnecté | total : " + sessions.size());
    }

    /**
     * Vérifie si un utilisateur est actuellement connecté.
     * Utilisée pour empêcher la double connexion (RG3).
     *
     * @param username : nom à vérifier
     * @return true si l'utilisateur est connecté, false sinon
     */
    public static boolean isOnline(String username) {
        return sessions.containsKey(username);
    }

    /**
     * Retourne le ClientHandler d'un utilisateur connecté.
     * Utilisée pour envoyer un message en temps réel à un destinataire.
     *
     * @param username : nom de l'utilisateur
     * @return son ClientHandler, ou null s'il n'est pas connecté
     */
    public static ClientHandler getHandler(String username) {
        return sessions.get(username);
    }

    /**
     * Retourne toutes les sessions actives.
     */
    public static Map<String, ClientHandler> getAllSessions() {
        return sessions;
    }
}