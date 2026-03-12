package isi.sn.messagerie.protocol;

import java.io.Serializable;

/**
 * Objet envoyé du SERVEUR vers le CLIENT.
 * Contient le résultat d'une requête traitée par le serveur.
 *
 * Serializable = permet d'envoyer cet objet via le réseau.
 */
public class Response implements Serializable {

    // true = succès, false = erreur
    private boolean success;

    // Message explicatif : "Connexion réussie" ou "Mot de passe incorrect"
    private String message;

    // Données retournées : un User, une List<Message>, etc.
    // On utilise Object pour pouvoir retourner n'importe quel type
    private Object data;

    // Constructeur vide
    public Response() {}

    // Constructeur avec tous les champs
    public Response(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data    = data;
    }

    // ── Getters ───────────────────────────────
    public boolean isSuccess()  { return success; }
    public String  getMessage() { return message; }
    public Object  getData()    { return data; }

    // ── Setters ───────────────────────────────
    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message)  { this.message = message; }
    public void setData(Object data)        { this.data = data; }
}