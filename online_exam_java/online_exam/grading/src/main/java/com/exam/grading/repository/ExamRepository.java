package com.exam.grading.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.exam.grading.entity.Exam;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByIsActiveTrue();
    List<Exam> findByCreatedById(Long createdById);
    
    @Query("SELECT e FROM Exam e WHERE e.isActive = true AND e.startTime <= ?1 AND e.endTime >= ?1")
    List<Exam> findActiveExamsAtTime(LocalDateTime currentTime);
    
    @Query("SELECT e FROM Exam e WHERE e.isActive = true AND e.startTime > ?1")
    List<Exam> findUpcomingExams(LocalDateTime currentTime);
}