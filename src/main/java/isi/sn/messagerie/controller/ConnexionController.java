package isi.sn.messagerie.controller;

import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.network.SocketClient;
import isi.sn.messagerie.protocol.Request;
import isi.sn.messagerie.protocol.RequestType;
import isi.sn.messagerie.protocol.Response;
import isi.sn.messagerie.utils.SceneManager;
import isi.sn.messagerie.utils.SessionContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ConnexionController {

    @FXML private TextField txtIdentifiant;
    @FXML private TextField txtMotDePasse;
    @FXML private Button    btnQuitter;

    // ──────────────────────────────────────────
    // CONNEXION — vérifie identifiant + mot de passe
    // ──────────────────────────────────────────

    @FXML
    private void accesMessagerie(ActionEvent event) {
        String identifiant = txtIdentifiant.getText().trim();
        String motDePasse  = txtMotDePasse.getText().trim();

        // Vérifier que les champs ne sont pas vides
        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Champs requis",
                    "Veuillez remplir tous les champs.");
            return;
        }

        // Construire la requête LOGIN à envoyer au serveur
        // senderUsername = identifiant, content = mot de passe
        Request request = new Request(
                RequestType.LOGIN,
                identifiant,
                null,
                motDePasse,
                null
        );

        // Envoyer la requête au serveur et attendre la réponse
        Response response = SocketClient.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            // Connexion réussie → stocker l'utilisateur dans la session
            User user = (User) response.getData();
            SessionContext.setCurrentUser(user);

            System.out.println("✅ Connecté en tant que : "
                    + user.getUsername()
                    + " | rôle : " + user.getRole());

            // Naviguer vers la messagerie
            SceneManager.switchScene(event,
                    "/isi/sn/messagerie/messagerie-view.fxml");

        } else {
            // Connexion échouée → afficher le message d'erreur du serveur
            showAlert(Alert.AlertType.ERROR,
                    "Connexion échouée",
                    response.getMessage());

            // Vider le champ mot de passe et redonner le focus
            txtMotDePasse.clear();
            txtMotDePasse.requestFocus();
        }
    }

    // ──────────────────────────────────────────
    // QUITTER
    // ──────────────────────────────────────────

    @FXML
    private void fermerApplication() {
        Stage stage = (Stage) btnQuitter.getScene().getWindow();
        stage.close();
    }

    // ──────────────────────────────────────────
    // ALLER À L'INSCRIPTION
    // ──────────────────────────────────────────

    @FXML
    private void faireIscription(ActionEvent event) {
        SceneManager.switchScene(event,
                "/isi/sn/messagerie/inscription-view.fxml");
    }

    // ──────────────────────────────────────────
    // UTILITAIRE
    // ──────────────────────────────────────────

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}