
package com.example.quizbackend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class ResultController {

    private final JdbcTemplate jdbc;

    public ResultController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Save Student Quiz Result
    @PostMapping("/api/results")
    public ResponseEntity<Map<String, String>> saveResult(
            @RequestBody Map<String, Object> data) {

        try {
            String email = (String) data.get("email");

            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body(
                    Map.of("message", "Student email is required")
                );
            }

            int totalQuestions =
                ((Number) data.get("totalQuestions")).intValue();

            int score =
                ((Number) data.get("score")).intValue();

            double percentage =
                ((Number) data.get("percentage")).doubleValue();

            List<Integer> studentIds = jdbc.queryForList(
                "SELECT id FROM students WHERE email = ?",
                Integer.class,
                email
            );

            if (studentIds.isEmpty()) {
                return ResponseEntity.badRequest().body(
                    Map.of("message", "Student not found")
                );
            }

            int studentId = studentIds.get(0);

            jdbc.update(
                "INSERT INTO results " +
                "(student_id, total_questions, score, percentage) " +
                "VALUES (?, ?, ?, ?)",
                studentId, totalQuestions, score, percentage
            );

            return ResponseEntity.ok(
                Map.of("message", "Score saved successfully!")
            );

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.internalServerError().body(
                Map.of("message", "Score save failed: " + e.getMessage())
            );
        }
    }

    // Get Student Score History
    @GetMapping("/api/results/{email}")
    public ResponseEntity<?> getScoreHistory(
            @PathVariable String email) {

        try {
            var results = jdbc.queryForList(
                "SELECT total_questions, score, percentage " +
                "FROM results " +
                "WHERE student_id = " +
                "(SELECT id FROM students WHERE email = ?) " +
                "ORDER BY id DESC",
                email
            );

            return ResponseEntity.ok(results);

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.internalServerError().body(
                Map.of("message", "Unable to fetch score history")
            );
        }
    }
}
