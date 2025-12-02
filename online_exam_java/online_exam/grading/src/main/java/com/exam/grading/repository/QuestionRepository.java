package com.exam.grading.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.exam.grading.entity.Question;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySubject(String subject);
    List<Question> findByQuestionType(Question.QuestionType questionType);
    List<Question> findByDifficulty(String difficulty);
    List<Question> findByCreatedById(Long createdById);
}