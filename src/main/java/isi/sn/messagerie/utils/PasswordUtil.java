package isi.sn.messagerie.utils;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Classe utilitaire pour gérer les mots de passe.
 * On ne stocke JAMAIS un mot de passe en clair dans la base de données.
 * On utilise BCrypt pour le hacher (transformer en code illisible).
 *
 * Exemple :
 *   "monMotDePasse" → "$2a$10$xyz..." (impossible à retrouver)
 */
public class PasswordUtil {

    /**
     * Transforme un mot de passe en clair en mot de passe haché.
     * Le résultat est différent à chaque appel même avec le même mot de passe.
     *
     * @param password : le mot de passe en clair saisi par l'utilisateur
     * @return le mot de passe haché à stocker en base de données
     */
    public static String hash(String password) {
        // gensalt() génère un "sel" aléatoire pour sécuriser le hachage
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * Vérifie si un mot de passe en clair correspond au mot de passe haché.
     * Utilisée lors de la connexion pour vérifier le mot de passe saisi.
     *
     * @param plainPassword  : le mot de passe saisi par l'utilisateur
     * @param hashedPassword : le mot de passe haché stocké en base
     * @return true si le mot de passe est correct, false sinon
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}