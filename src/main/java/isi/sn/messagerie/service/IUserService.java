package isi.sn.messagerie.service;

import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.enumeration.UserStatus;

import java.util.List;
import java.util.Optional;

public interface IUserService {
    void register(String username, String password, String role);
    User login(String username, String password);
    void logout(Long userId);
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> getAllUsers();
    List<User> getOnlineUsers();
}