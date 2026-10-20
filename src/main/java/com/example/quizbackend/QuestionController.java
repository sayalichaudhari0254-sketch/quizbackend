
package com.example.quizbackend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/admin/questions")
public class QuestionController {

    private final JdbcTemplate jdbc;

    public QuestionController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // View all questions
    @GetMapping
    public List<Map<String, Object>> getQuestions() {
        return jdbc.queryForList(
            "SELECT id, question_text, option_a, option_b, " +
            "option_c, option_d, correct_answer FROM questions ORDER BY id DESC"
        );
    }

    // Add question
    @PostMapping
    public ResponseEntity<Map<String, String>> addQuestion(
            @RequestBody Map<String, String> data) {

        String question = data.get("question_text");
        String a = data.get("option_a");
        String b = data.get("option_b");
        String c = data.get("option_c");
        String d = data.get("option_d");
        String answer = data.get("correct_answer");

        if (question == null || question.isBlank()
                || a == null || a.isBlank()
                || b == null || b.isBlank()
                || c == null || c.isBlank()
                || d == null || d.isBlank()
                || answer == null
                || !answer.matches("[ABCD]")) {
            return ResponseEntity.badRequest()
                .body(Map.of("message",
                    "Enter question, all options and correct answer A/B/C/D."));
        }

        jdbc.update(
            "INSERT INTO questions " +
            "(question_text, option_a, option_b, option_c, option_d, correct_answer) " +
            "VALUES (?, ?, ?, ?, ?, ?)",
            question, a, b, c, d, answer
        );

        return ResponseEntity.ok(
            Map.of("message", "Question added successfully!")
        );
    }

    // Edit question
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateQuestion(
            @PathVariable int id,
            @RequestBody Map<String, String> data) {

        String question = data.get("question_text");
        String a = data.get("option_a");
        String b = data.get("option_b");
        String c = data.get("option_c");
        String d = data.get("option_d");
        String answer = data.get("correct_answer");

        if (question == null || question.isBlank()
                || a == null || a.isBlank()
                || b == null || b.isBlank()
                || c == null || c.isBlank()
                || d == null || d.isBlank()
                || answer == null
                || !answer.matches("[ABCD]")) {
            return ResponseEntity.badRequest()
                .body(Map.of("message",
                    "Enter question, all options and correct answer A/B/C/D."));
        }

        int updated = jdbc.update(
            "UPDATE questions SET question_text=?, option_a=?, option_b=?, " +
            "option_c=?, option_d=?, correct_answer=? WHERE id=?",
            question, a, b, c, d, answer, id
        );

        if (updated == 0) {
            return ResponseEntity.notFound()
                .build();
        }

        return ResponseEntity.ok(
            Map.of("message", "Question updated successfully!")
        );
    }

    // Delete question
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteQuestion(
            @PathVariable int id) {

        int deleted = jdbc.update(
            "DELETE FROM questions WHERE id = ?", id
        );

        if (deleted == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
            Map.of("message", "Question deleted successfully!")
        );
    }
}
