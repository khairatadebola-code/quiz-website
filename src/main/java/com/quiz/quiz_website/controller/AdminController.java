package com.quiz.quiz_website.controller;

import com.quiz.quiz_website.entity.Question;
import com.quiz.quiz_website.entity.Quiz;
import com.quiz.quiz_website.entity.QuizAttempt;
import com.quiz.quiz_website.entity.User;
import com.quiz.quiz_website.enums.Difficulty;
import com.quiz.quiz_website.service.PdfParserService;
import com.quiz.quiz_website.service.QuestionService;
import com.quiz.quiz_website.service.QuizAttemptService;
import com.quiz.quiz_website.service.QuizService;
import com.quiz.quiz_website.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final QuestionService questionService;
    private final QuizService quizService;
    private final UserService userService;
    private final QuizAttemptService quizAttemptService;
    private final PdfParserService pdfParserService;

    // ==========================================================
    // HELPER
    // ==========================================================
    private User getCurrentAdmin(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
    }

    // ==========================================================
    // DASHBOARD
    // ==========================================================
    @GetMapping("/dashboard")
    public String dashboard(
            Model model,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        model.addAttribute("adminName", admin.getUsername());
        model.addAttribute("myQuestions", questionService.countByCreatedBy(admin));
        model.addAttribute("myQuizzes", quizService.countByCreatedBy(admin));
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("totalAttempts", quizAttemptService.countAllAttempts());
        return "admin/dashboard";
    }

    // ==========================================================
    // QUESTIONS
    // ==========================================================
    @GetMapping("/questions")
    public String questions(
            Model model,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        if (keyword != null && !keyword.isBlank()) {
            model.addAttribute("questions", questionService.searchByCreatedBy(admin, keyword));
        } else {
            model.addAttribute("questions", questionService.getByCreatedBy(admin));
        }
        model.addAttribute("keyword", keyword);
        return "admin/questions";
    }

    @GetMapping("/questions/add")
    public String addQuestionForm(Model model) {
        model.addAttribute("question", new Question());
        model.addAttribute("difficulties", Difficulty.values());
        return "admin/add-question";
    }

    @PostMapping("/questions/add")
    public String addQuestion(
            @ModelAttribute Question question,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        question.setCreatedBy(admin);
        questionService.save(question);
        redirectAttributes.addFlashAttribute("success", "Question added successfully!");
        return "redirect:/admin/questions";
    }

    // ==========================================================
    // BULK IMPORT
    // ==========================================================
    @GetMapping("/questions/bulk-import")
    public String bulkImportForm() {
        return "admin/bulk-import";
    }

    @PostMapping("/questions/bulk-import")
    public String bulkImport(
            @RequestParam("txtFile") MultipartFile txtFile,
            @RequestParam("courseTitle") String courseTitle,
            @RequestParam("duration") Integer duration,
            @RequestParam(value = "description", required = false, defaultValue = "") String description,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (txtFile.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a TXT file.");
            return "redirect:/admin/questions/bulk-import";
        }

        User admin = getCurrentAdmin(userDetails);
        List<Question> questions = pdfParserService.extractAllQuestions(txtFile);

        if (questions.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                "No questions found. Check your file format.");
            return "redirect:/admin/questions/bulk-import";
        }

        questions.forEach(q -> q.setCreatedBy(admin));
        List<Question> saved = questionService.saveAll(questions);

        String category = saved.get(0).getCategory();
        Difficulty difficulty = saved.get(0).getDifficulty();

        Quiz quiz = Quiz.builder()
                .title(courseTitle)
                .duration(duration)
                .totalQuestions(saved.size())
                .category(category)
                .difficulty(difficulty)
                .description(description.isBlank() ? null : description)
                .createdBy(admin)
                .build();

        quizService.save(quiz);

        redirectAttributes.addFlashAttribute("success",
            saved.size() + " questions imported and quiz \"" + courseTitle + "\" created successfully!");
        return "redirect:/admin/questions";
    }

    // ==========================================================
    // TXT PARSE ENDPOINT (AJAX auto-fill - single question)
    // ==========================================================
    @PostMapping("/questions/parse-pdf")
    @ResponseBody
    public ResponseEntity<Map<String, String>> parseTxt(
            @RequestParam("txtFile") MultipartFile txtFile) {

        Map<String, String> data = pdfParserService.extractQuestionData(txtFile);
        return ResponseEntity.ok(data);
    }

    // ==========================================================
    // EDIT / DELETE QUESTIONS
    // ==========================================================
    @GetMapping("/questions/edit/{id}")
    public String editQuestionForm(
            @PathVariable Long id,
            Model model,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        Question question = questionService.getById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        if (question.getCreatedBy() != null &&
                !question.getCreatedBy().getId().equals(admin.getId())) {
            return "redirect:/admin/questions";
        }
        model.addAttribute("question", question);
        model.addAttribute("difficulties", Difficulty.values());
        return "admin/edit-question";
    }

    @PostMapping("/questions/edit/{id}")
    public String editQuestion(
            @PathVariable Long id,
            @ModelAttribute Question question,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        question.setId(id);
        question.setCreatedBy(admin);
        questionService.save(question);
        redirectAttributes.addFlashAttribute("success", "Question updated successfully!");
        return "redirect:/admin/questions";
    }

    @PostMapping("/questions/delete/{id}")
    public String deleteQuestion(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        Question question = questionService.getById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        if (question.getCreatedBy() != null &&
                !question.getCreatedBy().getId().equals(admin.getId())) {
            redirectAttributes.addFlashAttribute("error", "You can only delete your own questions!");
            return "redirect:/admin/questions";
        }
        questionService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Question deleted successfully!");
        return "redirect:/admin/questions";
    }

    @PostMapping("/questions/delete-selected")
    public String deleteSelected(
            @RequestParam(value = "ids", required = false) List<Long> ids,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (ids == null || ids.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No questions selected.");
            return "redirect:/admin/questions";
        }

        User admin = getCurrentAdmin(userDetails);
        int deleted = 0;

        for (Long id : ids) {
            try {
                Question q = questionService.getById(id).orElse(null);
                if (q != null && q.getCreatedBy() != null &&
                        q.getCreatedBy().getId().equals(admin.getId())) {
                    questionService.delete(id);
                    deleted++;
                }
            } catch (Exception e) {
                System.err.println("Could not delete question " + id + ": " + e.getMessage());
            }
        }

        redirectAttributes.addFlashAttribute("success", deleted + " question(s) deleted successfully!");
        return "redirect:/admin/questions";
    }

    // ==========================================================
    // QUIZZES
    // ==========================================================
    @GetMapping("/quizzes")
    public String quizzes(
            Model model,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        model.addAttribute("quizzes", quizService.getByCreatedBy(admin));
        return "admin/quizzes";
    }

    @GetMapping("/quizzes/add")
    public String addQuizForm(Model model) {
        model.addAttribute("quiz", new Quiz());
        model.addAttribute("difficulties", Difficulty.values());
        return "admin/add-quiz";
    }

    @PostMapping("/quizzes/add")
    public String addQuiz(
            @ModelAttribute Quiz quiz,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        quiz.setCreatedBy(admin);
        quizService.save(quiz);
        redirectAttributes.addFlashAttribute("success", "Quiz created successfully!");
        return "redirect:/admin/quizzes";
    }

    @GetMapping("/quizzes/edit/{id}")
    public String editQuizForm(
            @PathVariable Long id,
            Model model,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        Quiz quiz = quizService.getById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        if (quiz.getCreatedBy() != null &&
                !quiz.getCreatedBy().getId().equals(admin.getId())) {
            return "redirect:/admin/quizzes";
        }
        model.addAttribute("quiz", quiz);
        model.addAttribute("difficulties", Difficulty.values());
        return "admin/edit-quiz";
    }

    @PostMapping("/quizzes/edit/{id}")
    public String editQuiz(
            @PathVariable Long id,
            @ModelAttribute Quiz quiz,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        quiz.setId(id);
        quiz.setCreatedBy(admin);
        quizService.save(quiz);
        redirectAttributes.addFlashAttribute("success", "Quiz updated successfully!");
        return "redirect:/admin/quizzes";
    }

    @PostMapping("/quizzes/delete/{id}")
    public String deleteQuiz(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getCurrentAdmin(userDetails);
        Quiz quiz = quizService.getById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        if (quiz.getCreatedBy() != null &&
                !quiz.getCreatedBy().getId().equals(admin.getId())) {
            redirectAttributes.addFlashAttribute("error", "You can only delete your own quizzes!");
            return "redirect:/admin/quizzes";
        }
        quizService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Quiz deleted successfully!");
        return "redirect:/admin/quizzes";
    }

    // ==========================================================
    // USERS
    // ==========================================================
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    // ==========================================================
    // RESULTS
    // ==========================================================
    @GetMapping("/results")
    public String results(Model model) {
        List<QuizAttempt> attempts = quizAttemptService.getAllAttempts();
        model.addAttribute("attempts", attempts);
        model.addAttribute("avgScore", quizAttemptService.getOverallAverageScore());
        model.addAttribute("highestScore", quizAttemptService.getHighestScore());
        model.addAttribute("totalUsers", userService.countUsers());
        return "admin/results";
    }

    // ==========================================================
    // REPORTS
    // ==========================================================
    @GetMapping("/reports")
    public String reports(Model model) {
        List<QuizAttempt> attempts = quizAttemptService.getAllAttempts();
        model.addAttribute("attempts", attempts);
        model.addAttribute("totalAttempts", attempts.size());
        model.addAttribute("avgScore", quizAttemptService.getOverallAverageScore());
        model.addAttribute("highestScore", quizAttemptService.getHighestScore());
        model.addAttribute("totalUsers", userService.countUsers());
        return "admin/reports";
    }
}