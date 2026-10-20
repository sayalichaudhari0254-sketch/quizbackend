
package com.example.quizbackend;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.http.MediaType;

import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
public class RegisterController {

    private final JdbcTemplate jdbc;

    public RegisterController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping(
        value = "/api/register",
        consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public ResponseEntity<Map<String, String>> register(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        if (password.length() < 6) {
            return ResponseEntity.badRequest()
                .body(Map.of(
                    "message",
                    "Password must be at least 6 characters."
                ));
        }

        try {
            jdbc.update(
                "INSERT INTO students (name, email, password) VALUES (?, ?, ?)",
                name, email, password
            );

            return ResponseEntity.ok(
                Map.of("message", "Registration successful!")
            );

        } catch (DuplicateKeyException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Email is already registered."));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("message", "Registration failed. Check database connection and students table."));
        }
    }
}
