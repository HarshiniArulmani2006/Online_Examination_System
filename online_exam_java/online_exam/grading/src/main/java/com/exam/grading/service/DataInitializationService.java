package com.exam.grading.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import com.exam.grading.entity.Question;
import com.exam.grading.entity.User;

@Service
public class DataInitializationService implements CommandLineRunner {

    private final UserService userService;
    private final QuestionService questionService;
    private final ExamService examService;

    public DataInitializationService(UserService userService, QuestionService questionService, ExamService examService) {
        this.userService = userService;
        this.questionService = questionService;
        this.examService = examService;
    }

    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }

    private void initializeData() {
        if (userService.getAllUsers().isEmpty()) {
            // Create users
            createUserIfNotExists("admin", "admin@exam.com", "admin123", "System Administrator", User.Role.ADMIN);
            User faculty = createUserIfNotExists("faculty1", "faculty@exam.com", "faculty123", "Dr. John Smith", User.Role.FACULTY);
            createUserIfNotExists("student1", "student@exam.com", "student123", "Alice Johnson", User.Role.STUDENT);

            // Create sample questions
            Question q1 = createSampleQuestion1(faculty);
            Question q2 = createSampleQuestion2(faculty);
            Question q3 = createSampleQuestion3(faculty);
            Question q4 = createSampleQuestion4(faculty);

            // Create sample exam
            createSampleExam(faculty, Arrays.asList(q1, q2, q3, q4));
        }
    }

    private User createUserIfNotExists(String username, String email, String password, String fullName, User.Role role) {
        if (!userService.usernameExists(username)) {
            return userService.createUser(username, email, password, fullName, role);
        }
        return userService.findByUsername(username).orElse(null);
    }

    private Question createSampleQuestion1(User creator) {
        return questionService.createQuestion(
                "What is the capital of France?",
                Question.QuestionType.MULTIPLE_CHOICE,
                Arrays.asList("London", "Berlin", "Paris", "Madrid"),
                "Paris",
                2,
                "Geography",
                "EASY",
                creator
        );
    }

    private Question createSampleQuestion2(User creator) {
        return questionService.createQuestion(
                "Which programming language is known for 'Write Once, Run Anywhere'?",
                Question.QuestionType.MULTIPLE_CHOICE,
                Arrays.asList("Python", "Java", "C++", "JavaScript"),
                "Java",
                3,
                "Computer Science",
                "MEDIUM",
                creator
        );
    }

    private Question createSampleQuestion3(User creator) {
        return questionService.createQuestion(
                "Is the Earth round?",
                Question.QuestionType.TRUE_FALSE,
                Arrays.asList("True", "False"),
                "True",
                1,
                "Science",
                "EASY",
                creator
        );
    }

    private Question createSampleQuestion4(User creator) {
        return questionService.createQuestion(
                "What is the time complexity of binary search?",
                Question.QuestionType.MULTIPLE_CHOICE,
                Arrays.asList("O(n)", "O(log n)", "O(n²)", "O(1)"),
                "O(log n)",
                4,
                "Computer Science",
                "HARD",
                creator
        );
    }

    private void createSampleExam(User creator, List<Question> questions) {
        if (examService.getAllExams().isEmpty()) {
            examService.createExam(
                    "Sample Programming Quiz",
                    "A comprehensive quiz covering basic programming and computer science concepts",
                    30, // 30 minutes
                    LocalDateTime.now().minusHours(1), // Started 1 hour ago
                    LocalDateTime.now().plusHours(23), // Ends in 23 hours
                    questions,
                    creator
            );
        }
    }
}