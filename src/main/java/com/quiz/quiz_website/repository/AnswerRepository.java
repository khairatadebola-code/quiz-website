package com.quiz.quiz_website.repository;

import com.quiz.quiz_website.entity.Answer;
import com.quiz.quiz_website.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByQuizAttempt(QuizAttempt quizAttempt);
}