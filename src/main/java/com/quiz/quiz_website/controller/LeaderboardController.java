package com.quiz.quiz_website.controller;

import com.quiz.quiz_website.service.QuizAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class LeaderboardController {

    private final QuizAttemptService quizAttemptService;

    @GetMapping("/leaderboard")
    public String leaderboard(Model model) {
        model.addAttribute("topScores", quizAttemptService.getTopScores());
        return "user/leaderboard";
    }
}