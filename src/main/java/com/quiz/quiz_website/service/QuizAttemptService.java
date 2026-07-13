package com.quiz.quiz_website.service;

import com.quiz.quiz_website.dto.AnswerDTO;
import com.quiz.quiz_website.dto.QuizSubmissionDTO;
import com.quiz.quiz_website.entity.*;
import com.quiz.quiz_website.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QuizAttemptService {

    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    @Transactional
    public QuizAttempt submitQuiz(QuizSubmissionDTO dto, User user) {
        Quiz quiz = quizRepository.findById(dto.getQuizId())
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        int correct = 0, wrong = 0, unanswered = 0;
        List<Answer> answerList = new ArrayList<>();

        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .quiz(quiz)
                .timeTaken(dto.getTimeTaken())
                .build();

        attempt = quizAttemptRepository.save(attempt);

        for (AnswerDTO answerDTO : dto.getAnswers()) {
            Question question = questionRepository.findById(answerDTO.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Question not found"));

            String selected = answerDTO.getSelectedAnswer();
            boolean isCorrect = false;

            if (selected == null || selected.isBlank()) {
                unanswered++;
            } else if (selected.equals(question.getCorrectAnswer())) {
                correct++;
                isCorrect = true;
            } else {
                wrong++;
            }

            Answer answer = Answer.builder()
                    .quizAttempt(attempt)
                    .question(question)
                    .selectedAnswer(selected)
                    .isCorrect(isCorrect)
                    .build();

            answerList.add(answer);
        }

        answerRepository.saveAll(answerList);

        int total = dto.getAnswers().size();
        double percentage = total > 0 ? (correct * 100.0 / total) : 0;

        attempt.setCorrectAnswers(correct);
        attempt.setWrongAnswers(wrong);
        attempt.setUnansweredQuestions(unanswered);
        attempt.setScore(correct * 10);
        attempt.setPercentage(percentage);

        return quizAttemptRepository.save(attempt);
    }

    public List<QuizAttempt> getAllAttempts() {
        return quizAttemptRepository.findAll(
            org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "completedAt"
            )
        );
    }

    public Double getOverallAverageScore() {
        List<QuizAttempt> all = quizAttemptRepository.findAll();
        return all.stream()
                .mapToDouble(QuizAttempt::getPercentage)
                .average()
                .orElse(0.0);
    }

    public Double getHighestScore() {
        List<QuizAttempt> all = quizAttemptRepository.findAll();
        return all.stream()
                .mapToDouble(QuizAttempt::getPercentage)
                .max()
                .orElse(0.0);
    }

    public List<QuizAttempt> getUserAttempts(User user) {
        return quizAttemptRepository.findByUserOrderByCompletedAtDesc(user);
    }

    public Optional<QuizAttempt> getAttemptById(Long id) {
        return quizAttemptRepository.findById(id);
    }

    public List<QuizAttempt> getTopScores() {
        List<QuizAttempt> all = quizAttemptRepository.findTopScores();
        Map<String, QuizAttempt> best = new LinkedHashMap<>();
        for (QuizAttempt qa : all) {
            String key = qa.getUser().getId() + "-" + qa.getQuiz().getId();
            if (!best.containsKey(key)) {
                best.put(key, qa);
            }
        }
        List<QuizAttempt> result = new ArrayList<>(best.values());
        result.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        return result;
    }

    public long countUserAttempts(User user) {
        return quizAttemptRepository.countByUser(user);
    }

    public Double getAverageScore(User user) {
        return quizAttemptRepository.findAverageScoreByUser(user);
    }

    public List<Answer> getAnswersForAttempt(QuizAttempt attempt) {
        return answerRepository.findByQuizAttempt(attempt);
    }

    public long countAllAttempts() {
        return quizAttemptRepository.count();
    }
}