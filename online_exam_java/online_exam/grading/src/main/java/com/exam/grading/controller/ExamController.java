package com.exam.grading.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.exam.grading.entity.Exam;
import com.exam.grading.entity.ExamAttempt;
import com.exam.grading.entity.Question;
import com.exam.grading.entity.User;
import com.exam.grading.security.UserPrincipal;
import com.exam.grading.service.ExamAttemptService;
import com.exam.grading.service.ExamService;
import com.exam.grading.service.QuestionService;
import com.exam.grading.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/exams")
@CrossOrigin(origins = "*")
public class ExamController {

    private final ExamService examService;
    private final ExamAttemptService examAttemptService;
    private final QuestionService questionService;
    private final UserService userService;

    public ExamController(ExamService examService, ExamAttemptService examAttemptService,
                         QuestionService questionService, UserService userService) {
        this.examService = examService;
        this.examAttemptService = examAttemptService;
        this.questionService = questionService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<Exam>> getAllExams() {
        return ResponseEntity.ok(examService.getAllExams());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Exam>> getActiveExams() {
        return ResponseEntity.ok(examService.getCurrentExams());
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<Exam>> getUpcomingExams() {
        return ResponseEntity.ok(examService.getUpcomingExams());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Exam> getExamById(@PathVariable Long id) {
        return examService.getExamById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<Exam> createExam(@Valid @RequestBody ExamRequest examRequest,
                                          @AuthenticationPrincipal UserPrincipal userPrincipal) {
        User creator = userService.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Question> questions = examRequest.getQuestionIds().stream()
                .map(id -> questionService.getQuestionById(id)
                        .orElseThrow(() -> new RuntimeException("Question not found: " + id)))
                .toList();

        Exam exam = examService.createExam(
                examRequest.getTitle(),
                examRequest.getDescription(),
                examRequest.getDurationMinutes(),
                examRequest.getStartTime(),
                examRequest.getEndTime(),
                questions,
                creator
        );

        return ResponseEntity.ok(exam);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<Exam> updateExam(@PathVariable Long id, @Valid @RequestBody ExamRequest examRequest) {
        try {
            Exam examDetails = new Exam();
            examDetails.setTitle(examRequest.getTitle());
            examDetails.setDescription(examRequest.getDescription());
            examDetails.setDurationMinutes(examRequest.getDurationMinutes());
            examDetails.setStartTime(examRequest.getStartTime());
            examDetails.setEndTime(examRequest.getEndTime());
            examDetails.setActive(examRequest.isActive());

            if (examRequest.getQuestionIds() != null) {
                List<Question> questions = examRequest.getQuestionIds().stream()
                        .map(qId -> questionService.getQuestionById(qId)
                                .orElseThrow(() -> new RuntimeException("Question not found: " + qId)))
                        .toList();
                examDetails.setQuestions(questions);
            }

            Exam updatedExam = examService.updateExam(id, examDetails);
            return ResponseEntity.ok(updatedExam);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteExam(@PathVariable Long id) {
        try {
            examService.deleteExam(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('STUDENT') or hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<ExamAttempt> startExam(@PathVariable Long id,
                                               @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            User user = userService.findById(userPrincipal.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Exam exam = examService.getExamById(id)
                    .orElseThrow(() -> new RuntimeException("Exam not found"));

            if (!examService.isExamActive(id)) {
                return ResponseEntity.badRequest().build();
            }

            ExamAttempt attempt = examAttemptService.startExam(user, exam);
            return ResponseEntity.ok(attempt);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/attempts")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<List<ExamAttempt>> getExamAttempts(@PathVariable Long id) {
        return ResponseEntity.ok(examAttemptService.getExamAttempts(id));
    }

    // Request DTO
    public static class ExamRequest {
        private String title;
        private String description;
        private Integer durationMinutes;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private boolean active = true;
        private List<Long> questionIds;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public List<Long> getQuestionIds() { return questionIds; }
        public void setQuestionIds(List<Long> questionIds) { this.questionIds = questionIds; }
    }
}