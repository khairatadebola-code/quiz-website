package com.quiz.quiz_website.repository;

import com.quiz.quiz_website.entity.QuizAttempt;
import com.quiz.quiz_website.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUserOrderByCompletedAtDesc(User user);
    List<QuizAttempt> findByUser(User user);

    @Query("SELECT qa FROM QuizAttempt qa WHERE qa.score = (" +
           "SELECT MAX(qa2.score) FROM QuizAttempt qa2 " +
           "WHERE qa2.user = qa.user AND qa2.quiz = qa.quiz) " +
           "ORDER BY qa.score DESC")
    List<QuizAttempt> findTopScores();

    @Query("SELECT COUNT(qa) FROM QuizAttempt qa WHERE qa.user = :user")
    long countByUser(User user);

    @Query("SELECT AVG(qa.percentage) FROM QuizAttempt qa WHERE qa.user = :user")
    Double findAverageScoreByUser(User user);
}