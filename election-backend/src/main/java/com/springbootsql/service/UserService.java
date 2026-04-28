package com.springbootsql.service;

import com.springbootsql.model.User;
import com.springbootsql.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(User user) {
        log.info("Register request received for email={}", user.getEmail());
        log.info("User payload before save: username={}, email={}, role={}", user.getUsername(), user.getEmail(), user.getRole());

        User savedUser = userRepository.save(user);

        log.info("Save operation executed successfully.");
        log.info("Saved user details: id={}, username={}, email={}, role={}",
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole());

        return savedUser;
    }

    public Optional<User> authenticate(String email, String password) {
        log.info("Login request received for email={}", email);
        return userRepository.findByEmailAndPassword(email, password);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }
}
