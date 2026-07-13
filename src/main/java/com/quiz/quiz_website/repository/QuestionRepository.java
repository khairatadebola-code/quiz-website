package com.quiz.quiz_website.repository;

import com.quiz.quiz_website.entity.Question;
import com.quiz.quiz_website.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuestionTextContainingIgnoreCase(String keyword);
    List<Question> findByCreatedBy(User createdBy);
    List<Question> findByCreatedByAndQuestionTextContainingIgnoreCase(User createdBy, String keyword);
    long countByCreatedBy(User createdBy);
}