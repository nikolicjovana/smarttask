package com.smarttask.service;

import com.smarttask.entity.User;
import org.mindrot.jbcrypt.BCrypt;
import org.eclipse.microprofile.jwt.Claims;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import io.smallrye.jwt.build.Jwt;

@ApplicationScoped
public class AuthService {

    private static final Logger LOG = Logger.getLogger(AuthService.class);

    public String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            LOG.error("Error verifying password", e);
            return false;
        }
    }

    public String generateToken(String username, String userId) {
        Set<String> groups = new HashSet<>();
        groups.add("user");

        return Jwt.issuer("https://smarttask.com")
                .upn(username)
                .subject(userId)
                .groups(groups)
                .claim(Claims.preferred_username.name(), username)
                .expiresAt(Instant.now().plusSeconds(86400)) // 24 hours
                .sign();
    }

    public User registerUser(String username, String email, String password, String firstName, String lastName) {
        // Check if user already exists
        User existingUser = User.find("username = ?1 or email = ?2", username, email).firstResult();
        if (existingUser != null) {
            throw new RuntimeException("User already exists");
        }

        User user = new User();
        user.username = username;
        user.email = email;
        user.password = hashPassword(password);
        user.firstName = firstName;
        user.lastName = lastName;
        user.persist();

        return user;
    }

    public User authenticateUser(String username, String password) {
        User user = User.find("username = ?1", username).firstResult();
        if (user == null) {
            throw new RuntimeException("Invalid credentials");
        }

        if (!verifyPassword(password, user.password)) {
            throw new RuntimeException("Invalid credentials");
        }

        return user;
    }
}

