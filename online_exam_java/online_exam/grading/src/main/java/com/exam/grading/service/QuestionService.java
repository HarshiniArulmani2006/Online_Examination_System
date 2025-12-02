package com.exam.grading.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exam.grading.entity.Question;
import com.exam.grading.entity.User;
import com.exam.grading.repository.QuestionRepository;

@Service
@Transactional
public class QuestionService {
    
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Question createQuestion(String questionText, Question.QuestionType questionType, 
                                  List<String> options, String correctAnswer, 
                                  int points, String subject, String difficulty, User createdBy) {
        Question question = new Question();
        question.setQuestionText(questionText);
        question.setQuestionType(questionType);
        question.setOptions(options);
        question.setCorrectAnswer(correctAnswer);
        question.setPoints(points);
        question.setSubject(subject);
        question.setDifficulty(difficulty);
        question.setCreatedBy(createdBy);
        
        return questionRepository.save(question);
    }

    public Question saveQuestion(Question question) {
        return questionRepository.save(question);
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsBySubject(String subject) {
        return questionRepository.findBySubject(subject);
    }

    public List<Question> getQuestionsByType(Question.QuestionType questionType) {
        return questionRepository.findByQuestionType(questionType);
    }

    public List<Question> getQuestionsByDifficulty(String difficulty) {
        return questionRepository.findByDifficulty(difficulty);
    }

    public List<Question> getQuestionsByCreator(Long creatorId) {
        return questionRepository.findByCreatedById(creatorId);
    }

    public Optional<Question> getQuestionById(Long id) {
        return questionRepository.findById(id);
    }

    public Question updateQuestion(Long id, Question questionDetails) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        
        question.setQuestionText(questionDetails.getQuestionText());
        question.setQuestionType(questionDetails.getQuestionType());
        question.setOptions(questionDetails.getOptions());
        question.setCorrectAnswer(questionDetails.getCorrectAnswer());
        question.setPoints(questionDetails.getPoints());
        question.setSubject(questionDetails.getSubject());
        question.setDifficulty(questionDetails.getDifficulty());
        
        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new RuntimeException("Question not found");
        }
        questionRepository.deleteById(id);
    }
}