package com.trimanagepro.service;

import com.trimanagepro.domain.User;
import com.trimanagepro.domain.UserRole;
import com.trimanagepro.domain.UserSession;
import com.trimanagepro.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // TODO: Add hashing verification here later
            if (user.getPassword().equals(password)) {
                UserSession.getInstance().login(user);
                return true;
            }
        }
        return false;
    }

    public void registerUser(String username, String password, UserRole role) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        User newUser = new User(null, username, password, role);
        userRepository.save(newUser);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getEmployees() {
        return userRepository.findByRole(UserRole.EMPLOYEE.name());
    }
    
    public void deleteUser(Long userId) {
        userRepository.deleteUser(userId);
    }
}
