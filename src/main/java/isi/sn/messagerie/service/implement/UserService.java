package isi.sn.messagerie.service.implement;

import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.enumeration.Role;
import isi.sn.messagerie.enumeration.UserStatus;
import isi.sn.messagerie.repository.IUserRepository;
import isi.sn.messagerie.repository.implement.UserRepository;
import isi.sn.messagerie.service.IUserService;
import isi.sn.messagerie.utils.PasswordUtil;

import java.util.List;
import java.util.Optional;

public class UserService implements IUserService {

    // On dépend de l'interface, pas de l'implémentation directe
    private final IUserRepository userRepository = new UserRepository();

    // ──────────────────────────────────────────
    // INSCRIPTION
    // ──────────────────────────────────────────

    @Override
    public void register(String username, String password, String role) {

        // RG1 : vérifier que le username n'existe pas déjà
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Ce nom d'utilisateur est déjà pris.");
        }

        // Vérifier que les champs ne sont pas vides
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant ne peut pas être vide.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Le mot de passe ne peut pas être vide.");
        }

        // RG9 : hacher le mot de passe avant de le stocker
        String hashedPassword = PasswordUtil.hash(password);

        // Construire l'objet User avec le Builder de Lombok
        User user = User.builder()
                .username(username.trim())
                .password(hashedPassword)
                .role(Role.valueOf(role.toUpperCase()))
                .status(UserStatus.OFFLINE)
                .build();

        // Enregistrer en base de données
        userRepository.insertUser(user);
    }

    // ──────────────────────────────────────────
    // CONNEXION
    // ──────────────────────────────────────────

    @Override
    public User login(String username, String password) {

        // RG2 : chercher l'utilisateur par son username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Identifiant introuvable."));

        // RG9 : vérifier le mot de passe avec BCrypt
        if (!PasswordUtil.verify(password, user.getPassword())) {
            throw new IllegalArgumentException("Mot de passe incorrect.");
        }

        // RG3 : vérifier qu'il n'est pas déjà connecté
        if (user.getStatus() == UserStatus.ONLINE) {
            throw new IllegalStateException(
                    "Cet utilisateur est déjà connecté.");
        }

        // RG4 : passer le statut à ONLINE
        userRepository.updateStatus(user.getId(), UserStatus.ONLINE);
        user.setStatus(UserStatus.ONLINE);

        return user;
    }

    // ──────────────────────────────────────────
    // DÉCONNEXION
    // ──────────────────────────────────────────

    @Override
    public void logout(Long userId) {
        // RG4 : passer le statut à OFFLINE
        userRepository.updateStatus(userId, UserStatus.OFFLINE);
    }

    // ──────────────────────────────────────────
    // RECHERCHE
    // ──────────────────────────────────────────

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getOnlineUsers() {
        return userRepository.findAllOnline();
    }
}