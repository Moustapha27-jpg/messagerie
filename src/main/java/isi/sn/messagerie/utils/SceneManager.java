package isi.sn.messagerie.utils;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe utilitaire pour changer de page dans l'application JavaFX.
 * On l'utilise dans tous les controllers pour naviguer entre les vues.
 */
public class SceneManager {

    /**
     * Change la page affichée à l'écran.
     *
     * @param event    : l'événement du bouton cliqué (pour récupérer la fenêtre)
     * @param fxmlPath : le chemin vers le fichier FXML de la page cible
     */
    public static void switchScene(ActionEvent event, String fxmlPath) {
        try {
            // 1. On charge le fichier FXML depuis les resources
            java.net.URL url = SceneManager.class.getResource(fxmlPath);

            // 2. Si le fichier n'existe pas, on affiche une erreur
            if (url == null) {
                System.err.println("❌ Fichier FXML introuvable : " + fxmlPath);
                return;
            }

            // 3. On crée un loader avec l'URL du fichier FXML
            FXMLLoader loader = new FXMLLoader(url);

            // 4. On charge le contenu du fichier FXML
            Parent root = loader.load();

            // 5. On récupère la fenêtre actuelle depuis le bouton cliqué
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // 6. On remplace la scène actuelle par la nouvelle
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}