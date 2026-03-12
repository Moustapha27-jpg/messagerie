package isi.sn.messagerie.controller;

import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.enumeration.Role;
import isi.sn.messagerie.network.SocketClient;
import isi.sn.messagerie.protocol.Request;
import isi.sn.messagerie.protocol.RequestType;
import isi.sn.messagerie.protocol.Response;
import isi.sn.messagerie.repository.implement.UserRepository;
import isi.sn.messagerie.utils.JpaUtil;
import isi.sn.messagerie.utils.SceneManager;
import jakarta.persistence.EntityManager;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.hibernate.Session;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class InscriptionController implements Initializable {

    @FXML private TextField        txtIdentifiant;
    @FXML private TextField        txtMotDePasse;
    @FXML private ComboBox<Role> cmbRole;
    @FXML private Button           btnRetour;
    @FXML private Text             txtMessage;

    EntityManager entityManager = JpaUtil.getEntityManagerFactory().createEntityManager();
    UserRepository userRepository = new UserRepository();
    // ──────────────────────────────────────────
    // INITIALISATION — remplir le ComboBox
    // ──────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        cmbRole.getItems().addAll(Role.values());
    }

    // ──────────────────────────────────────────
    // INSCRIPTION — envoie au serveur
    // ──────────────────────────────────────────

    @FXML
    private void accesMessagerie(ActionEvent event) {
        String identifiant = txtIdentifiant.getText().trim();
        String motDePasse  = txtMotDePasse.getText().trim();
        Role role        = cmbRole.getValue();
        User user= new User(
                txtIdentifiant.getText().trim(),
                txtMotDePasse.getText().trim()
                ,cmbRole.getValue());

        // Vérifier que les champs ne sont pas vides
        if (identifiant.isEmpty() || motDePasse.isEmpty() || role == null) {
            afficherMessage("Veuillez remplir tous les champs.", false);
            return;
        }

        // Vérifier longueur minimum identifiant
        if (identifiant.length() < 3) {
            afficherMessage(
                    "L'identifiant doit contenir au moins 3 caractères.", false);
            return;
        }

        // Vérifier longueur minimum mot de passe
        if (motDePasse.length() < 4) {
            afficherMessage(
                    "Le mot de passe doit contenir au moins 4 caractères.", false);
            return;
        }

        // Construire la requête REGISTER
        // senderUsername = identifiant
        // content        = mot de passe
        // data           = rôle
        Request request = new Request(
                RequestType.REGISTER,
                identifiant,
                null,
                motDePasse,
                role
        );

        // Envoyer au serveur et attendre la réponse
        Response response = SocketClient.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            userRepository.insertUser(user);
            afficherMessage("Compte créé avec succès !", true);

            // Retourner à la page de connexion après inscription
            SceneManager.switchScene(event,
                    "/isi/sn/messagerie/connexion-view.fxml");

        } else {
            // Afficher le message d'erreur retourné par le serveur
            afficherMessage(response.getMessage(), false);
        }
    }

    // ──────────────────────────────────────────
    // RETOUR → CONNEXION
    // ──────────────────────────────────────────

    @FXML
    private void allerConnexion(ActionEvent event) {
        SceneManager.switchScene(event,
                "/isi/sn/messagerie/connexion-view.fxml");
    }

    // ──────────────────────────────────────────
    // QUITTER
    // ──────────────────────────────────────────

    @FXML
    private void fermerApplication() {
        Stage stage = (Stage) btnRetour.getScene().getWindow();
        stage.close();
    }

    // ──────────────────────────────────────────
    // UTILITAIRE — afficher message inline
    // ──────────────────────────────────────────

    private void afficherMessage(String message, boolean succes) {
        if (txtMessage != null) {
            txtMessage.setText(message);
            txtMessage.setFill(succes ? Color.GREEN : Color.RED);
        }
    }
}