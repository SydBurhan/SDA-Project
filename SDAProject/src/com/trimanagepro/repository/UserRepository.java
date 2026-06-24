package com.trimanagepro.repository;

import com.trimanagepro.domain.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    User save(User user);
    List<User> findAll();
    List<User> findByRole(String role);
    void deleteUser(Long userId);
}
