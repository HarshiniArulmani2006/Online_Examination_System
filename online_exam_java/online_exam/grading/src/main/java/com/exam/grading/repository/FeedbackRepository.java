package com.exam.grading.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.exam.grading.entity.Feedback;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByExamId(Long examId);
    List<Feedback> findByUserId(Long userId);
    
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.exam.id = ?1")
    Double getAverageRatingByExamId(Long examId);
}