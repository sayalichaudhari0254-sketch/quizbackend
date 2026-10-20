package com.example.quizbackend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class LoginController {

    private final JdbcTemplate jdbc;

    public LoginController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/api/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody Map<String, String> data) {

        String email = data.get("email");
        String password = data.get("password");

        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM students WHERE email = ? AND password = ?",
            Integer.class, email, password
        );

        if (count != null && count > 0) {
            return ResponseEntity.ok(
                Map.of("message", "Login successful!")
            );
        }

        return ResponseEntity.status(401).body(
            Map.of("message", "Invalid email or password!")
        );
    }
}
