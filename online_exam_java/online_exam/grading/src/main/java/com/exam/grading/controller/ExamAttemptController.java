package com.exam.grading.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.exam.grading.entity.ExamAttempt;
import com.exam.grading.entity.StudentAnswer;
import com.exam.grading.security.UserPrincipal;
import com.exam.grading.service.ExamAttemptService;
import com.exam.grading.repository.StudentAnswerRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/attempts")
@CrossOrigin(origins = "*")
public class ExamAttemptController {

    private final ExamAttemptService examAttemptService;
    private final StudentAnswerRepository studentAnswerRepository;

    public ExamAttemptController(ExamAttemptService examAttemptService,
                               StudentAnswerRepository studentAnswerRepository) {
        this.examAttemptService = examAttemptService;
        this.studentAnswerRepository = studentAnswerRepository;
    }

    @GetMapping("/my-attempts")
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<List<ExamAttempt>> getMyAttempts(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(examAttemptService.getUserAttempts(userPrincipal.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<ExamAttempt> getAttemptById(@PathVariable Long id,
                                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            ExamAttempt attempt = examAttemptService.getAttemptById(id);
            
            // Check if user owns this attempt or is faculty/admin
            if (!attempt.getUser().getId().equals(userPrincipal.getId()) && 
                !userPrincipal.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_FACULTY") || 
                                    auth.getAuthority().equals("ROLE_ADMIN"))) {
                return ResponseEntity.status(403).build();
            }
            
            return ResponseEntity.ok(attempt);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/answers")
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<List<StudentAnswer>> getAttemptAnswers(@PathVariable Long id,
                                                               @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            ExamAttempt attempt = examAttemptService.getAttemptById(id);
            
            // Check if user owns this attempt or is faculty/admin
            if (!attempt.getUser().getId().equals(userPrincipal.getId()) && 
                !userPrincipal.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_FACULTY") || 
                                    auth.getAuthority().equals("ROLE_ADMIN"))) {
                return ResponseEntity.status(403).build();
            }
            
            return ResponseEntity.ok(studentAnswerRepository.findByExamAttemptId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/submit-answer")
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<ExamAttempt> submitAnswer(@PathVariable Long id,
                                                   @Valid @RequestBody AnswerRequest answerRequest,
                                                   @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            ExamAttempt attempt = examAttemptService.getAttemptById(id);
            
            // Check if user owns this attempt
            if (!attempt.getUser().getId().equals(userPrincipal.getId())) {
                return ResponseEntity.status(403).build();
            }
            
            // Check if attempt is still in progress
            if (!"IN_PROGRESS".equals(attempt.getStatus())) {
                return ResponseEntity.badRequest().build();
            }
            
            ExamAttempt updatedAttempt = examAttemptService.submitAnswer(
                    id, answerRequest.getQuestionId(), answerRequest.getSelectedAnswer());
            
            return ResponseEntity.ok(updatedAttempt);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<ExamAttempt> submitExam(@PathVariable Long id,
                                                 @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            ExamAttempt attempt = examAttemptService.getAttemptById(id);
            
            // Check if user owns this attempt
            if (!attempt.getUser().getId().equals(userPrincipal.getId())) {
                return ResponseEntity.status(403).build();
            }
            
            // Check if attempt is still in progress
            if (!"IN_PROGRESS".equals(attempt.getStatus())) {
                return ResponseEntity.badRequest().build();
            }
            
            ExamAttempt submittedAttempt = examAttemptService.submitExam(id);
            return ResponseEntity.ok(submittedAttempt);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Request DTO
    public static class AnswerRequest {
        private Long questionId;
        private String selectedAnswer;

        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        public String getSelectedAnswer() { return selectedAnswer; }
        public void setSelectedAnswer(String selectedAnswer) { this.selectedAnswer = selectedAnswer; }
    }
}