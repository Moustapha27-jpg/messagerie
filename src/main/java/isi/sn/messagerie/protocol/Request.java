package isi.sn.messagerie.protocol;

import java.io.Serializable;

/**
 * Objet envoyé du CLIENT vers le SERVEUR.
 * Contient toutes les informations nécessaires pour traiter une action.
 *
 * Serializable = permet d'envoyer cet objet via le réseau (socket).
 * Sans Serializable, on ne peut pas l'envoyer avec ObjectOutputStream.
 */
public class Request implements Serializable {

    // Type de la requête (LOGIN, REGISTER, SEND_MESSAGE...)
    private RequestType type;

    // Nom de l'utilisateur qui envoie la requête
    private String senderUsername;

    // Nom du destinataire (utilisé pour SEND_MESSAGE et GET_CONVERSATION)
    private String receiverUsername;

    // Contenu principal : mot de passe pour LOGIN, texte pour SEND_MESSAGE
    private String content;

    // Données supplémentaires : rôle pour REGISTER par exemple
    private Object data;

    // Constructeur vide obligatoire pour la sérialisation
    public Request() {}

    // Constructeur avec tous les champs
    public Request(RequestType type, String senderUsername,
                   String receiverUsername, String content, Object data) {
        this.type             = type;
        this.senderUsername   = senderUsername;
        this.receiverUsername = receiverUsername;
        this.content          = content;
        this.data             = data;
    }

    // ── Getters ───────────────────────────────
    public RequestType getType()             { return type; }
    public String getSenderUsername()        { return senderUsername; }
    public String getReceiverUsername()      { return receiverUsername; }
    public String getContent()               { return content; }
    public Object getData()                  { return data; }

    // ── Setters ───────────────────────────────
    public void setType(RequestType type)                { this.type = type; }
    public void setSenderUsername(String senderUsername) { this.senderUsername = senderUsername; }
    public void setReceiverUsername(String r)            { this.receiverUsername = r; }
    public void setContent(String content)               { this.content = content; }
    public void setData(Object data)                     { this.data = data; }
}