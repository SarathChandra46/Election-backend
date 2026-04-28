package com.springbootsql.controller;

import com.springbootsql.model.Voter;
import com.springbootsql.repository.VoterRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/voters")
@CrossOrigin(origins = "http://localhost:5173")
public class VoterController {

    private final VoterRepository voterRepository;

    public VoterController(VoterRepository voterRepository) {
        this.voterRepository = voterRepository;
    }

    @GetMapping
    public List<Voter> getAllVoters() {
        return voterRepository.findAll();
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Voter voter) {
        if (voter.getName() == null || voter.getName().isBlank()
                || voter.getEmail() == null || voter.getEmail().isBlank()
                || voter.getPassword() == null || voter.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "name, email, and password are required."
            ));
        }

        if (voterRepository.existsByEmail(voter.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "message", "Email already registered."
            ));
        }

        Voter savedVoter = voterRepository.save(voter);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Registration successful. Please sign in.",
                "data", toSafeVoter(savedVoter)
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Voter loginRequest) {
        if (loginRequest.getEmail() == null || loginRequest.getEmail().isBlank()
                || loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "email and password are required."
            ));
        }

        Optional<Voter> existingVoter = voterRepository.findByEmail(loginRequest.getEmail());
        if (existingVoter.isEmpty() || !existingVoter.get().getPassword().equals(loginRequest.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "success", false,
                    "message", "Invalid email or password."
            ));
        }

        Voter voter = existingVoter.get();
        Map<String, Object> authData = new HashMap<>();
        authData.put("token", "mock-jwt-token-" + voter.getId());
        authData.put("user", toSafeVoter(voter));

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Login successful.",
                "data", authData
        ));
    }

    private Map<String, Object> toSafeVoter(Voter voter) {
        Map<String, Object> safeVoter = new HashMap<>();
        safeVoter.put("id", voter.getId());
        safeVoter.put("uid", voter.getId());
        safeVoter.put("name", voter.getName());
        safeVoter.put("username", voter.getName());
        safeVoter.put("email", voter.getEmail());
        safeVoter.put("role", "voter");
        return safeVoter;
    }
}
