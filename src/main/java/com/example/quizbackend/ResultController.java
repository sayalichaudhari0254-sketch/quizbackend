
package com.example.quizbackend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ResultController {

    private final JdbcTemplate jdbc;

    public ResultController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // SAVE QUIZ RESULT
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
            e.printStackTrace();

            return ResponseEntity.internalServerError().body(
                Map.of("message", "Failed to save quiz result.")
            );
        }
    }

    // GET STUDENT QUIZ RESULTS
    @GetMapping("/api/results/{email}")
    public ResponseEntity<List<Map<String, Object>>> getResults(
            @PathVariable String email) {

        try {
            List<Map<String, Object>> results = jdbc.queryForList(
                "SELECT r.total_questions, r.score, r.percentage " +
                "FROM results r " +
                "JOIN students s ON r.student_id = s.id " +
                "WHERE s.email = ? " +
                "ORDER BY r.id DESC",
                email
            );

            return ResponseEntity.ok(results);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(List.of());
        }
    }
}
