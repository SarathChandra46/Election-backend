package com.springbootsql.controller;

import com.springbootsql.model.User;
import com.springbootsql.service.UserService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        log.info("/api/auth/register hit with body: username={}, email={}, role={}", user.getUsername(), user.getEmail(), user.getRole());

        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()
                || user.getRole() == null || user.getRole().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "username, email, password, and role are required."
            ));
        }

        if (userService.existsByEmail(user.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "message", "Email already registered."
            ));
        }

        User savedUser = userService.register(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Registration successful. Please sign in.",
                "data", toSafeUser(savedUser)
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        log.info("/api/auth/login hit for email={}", loginRequest.getEmail());

        if (loginRequest.getEmail() == null || loginRequest.getEmail().isBlank()
                || loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "email and password are required."
            ));
        }

        Optional<User> existingUser = userService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());

        if (existingUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "success", false,
                    "message", "Invalid email or password."
            ));
        }

        User user = existingUser.get();
        Map<String, Object> authData = new HashMap<>();
        authData.put("token", "mock-jwt-token-" + user.getId());
        authData.put("user", toSafeUser(user));

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Login successful.",
                "data", authData
        ));
    }

    @GetMapping("/users")
    public List<Map<String, Object>> getUsers() {
        return userService.findAll().stream()
                .map(this::toSafeUser)
                .collect(Collectors.toList());
    }

    private Map<String, Object> toSafeUser(User user) {
        Map<String, Object> safeUser = new HashMap<>();
        safeUser.put("id", user.getId());
        safeUser.put("uid", user.getId());
        safeUser.put("username", user.getUsername());
        safeUser.put("name", user.getUsername());
        safeUser.put("email", user.getEmail());
        safeUser.put("role", user.getRole());
        return safeUser;
    }
}
