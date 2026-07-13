package com.quiz.quiz_website.controller;

import com.quiz.quiz_website.entity.QuizAttempt;
import com.quiz.quiz_website.entity.User;
import com.quiz.quiz_website.service.QuizAttemptService;
import com.quiz.quiz_website.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final QuizAttemptService quizAttemptService;

    @GetMapping("/profile")
    public String profile(Model model,
                          @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        long totalAttempts = quizAttemptService.countUserAttempts(user);
        Double avgScore = quizAttemptService.getAverageScore(user);

        model.addAttribute("user", user);
        model.addAttribute("totalAttempts", totalAttempts);
        model.addAttribute("avgScore", avgScore != null ? String.format("%.1f", avgScore) : "0.0");
        return "user/profile";
    }

    @GetMapping("/history")
    public String history(Model model,
                          @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<QuizAttempt> attempts = quizAttemptService.getUserAttempts(user);
        model.addAttribute("attempts", attempts);
        return "user/history";
    }
}