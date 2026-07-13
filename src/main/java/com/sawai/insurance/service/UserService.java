package com.sawai.insurance.service;

import com.sawai.insurance.entity.User;
import com.sawai.insurance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Authenticate user by username and password.
     * Generates a new token on each login and persists it to the database.
     */
    public User login(String username, String password) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return null;
        }
        User user = optionalUser.get();
        if (!user.getPassword().equals(password)) {
            return null;
        }
        // Generate new token on each login
        String token = UUID.randomUUID().toString();
        user.setToken(token);
        return userRepository.save(user);
    }

    /**
     * Register a new user (ADMIN or AGENT).
     * Returns null if username already exists.
     */
    public User register(String username, String password, String role) {
        if (userRepository.findByUsername(username).isPresent()) {
            return null; // username taken
        }
        User user = new User(username, password, role.toUpperCase(), null);
        return userRepository.save(user);
    }

    /**
     * Validate token and return the associated user.
     */
    public Optional<User> validateToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByToken(token);
    }
}
