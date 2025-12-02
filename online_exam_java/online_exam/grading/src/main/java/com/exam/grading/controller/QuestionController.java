package com.exam.grading.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.exam.grading.entity.Question;
import com.exam.grading.entity.User;
import com.exam.grading.security.UserPrincipal;
import com.exam.grading.service.QuestionService;
import com.exam.grading.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*")
public class QuestionController {

    private final QuestionService questionService;
    private final UserService userService;

    public QuestionController(QuestionService questionService, UserService userService) {
        this.questionService = questionService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        return ResponseEntity.ok(questionService.getAllQuestions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/subject/{subject}")
    public ResponseEntity<List<Question>> getQuestionsBySubject(@PathVariable String subject) {
        return ResponseEntity.ok(questionService.getQuestionsBySubject(subject));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Question>> getQuestionsByType(@PathVariable String type) {
        try {
            Question.QuestionType questionType = Question.QuestionType.valueOf(type.toUpperCase());
            return ResponseEntity.ok(questionService.getQuestionsByType(questionType));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<Question>> getQuestionsByDifficulty(@PathVariable String difficulty) {
        return ResponseEntity.ok(questionService.getQuestionsByDifficulty(difficulty));
    }

    @PostMapping
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<Question> createQuestion(@Valid @RequestBody QuestionRequest questionRequest,
                                                  @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            User creator = userService.findById(userPrincipal.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Question.QuestionType questionType = Question.QuestionType.valueOf(questionRequest.getQuestionType().toUpperCase());

            Question question = questionService.createQuestion(
                    questionRequest.getQuestionText(),
                    questionType,
                    questionRequest.getOptions(),
                    questionRequest.getCorrectAnswer(),
                    questionRequest.getPoints(),
                    questionRequest.getSubject(),
                    questionRequest.getDifficulty(),
                    creator
            );

            return ResponseEntity.ok(question);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest questionRequest) {
        try {
            Question questionDetails = new Question();
            questionDetails.setQuestionText(questionRequest.getQuestionText());
            questionDetails.setQuestionType(Question.QuestionType.valueOf(questionRequest.getQuestionType().toUpperCase()));
            questionDetails.setOptions(questionRequest.getOptions());
            questionDetails.setCorrectAnswer(questionRequest.getCorrectAnswer());
            questionDetails.setPoints(questionRequest.getPoints());
            questionDetails.setSubject(questionRequest.getSubject());
            questionDetails.setDifficulty(questionRequest.getDifficulty());

            Question updatedQuestion = questionService.updateQuestion(id, questionDetails);
            return ResponseEntity.ok(updatedQuestion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteQuestion(@PathVariable Long id) {
        try {
            questionService.deleteQuestion(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Request DTO
    public static class QuestionRequest {
        private String questionText;
        private String questionType = "MULTIPLE_CHOICE";
        private List<String> options;
        private String correctAnswer;
        private int points = 1;
        private String subject;
        private String difficulty = "MEDIUM";

        public String getQuestionText() { return questionText; }
        public void setQuestionText(String questionText) { this.questionText = questionText; }
        public String getQuestionType() { return questionType; }
        public void setQuestionType(String questionType) { this.questionType = questionType; }
        public List<String> getOptions() { return options; }
        public void setOptions(List<String> options) { this.options = options; }
        public String getCorrectAnswer() { return correctAnswer; }
        public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
        public int getPoints() { return points; }
        public void setPoints(int points) { this.points = points; }
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        public String getDifficulty() { return difficulty; }
        public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    }
}