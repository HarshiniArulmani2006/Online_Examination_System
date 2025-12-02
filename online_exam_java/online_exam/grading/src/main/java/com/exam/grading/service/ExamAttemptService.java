package com.exam.grading.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exam.grading.entity.Exam;
import com.exam.grading.entity.ExamAttempt;
import com.exam.grading.entity.Question;
import com.exam.grading.entity.StudentAnswer;
import com.exam.grading.entity.User;
import com.exam.grading.repository.ExamAttemptRepository;
import com.exam.grading.repository.StudentAnswerRepository;

@Service
@Transactional
public class ExamAttemptService {

    private final ExamAttemptRepository examAttemptRepository;
    private final StudentAnswerRepository studentAnswerRepository;

    public ExamAttemptService(ExamAttemptRepository examAttemptRepository,
                             StudentAnswerRepository studentAnswerRepository) {
        this.examAttemptRepository = examAttemptRepository;
        this.studentAnswerRepository = studentAnswerRepository;
    }

    public ExamAttempt startExam(User user, Exam exam) {
        // Check if user already has an active attempt
        Optional<ExamAttempt> existingAttempt = examAttemptRepository.findByUserIdAndExamId(user.getId(), exam.getId());
        if (existingAttempt.isPresent() && "IN_PROGRESS".equals(existingAttempt.get().getStatus())) {
            return existingAttempt.get();
        }

        ExamAttempt attempt = new ExamAttempt();
        attempt.setUser(user);
        attempt.setExam(exam);
        attempt.setTotalQuestions(exam.getQuestions().size());
        attempt.setEndTime(LocalDateTime.now().plusMinutes(exam.getDurationMinutes()));
        
        return examAttemptRepository.save(attempt);
    }

    public ExamAttempt submitAnswer(Long attemptId, Long questionId, String selectedAnswer) {
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Exam attempt not found"));

        // Find or create student answer
        StudentAnswer answer = studentAnswerRepository.findByExamAttemptId(attemptId)
                .stream()
                .filter(a -> a.getQuestion().getId().equals(questionId))
                .findFirst()
                .orElse(new StudentAnswer());

        if (answer.getId() == null) {
            answer.setExamAttempt(attempt);
            Question question = attempt.getExam().getQuestions().stream()
                    .filter(q -> q.getId().equals(questionId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Question not found"));
            answer.setQuestion(question);
        }

        answer.setSelectedAnswer(selectedAnswer);
        
        // Auto-grade the answer
        boolean isCorrect = selectedAnswer != null && 
                           selectedAnswer.equals(answer.getQuestion().getCorrectAnswer());
        answer.setCorrect(isCorrect);
        answer.setPointsEarned(isCorrect ? answer.getQuestion().getPoints() : 0);

        studentAnswerRepository.save(answer);
        return attempt;
    }

    public ExamAttempt submitExam(Long attemptId) {
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Exam attempt not found"));

        attempt.setStatus("COMPLETED");
        attempt.setSubmittedAt(LocalDateTime.now());

        // Calculate total score
        List<StudentAnswer> answers = studentAnswerRepository.findByExamAttemptId(attemptId);
        int totalScore = answers.stream().mapToInt(StudentAnswer::getPointsEarned).sum();
        attempt.setScore(totalScore);

        return examAttemptRepository.save(attempt);
    }

    public List<ExamAttempt> getUserAttempts(Long userId) {
        return examAttemptRepository.findByUserId(userId);
    }

    public List<ExamAttempt> getExamAttempts(Long examId) {
        return examAttemptRepository.findByExamId(examId);
    }

    public ExamAttempt getAttemptById(Long attemptId) {
        return examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Exam attempt not found"));
    }
}