package isi.sn.messagerie.network;

import isi.sn.messagerie.protocol.Request;
import isi.sn.messagerie.protocol.Response;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

import java.io.*;
import java.net.Socket;

/**
 * Classe qui gère la connexion entre le CLIENT JavaFX et le SERVEUR.
 *
 * Pattern Singleton : une seule instance dans toute l'application.
 * Cela évite d'ouvrir plusieurs connexions au serveur.
 *
 * Utilisation :
 *   SocketClient.getInstance().connect("localhost", 5000);
 *   Response r = SocketClient.getInstance().sendRequest(request);
 */
public class SocketClient {

    // ── Singleton ─────────────────────────────

    // Instance unique de la classe
    private static SocketClient instance;

    /**
     * Retourne l'instance unique.
     * Crée l'instance si elle n'existe pas encore.
     */
    public static SocketClient getInstance() {
        if (instance == null) {
            instance = new SocketClient();
        }
        return instance;
    }

    // ── Attributs ─────────────────────────────

    private Socket             socket;    // La connexion réseau
    private ObjectOutputStream output;   // Pour envoyer des objets au serveur
    private ObjectInputStream  input;    // Pour recevoir des objets du serveur
    private boolean            connected = false; // État de la connexion

    // Constructeur privé (Singleton)
    private SocketClient() {}

    // ──────────────────────────────────────────
    // CONNEXION AU SERVEUR
    // ──────────────────────────────────────────

    /**
     * Ouvre une connexion avec le serveur.
     * Doit être appelée au démarrage de l'application.
     *
     * @param host : adresse du serveur (ex: "localhost")
     * @param port : port du serveur (ex: 5000)
     */
    public void connect(String host, int port) {
        try {
            // Ouvrir la connexion réseau
            socket = new Socket(host, port);

            // ObjectOutputStream pour envoyer des objets Java
            output = new ObjectOutputStream(socket.getOutputStream());

            // ObjectInputStream pour recevoir des objets Java
            input  = new ObjectInputStream(socket.getInputStream());

            connected = true;
            System.out.println("✅ Connecté au serveur " + host + ":" + port);

        } catch (IOException e) {
            connected = false;
            System.err.println("❌ Connexion impossible : " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────
    // ENVOI D'UNE REQUÊTE
    // ──────────────────────────────────────────

    /**
     * Envoie une requête au serveur et attend la réponse.
     * C'est une communication synchrone : on envoie, on attend, on reçoit.
     *
     * @param request : la requête à envoyer
     * @return la réponse du serveur
     */
    public Response sendRequest(Request request) {
        try {
            // Envoyer l'objet Request au serveur
            output.writeObject(request);
            output.flush(); // Forcer l'envoi immédiat

            // Attendre et lire la réponse du serveur
            return (Response) input.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("❌ Erreur communication : " + e.getMessage());
            // Retourner une réponse d'erreur si problème réseau
            return new Response(false,
                    "Erreur de communication avec le serveur.", null);
        }
    }

    // ──────────────────────────────────────────
    // DÉCONNEXION
    // ──────────────────────────────────────────

    /**
     * Ferme proprement la connexion avec le serveur.
     * Appelée quand l'application se ferme.
     */
    public void disconnect() {
        try {
            connected = false;
            if (input  != null) input.close();
            if (output != null) output.close();
            if (socket != null && !socket.isClosed()) socket.close();
            System.out.println("🔌 Déconnecté du serveur.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Response readIncoming() {
        new Thread(() -> {
            try {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                String message;
                while ((message = reader.readLine()) != null) {
                    System.out.println("Message reçu : " + message);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
        return null;
    }
    public boolean isConnected() { return connected; }
}