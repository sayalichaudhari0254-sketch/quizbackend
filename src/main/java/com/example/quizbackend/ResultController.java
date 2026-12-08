
package com.example.quizbackend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ResultController {

    private final JdbcTemplate jdbc;

    public ResultController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/api/results")
    public ResponseEntity<Map<String, String>> saveResult(
            @RequestBody Map<String, Object> data) {

        try {
            String email = data.get("email").toString();

            int totalQuestions = Integer.parseInt(
                data.get("total_questions").toString()
            );

            int score = Integer.parseInt(
                data.get("score").toString()
            );

            double percentage = Double.parseDouble(
                data.get("percentage").toString()
            );

            int rows = jdbc.update(
                "INSERT INTO results (student_id, total_questions, score, percentage) " +
                "SELECT id, ?, ?, ? FROM students WHERE email = ?",
                totalQuestions, score, percentage, email
            );

            if (rows == 0) {
                return ResponseEntity.badRequest().body(
                    Map.of("message", "Student email not found.")
                );
            }

            return ResponseEntity.ok(
                Map.of("message", "Quiz result saved successfully!")
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                Map.of("message", "Failed to save quiz result.")
            );
        }
    }
}
