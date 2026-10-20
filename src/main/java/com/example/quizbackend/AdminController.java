
package com.example.quizbackend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCrypt;

@RestController
@CrossOrigin(origins = "*")
public class AdminController {

    private final JdbcTemplate jdbc;

    public AdminController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Admin Login
    @PostMapping("/api/admin/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody Map<String, String> data) {

        String username = data.get("username");
        String password = data.get("password");

        var admins = jdbc.queryForList(
            "SELECT password_hash FROM admins WHERE username = ?",
            username
        );

        if (admins.isEmpty()) {
            return ResponseEntity.status(401)
                .body(Map.of(
                    "message", "Invalid username or password"
                ));
        }

        String hash = (String) admins.get(0).get("password_hash");

        if (hash != null && BCrypt.checkpw(password, hash)) {
            return ResponseEntity.ok(
                Map.of("message", "Admin login successful!")
            );
        }

        return ResponseEntity.status(401)
            .body(Map.of(
                "message", "Invalid username or password"
            ));
    }

    // View All Student Results
    
@GetMapping("/api/admin/results")
public List<Map<String, Object>> getAllResults() {

    return jdbc.queryForList(
        "SELECT s.name AS name, s.email AS email, " +
        "r.score AS score, r.percentage AS percentage " +
        "FROM results r " +
        "JOIN students s ON r.student_id = s.id " +
        "WHERE r.id = (" +
        "    SELECT MAX(r2.id) " +
        "    FROM results r2 " +
        "    WHERE r2.student_id = r.student_id" +
        ") " +
        "ORDER BY r.id DESC"
    );
}

        
    }

