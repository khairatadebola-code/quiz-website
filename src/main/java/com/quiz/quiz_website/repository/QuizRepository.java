package com.quiz.quiz_website.repository;

import com.quiz.quiz_website.entity.Quiz;
import com.quiz.quiz_website.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByCreatedBy(User createdBy);
    long countByCreatedBy(User createdBy);
}