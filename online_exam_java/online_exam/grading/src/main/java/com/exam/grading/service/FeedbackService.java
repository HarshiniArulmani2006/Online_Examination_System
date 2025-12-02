package com.exam.grading.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exam.grading.entity.Exam;
import com.exam.grading.entity.Feedback;
import com.exam.grading.entity.User;
import com.exam.grading.repository.FeedbackRepository;

@Service
@Transactional
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    public Feedback submitFeedback(User user, Exam exam, Integer rating, String comments) {
        Feedback feedback = new Feedback();
        feedback.setUser(user);
        feedback.setExam(exam);
        feedback.setRating(rating);
        feedback.setComments(comments);
        
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getExamFeedbacks(Long examId) {
        return feedbackRepository.findByExamId(examId);
    }

    public List<Feedback> getUserFeedbacks(Long userId) {
        return feedbackRepository.findByUserId(userId);
    }

    public Double getAverageRating(Long examId) {
        return feedbackRepository.getAverageRatingByExamId(examId);
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }
}