package com.quiz.quiz_website.service;

import com.quiz.quiz_website.entity.Quiz;
import com.quiz.quiz_website.entity.User;
import com.quiz.quiz_website.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;

    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    public List<Quiz> getByCreatedBy(User user) {
        return quizRepository.findByCreatedBy(user);
    }

    public Optional<Quiz> getById(Long id) {
        return quizRepository.findById(id);
    }

    public Quiz save(Quiz quiz) {
        return quizRepository.save(quiz);
    }

    public void delete(Long id) {
        quizRepository.deleteById(id);
    }

    public long countByCreatedBy(User user) {
        return quizRepository.countByCreatedBy(user);
    }
}