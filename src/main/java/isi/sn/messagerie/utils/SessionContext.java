package isi.sn.messagerie.utils;

import isi.sn.messagerie.entity.User;

/**
 * Classe qui stocke l'utilisateur connecté pendant toute la session.
 * C'est une classe statique, donc accessible depuis n'importe quel controller.
 * Fonctionne comme une variable globale pour l'utilisateur connecté.
 */
public class SessionContext {

    // Variable statique qui contient l'utilisateur connecté
    // null = personne n'est connecté
    private static User currentUser;

    /**
     * Enregistre l'utilisateur qui vient de se connecter.
     * Appelée après un login réussi.
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Retourne l'utilisateur actuellement connecté.
     * Utilisée dans les controllers pour savoir qui est connecté.
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Efface l'utilisateur connecté.
     * Appelée lors de la déconnexion.
     */
    public static void clear() {
        currentUser = null;
    }
}