package com.exam.grading.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exam.grading.entity.Exam;
import com.exam.grading.entity.Question;
import com.exam.grading.entity.User;
import com.exam.grading.repository.ExamRepository;

@Service
@Transactional
public class ExamService {
    
    private final ExamRepository examRepository;

    public ExamService(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    public Exam createExam(String title, String description, Integer durationMinutes, 
                          LocalDateTime startTime, LocalDateTime endTime, 
                          List<Question> questions, User createdBy) {
        Exam exam = new Exam();
        exam.setTitle(title);
        exam.setDescription(description);
        exam.setDurationMinutes(durationMinutes);
        exam.setStartTime(startTime);
        exam.setEndTime(endTime);
        exam.setQuestions(questions);
        exam.setCreatedBy(createdBy);
        
        // Calculate total marks
        int totalMarks = questions.stream().mapToInt(Question::getPoints).sum();
        exam.setTotalMarks(totalMarks);
        
        return examRepository.save(exam);
    }

    public Exam saveExam(Exam exam) {
        return examRepository.save(exam);
    }

    public List<Exam> getActiveExams() {
        return examRepository.findByIsActiveTrue();
    }

    public List<Exam> getCurrentExams() {
        return examRepository.findActiveExamsAtTime(LocalDateTime.now());
    }

    public List<Exam> getUpcomingExams() {
        return examRepository.findUpcomingExams(LocalDateTime.now());
    }

    public List<Exam> getExamsByCreator(Long creatorId) {
        return examRepository.findByCreatedById(creatorId);
    }

    public Optional<Exam> getExamById(Long id) {
        return examRepository.findById(id);
    }

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Exam updateExam(Long id, Exam examDetails) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        exam.setTitle(examDetails.getTitle());
        exam.setDescription(examDetails.getDescription());
        exam.setDurationMinutes(examDetails.getDurationMinutes());
        exam.setStartTime(examDetails.getStartTime());
        exam.setEndTime(examDetails.getEndTime());
        exam.setActive(examDetails.isActive());
        
        if (examDetails.getQuestions() != null) {
            exam.setQuestions(examDetails.getQuestions());
            int totalMarks = examDetails.getQuestions().stream().mapToInt(Question::getPoints).sum();
            exam.setTotalMarks(totalMarks);
        }
        
        return examRepository.save(exam);
    }

    public void deleteExam(Long id) {
        if (!examRepository.existsById(id)) {
            throw new RuntimeException("Exam not found");
        }
        examRepository.deleteById(id);
    }

    public boolean isExamActive(Long examId) {
        Optional<Exam> exam = examRepository.findById(examId);
        if (exam.isPresent()) {
            Exam e = exam.get();
            LocalDateTime now = LocalDateTime.now();
            return e.isActive() && now.isAfter(e.getStartTime()) && now.isBefore(e.getEndTime());
        }
        return false;
    }
}
