package com.exam.grading.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.exam.grading.entity.ExamAttempt;

@Repository
public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    List<ExamAttempt> findByUserId(Long userId);
    List<ExamAttempt> findByExamId(Long examId);
    Optional<ExamAttempt> findByUserIdAndExamId(Long userId, Long examId);
    
    @Query("SELECT ea FROM ExamAttempt ea WHERE ea.user.id = ?1 AND ea.status = 'IN_PROGRESS'")
    List<ExamAttempt> findActiveAttemptsByUserId(Long userId);
    
    @Query("SELECT COUNT(ea) FROM ExamAttempt ea WHERE ea.exam.id = ?1")
    Long countAttemptsByExamId(Long examId);
}