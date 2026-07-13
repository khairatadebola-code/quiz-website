package com.quiz.quiz_website.service;

import com.quiz.quiz_website.entity.Question;
import com.quiz.quiz_website.entity.User;
import com.quiz.quiz_website.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getByCreatedBy(User user) {
        return questionRepository.findByCreatedBy(user);
    }

    public List<Question> searchByCreatedBy(User user, String keyword) {
        return questionRepository.findByCreatedByAndQuestionTextContainingIgnoreCase(user, keyword);
    }

    public Optional<Question> getById(Long id) {
        return questionRepository.findById(id);
    }

    public List<Question> searchQuestions(String keyword) {
        return questionRepository.findByQuestionTextContainingIgnoreCase(keyword);
    }

    public Question save(Question question) {
        return questionRepository.save(question);
    }

    public List<Question> saveAll(List<Question> questions) {
        List<Question> saved = new ArrayList<>();
        for (Question q : questions) {
            try {
                saved.add(questionRepository.save(q));
            } catch (Exception e) {
                System.err.println("Skipped: " + q.getQuestionText());
                System.err.println("Reason:  " + e.getMessage());
            }
        }
        System.out.println("Saved " + saved.size() + " of " + questions.size() + " questions.");
        return saved;
    }

    public void delete(Long id) {
        questionRepository.deleteById(id);
    }

    public long countAll() {
        return questionRepository.count();
    }

    public long countByCreatedBy(User user) {
        return questionRepository.countByCreatedBy(user);
    }
}