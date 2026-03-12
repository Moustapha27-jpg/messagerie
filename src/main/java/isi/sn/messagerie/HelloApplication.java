package isi.sn.messagerie;

import isi.sn.messagerie.network.SocketClient;
import isi.sn.messagerie.server.Server;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principale de l'application JavaFX.
 * C'est ici que tout démarre.
 *
 * Ordre au démarrage :
 * 1. Lancer le serveur socket dans un thread background
 * 2. Attendre que le serveur soit prêt
 * 3. Connecter le client socket au serveur
 * 4. Afficher la page de connexion
 */
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // ── Étape 1 : Démarrer le serveur dans un thread séparé ──
        Thread serverThread = new Thread(() -> new Server().start());

        // daemon = true : le thread s'arrête automatiquement
        // quand l'application JavaFX se ferme
        serverThread.setDaemon(true);
        serverThread.start();

        // ── Étape 2 : Attendre que le serveur soit prêt ──
        // On attend 1 seconde pour que le serveur soit bien démarré
        Thread.sleep(1000);

        // ── Étape 3 : Connecter le client socket ──
        SocketClient.getInstance().connect("localhost", 5000);

        // ── Étape 4 : Charger et afficher la page de connexion ──
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/isi/sn/messagerie/connexion-view.fxml")
        );
        Scene scene = new Scene(loader.load());
        stage.setTitle("Messagerie Association");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Appelée automatiquement quand l'application se ferme.
     * On ferme proprement la connexion socket.
     */
    @Override
    public void stop() throws Exception {
        SocketClient.getInstance().disconnect();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
