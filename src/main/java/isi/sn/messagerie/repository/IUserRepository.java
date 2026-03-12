package isi.sn.messagerie.repository;

import isi.sn.messagerie.entity.User;
import isi.sn.messagerie.enumeration.UserStatus;

import java.util.Optional;
import java.util.List;

public interface IUserRepository {

    public void insertUser(User user);

    // READ
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    List<User> findAllOnline();
    boolean existsByUsername(String username);

    // UPDATE
//    void update(User user);
    void updateStatus(Long userId, UserStatus status);
}
