package isi.sn.messagerie.server;

import isi.sn.messagerie.utils.JpaUtil;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Classe principale du serveur socket.
 * Elle attend les connexions des clients et crée un thread pour chacun.
 *
 * Fonctionnement :
 * 1. On ouvre un ServerSocket sur un port (5000)
 * 2. On attend qu'un client se connecte (accept())
 * 3. Quand un client arrive, on crée un ClientHandler dans un nouveau thread
 * 4. On recommence à attendre le prochain client (boucle while)
 */
public class Server {

    // Port sur lequel le serveur écoute les connexions
    private static final int PORT = 5000;

    private ServerSocket serverSocket;
    private boolean      running = false;

    /**
     * Démarre le serveur et attend les connexions.
     * Cette méthode tourne en boucle infinie jusqu'à l'arrêt du serveur.
     */
    public void start() {
        try {
            // Ouvrir le serveur sur le port 5000
            serverSocket = new ServerSocket(PORT);
            running = true;
            System.out.println("✅ Serveur démarré sur le port " + PORT);

            // Boucle infinie : on attend les clients
            while (running) {

                // accept() bloque jusqu'à ce qu'un client se connecte
                Socket clientSocket = serverSocket.accept();
                System.out.println("🔗 Nouveau client : "
                        + clientSocket.getInetAddress().getHostAddress());

                // RG11 : créer un thread séparé pour ce client
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start(); // Démarrer le thread
            }

        } catch (IOException e) {
            System.err.println("❌ Erreur serveur : " + e.getMessage());
        } finally {
            stop();
        }
    }

    /**
     * Arrête proprement le serveur.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            // Fermer la connexion à la base de données
            JpaUtil.shutdown();
            System.out.println("🛑 Serveur arrêté.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}