package isi.sn.messagerie.controller;

import isi.sn.messagerie.entity.Message;
import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.enumeration.UserStatus;
import isi.sn.messagerie.network.SocketClient;
import isi.sn.messagerie.protocol.Request;
import isi.sn.messagerie.protocol.RequestType;
import isi.sn.messagerie.protocol.Response;
import isi.sn.messagerie.utils.SceneManager;
import isi.sn.messagerie.utils.SessionContext;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class MessagerieController implements Initializable {

    // ── Champs FXML — liés au fichier messagerie-view.fxml ──
    @FXML private Label            currentUserLabel;
    @FXML private Label            currentRoleLabel;
    @FXML private TextField        searchField;
    @FXML private ListView<User>   membersList;
    @FXML private Label            receiverNameLabel;
    @FXML private Label            receiverStatusLabel;
    @FXML private ScrollPane       scrollPane;
    @FXML private VBox             messagesContainer;
    @FXML private TextArea         messageInput;
    @FXML private Button           sendBtn;

    // ── État de l'application ─────────────────
    private User                   currentUser;     // Utilisateur connecté
    private User                   selectedReceiver;// Destinataire sélectionné
    private ObservableList<User>   allUsers = FXCollections.observableArrayList();

    // Format d'affichage de l'heure
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    // ──────────────────────────────────────────
    // INITIALISATION
    // ──────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Récupérer l'utilisateur connecté depuis la session
        currentUser = SessionContext.getCurrentUser();

        // Afficher le nom et le rôle de l'utilisateur connecté
        currentUserLabel.setText(currentUser.getUsername());
        currentRoleLabel.setText(currentUser.getRole().name());

        // Charger la liste des membres
        loadMembers();

        // Personnaliser l'affichage de chaque cellule de la liste
        membersList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                } else {
                    // Afficher un point vert si en ligne, noir si hors ligne
                    String statut = user.getStatus() == UserStatus.ONLINE
                            ? "🟢 " : "⚫ ";
                    setText(statut + user.getUsername()
                            + "  (" + user.getRole().name() + ")");
                    setStyle("-fx-font-size: 12px; -fx-padding: 6 10;");
                }
            }
        });

        // Démarrer le thread qui écoute les nouveaux messages en temps réel
        startMessageListener();
    }

    // ──────────────────────────────────────────
    // CHARGER LA LISTE DES MEMBRES
    // ──────────────────────────────────────────

    private void loadMembers() {

        // Construire la requête pour avoir tous les membres
        Request request = new Request(
                RequestType.GET_ALL_USERS,
                currentUser.getUsername(),
                null, null, null
        );

        Response response = SocketClient.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            // Récupérer la liste depuis la réponse
            List<User> users = (List<User>) response.getData();

            // Exclure l'utilisateur connecté de la liste
            users.removeIf(u -> u.getId().equals(currentUser.getId()));

            allUsers.setAll(users);
            membersList.setItems(allUsers);
        }
    }

    // ──────────────────────────────────────────
    // SÉLECTION D'UN MEMBRE
    // ──────────────────────────────────────────

    @FXML
    private void handleSelectMember() {
        User selected = membersList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        selectedReceiver = selected;

        // Mettre à jour le header avec le nom et statut du destinataire
        receiverNameLabel.setText(selected.getUsername());
        receiverStatusLabel.setText(
                selected.getStatus() == UserStatus.ONLINE
                        ? "🟢 En ligne"
                        : "⚫ Hors ligne"
        );

        // Activer le bouton envoyer
        sendBtn.setDisable(false);

        // Charger la conversation avec ce membre
        loadConversation();
    }

    // ──────────────────────────────────────────
    // CHARGER LA CONVERSATION
    // ──────────────────────────────────────────

    private void loadConversation() {

        // Vider les messages affichés
        messagesContainer.getChildren().clear();

        // Construire la requête pour récupérer l'historique
        Request request = new Request(
                RequestType.GET_CONVERSATION,
                currentUser.getUsername(),
                selectedReceiver.getUsername(),
                null, null
        );

        Response response = SocketClient.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            List<Message> messages = (List<Message>) response.getData();

            // Afficher chaque message sous forme de bulle
            for (Message message : messages) {
                boolean isMine = message.getSender().getId()
                        .equals(currentUser.getId());

                addMessageBubble(
                        message.getContenu(),
                        message.getSender().getUsername(),
                        message.getDateEnvoi().format(TIME_FORMAT),
                        isMine
                );
            }

            // Scroller automatiquement vers le bas
            scrollToBottom();
        }
    }

    // ──────────────────────────────────────────
    // ENVOYER UN MESSAGE
    // ──────────────────────────────────────────

    @FXML
    private void handleSendMessage() {
        if (selectedReceiver == null) return;

        String contenu = messageInput.getText().trim();

        // Vérifier que le message n'est pas vide
        if (contenu.isEmpty()) return;

        // Vérifier la limite de 1000 caractères (RG7)
        if (contenu.length() > 1000) {
            showAlert(Alert.AlertType.WARNING,
                    "Message trop long",
                    "Le message ne doit pas dépasser 1000 caractères.");
            return;
        }

        // Construire la requête SEND_MESSAGE
        Request request = new Request(
                RequestType.SEND_MESSAGE,
                currentUser.getUsername(),
                selectedReceiver.getUsername(),
                contenu,
                null
        );

        Response response = SocketClient.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            // Afficher le message localement dans la bulle
            addMessageBubble(
                    contenu,
                    currentUser.getUsername(),
                    java.time.LocalTime.now().format(TIME_FORMAT),
                    true
            );

            // Vider le champ de saisie
            messageInput.clear();

            // Scroller vers le bas
            scrollToBottom();

        } else {
            showAlert(Alert.AlertType.ERROR,
                    "Erreur", response.getMessage());
        }
    }

    // ──────────────────────────────────────────
    // TOUCHE ENTRÉE POUR ENVOYER
    // ──────────────────────────────────────────

    @FXML
    private void handleEnterKey(javafx.scene.input.KeyEvent event) {
        // Entrée seule = envoyer
        // Shift + Entrée = saut de ligne
        if (event.getCode() == javafx.scene.input.KeyCode.ENTER
                && !event.isShiftDown()) {
            event.consume();
            handleSendMessage();
        }
    }

    // ──────────────────────────────────────────
    // RECHERCHE DE MEMBRES
    // ──────────────────────────────────────────

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase().trim();

        if (query.isEmpty()) {
            // Si la recherche est vide → afficher tous les membres
            membersList.setItems(allUsers);
        } else {
            // Filtrer les membres dont le nom contient la recherche
            ObservableList<User> filtered = allUsers.filtered(
                    u -> u.getUsername().toLowerCase().contains(query)
            );
            membersList.setItems(filtered);
        }
    }

    // ──────────────────────────────────────────
    // DÉCONNEXION
    // ──────────────────────────────────────────

    @FXML
    private void handleLogout(ActionEvent event) {

        // Envoyer la requête LOGOUT au serveur
        Request request = new Request(
                RequestType.LOGOUT,
                currentUser.getUsername(),
                null, null, null
        );

        SocketClient.getInstance().sendRequest(request);

        // Effacer la session locale
        SessionContext.clear();

        // Retourner à la page de connexion
        SceneManager.switchScene(event,
                "/isi/sn/messagerie/connexion-view.fxml");
    }

    // ──────────────────────────────────────────
    // ÉCOUTE DES NOUVEAUX MESSAGES EN TEMPS RÉEL
    // ──────────────────────────────────────────

    /**
     * Thread background qui écoute les messages entrants du serveur.
     * Quand un NEW_MESSAGE arrive, on l'affiche dans la conversation.
     */
    private void startMessageListener() {
        Thread listenerThread = new Thread(() -> {
            while (SessionContext.getCurrentUser() != null) {
                try {
                    // Lire la réponse entrante du serveur
                    Response response = SocketClient.getInstance()
                            .readIncoming();

                    if (response != null
                            && "NEW_MESSAGE".equals(response.getMessage())) {

                        String contenu = (String) response.getData();

                        // Platform.runLater = mettre à jour l'interface
                        // depuis un thread non-JavaFX
                        Platform.runLater(() -> {
                            if (selectedReceiver != null) {
                                addMessageBubble(
                                        contenu,
                                        selectedReceiver.getUsername(),
                                        java.time.LocalTime.now()
                                                .format(TIME_FORMAT),
                                        false
                                );
                                scrollToBottom();
                            }
                        });
                    }

                    // Livraison messages hors ligne à la connexion
                    if (response != null
                            && "PENDING_MESSAGES".equals(response.getMessage())) {
                        List<Message> pending =
                                (List<Message>) response.getData();

                        Platform.runLater(() -> {
                            for (Message msg : pending) {
                                addMessageBubble(
                                        msg.getContenu(),
                                        msg.getSender().getUsername(),
                                        msg.getDateEnvoi().format(TIME_FORMAT),
                                        false
                                );
                            }
                            scrollToBottom();
                        });
                    }

                } catch (Exception e) {
                    // Connexion perdue → sortir de la boucle
                    break;
                }
            }
        });

        // daemon = true : le thread s'arrête avec l'application
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    // ──────────────────────────────────────────
    // BULLE DE MESSAGE
    // ──────────────────────────────────────────

    /**
     * Crée une bulle de message et l'ajoute dans le conteneur.
     *
     * @param contenu  : texte du message
     * @param sender   : nom de l'expéditeur
     * @param time     : heure d'envoi
     * @param isMine   : true = message envoyé, false = message reçu
     */
    private void addMessageBubble(String contenu, String sender,
                                  String time, boolean isMine) {
        // Texte du message
        Text messageText = new Text(contenu);
        messageText.setFill(isMine ? Color.WHITE : Color.BLACK);
        messageText.setStyle("-fx-font-size: 13px;");

        // Bulle colorée autour du texte
        TextFlow bubble = new TextFlow(messageText);
        bubble.setMaxWidth(400);
        bubble.setPadding(new Insets(8, 12, 8, 12));
        bubble.setStyle(
                isMine
                        // Bulle bleue à droite pour mes messages
                        ? "-fx-background-color: #3f51b5;" +
                        "-fx-background-radius: 12 12 0 12;"
                        // Bulle grise à gauche pour les messages reçus
                        : "-fx-background-color: #e8e8e8;" +
                        "-fx-background-radius: 12 12 12 0;"
        );

        // Ligne d'info : heure (+ nom si message reçu)
        Label info = new Label(isMine ? time : sender + " · " + time);
        info.setStyle("-fx-font-size: 10px; -fx-text-fill: #999;");

        // Regrouper bulle + info dans une VBox
        VBox messageBox = new VBox(2, bubble, info);

        // Aligner à droite si c'est mon message, à gauche sinon
        HBox row = new HBox(messageBox);
        row.setPadding(new Insets(2, 0, 2, 0));

        if (isMine) {
            row.setAlignment(Pos.CENTER_RIGHT);
            info.setAlignment(Pos.CENTER_RIGHT);
        } else {
            row.setAlignment(Pos.CENTER_LEFT);
        }

        messagesContainer.getChildren().add(row);
    }

    // ──────────────────────────────────────────
    // UTILITAIRES
    // ──────────────────────────────────────────

    // Scroller automatiquement vers le dernier message
    private void scrollToBottom() {
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}