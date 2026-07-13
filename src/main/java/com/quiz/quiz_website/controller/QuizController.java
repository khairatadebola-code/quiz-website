package com.quiz.quiz_website.controller;

import com.quiz.quiz_website.dto.QuizSubmissionDTO;
import com.quiz.quiz_website.entity.*;
import com.quiz.quiz_website.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;
    private final QuestionService questionService;
    private final QuizAttemptService quizAttemptService;
    private final UserService userService;

    @GetMapping("/select")
    public String selectQuiz(Model model) {
        model.addAttribute("quizzes", quizService.getAllQuizzes());
        return "quiz/select";
    }

    @GetMapping("/play/{quizId}")
    public String playQuiz(@PathVariable Long quizId, Model model,
                           @AuthenticationPrincipal UserDetails userDetails) {

        Quiz quiz = quizService.getById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        // ✅ FIXED: Always fetch ALL questions — no category/difficulty filter
        List<Question> questions = questionService.getAllQuestions();

        // Shuffle for variety
        Collections.shuffle(questions);

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("durationSeconds", quiz.getDuration() * 60);
        return "quiz/play";
    }

    @PostMapping("/submit")
    @ResponseBody
    public String submitQuiz(@RequestBody QuizSubmissionDTO dto,
                             @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        QuizAttempt attempt = quizAttemptService.submitQuiz(dto, user);
        return "/quiz/result/" + attempt.getId();
    }

    @GetMapping("/result/{attemptId}")
    public String showResult(@PathVariable Long attemptId, Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {

        QuizAttempt attempt = quizAttemptService.getAttemptById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        List<Answer> answers = quizAttemptService.getAnswersForAttempt(attempt);

        model.addAttribute("attempt", attempt);
        model.addAttribute("answers", answers);
        model.addAttribute("passed", attempt.getPercentage() >= 50);
        return "quiz/result";
    }
}