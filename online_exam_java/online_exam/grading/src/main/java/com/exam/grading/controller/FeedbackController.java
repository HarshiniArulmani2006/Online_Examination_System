package com.exam.grading.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.exam.grading.entity.Exam;
import com.exam.grading.entity.Feedback;
import com.exam.grading.entity.User;
import com.exam.grading.security.UserPrincipal;
import com.exam.grading.service.ExamService;
import com.exam.grading.service.FeedbackService;
import com.exam.grading.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final UserService userService;
    private final ExamService examService;

    public FeedbackController(FeedbackService feedbackService, UserService userService, ExamService examService) {
        this.feedbackService = feedbackService;
        this.userService = userService;
        this.examService = examService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<Feedback> submitFeedback(@Valid @RequestBody FeedbackRequest feedbackRequest,
                                                  @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            User user = userService.findById(userPrincipal.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Exam exam = examService.getExamById(feedbackRequest.getExamId())
                    .orElseThrow(() -> new RuntimeException("Exam not found"));

            Feedback feedback = feedbackService.submitFeedback(
                    user, exam, feedbackRequest.getRating(), feedbackRequest.getComments());

            return ResponseEntity.ok(feedback);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/exam/{examId}")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<List<Feedback>> getExamFeedbacks(@PathVariable Long examId) {
        return ResponseEntity.ok(feedbackService.getExamFeedbacks(examId));
    }

    @GetMapping("/exam/{examId}/rating")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<Double> getExamAverageRating(@PathVariable Long examId) {
        Double averageRating = feedbackService.getAverageRating(examId);
        return ResponseEntity.ok(averageRating != null ? averageRating : 0.0);
    }

    @GetMapping("/my-feedback")
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<List<Feedback>> getMyFeedbacks(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(feedbackService.getUserFeedbacks(userPrincipal.getId()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        return ResponseEntity.ok(feedbackService.getAllFeedbacks());
    }

    // Request DTO
    public static class FeedbackRequest {
        private Long examId;
        
        @Min(1)
        @Max(5)
        private Integer rating;
        
        private String comments;

        public Long getExamId() { return examId; }
        public void setExamId(Long examId) { this.examId = examId; }
        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getComments() { return comments; }
        public void setComments(String comments) { this.comments = comments; }
    }
}