package com.quiz.quiz_website.service;

import com.quiz.quiz_website.entity.Question;
import com.quiz.quiz_website.entity.Quiz;
import com.quiz.quiz_website.enums.Difficulty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PdfParserService {

    // ==========================================================
    // QUESTION METHODS (unchanged)
    // ==========================================================

    public Map<String, String> extractQuestionData(MultipartFile file) {
        Map<String, String> data = new HashMap<>();
        try {
            String text = readFile(file);
            String[] blocks = text.split("\\n\\s*\\n");
            if (blocks.length > 0) {
                data = parseBlock(blocks[0].trim());
            }
        } catch (Exception e) {
            data.put("error", "Could not parse file: " + e.getMessage());
        }
        return data;
    }

    public List<Question> extractAllQuestions(MultipartFile file) {
        List<Question> questions = new ArrayList<>();
        try {
            String text = readFile(file);
            text = text.replace("\r\n", "\n").replace("\r", "\n");

            String[] blocks = text.split("\n\n");
            System.out.println("Total blocks found: " + blocks.length);

            for (String block : blocks) {
                block = block.trim();
                if (block.isEmpty()) continue;

                Map<String, String> p = parseBlock(block);

                String questionText  = clean(p.get("questionText"));
                String optionA       = clean(p.get("optionA"));
                String optionB       = clean(p.get("optionB"));
                String optionC       = clean(p.get("optionC"));
                String optionD       = clean(p.get("optionD"));
                String correctAnswer = clean(p.get("correctAnswer"));
                String category      = cleanOr(p.get("category"), "General");
                String diffStr       = cleanOr(p.get("difficulty"), "EASY").toUpperCase();

                if (questionText.isEmpty() || optionA.isEmpty() || correctAnswer.isEmpty()) {
                    System.out.println("SKIPPED: " + block.substring(0, Math.min(50, block.length())));
                    continue;
                }

                if (optionB.isEmpty()) optionB = "N/A";
                if (optionC.isEmpty()) optionC = "N/A";
                if (optionD.isEmpty()) optionD = "N/A";

                Difficulty difficulty;
                try {
                    difficulty = Difficulty.valueOf(diffStr);
                } catch (Exception e) {
                    difficulty = Difficulty.EASY;
                }

                Question q = new Question();
                q.setQuestionText(questionText);
                q.setOptionA(optionA);
                q.setOptionB(optionB);
                q.setOptionC(optionC);
                q.setOptionD(optionD);
                q.setCorrectAnswer(correctAnswer);
                q.setCategory(category);
                q.setDifficulty(difficulty);

                questions.add(q);
                System.out.println("Parsed: " + questionText);
            }

            System.out.println("Total questions ready to save: " + questions.size());

        } catch (Exception e) {
            System.err.println("Bulk import error: " + e.getMessage());
            e.printStackTrace();
        }
        return questions;
    }

    // ==========================================================
    // QUIZ METHODS (new)
    // ==========================================================

    public Map<String, String> extractQuizData(MultipartFile file) {
        Map<String, String> data = new HashMap<>();
        try {
            String text = readFile(file);
            String[] blocks = text.split("\\n\\s*\\n");
            if (blocks.length > 0) {
                data = parseQuizBlock(blocks[0].trim());
            }
        } catch (Exception e) {
            data.put("error", "Could not parse file: " + e.getMessage());
        }
        return data;
    }

    public List<Quiz> extractAllQuizzes(MultipartFile file) {
        List<Quiz> quizzes = new ArrayList<>();
        try {
            String text = readFile(file);
            text = text.replace("\r\n", "\n").replace("\r", "\n");
            String[] blocks = text.split("\n\n");
            System.out.println("Total quiz blocks found: " + blocks.length);

            for (String block : blocks) {
                block = block.trim();
                if (block.isEmpty()) continue;

                Map<String, String> p = parseQuizBlock(block);

                String title      = clean(p.get("title"));
                String category   = cleanOr(p.get("category"), "General");
                String desc       = cleanOr(p.get("description"), "");
                String diffStr    = cleanOr(p.get("difficulty"), "EASY").toUpperCase();
                String durationStr   = cleanOr(p.get("duration"), "10");
                String totalQStr  = cleanOr(p.get("totalQuestions"), "10");

                if (title.isEmpty()) {
                    System.out.println("SKIPPED quiz block (no title): " + block.substring(0, Math.min(50, block.length())));
                    continue;
                }

                Difficulty difficulty;
                try {
                    difficulty = Difficulty.valueOf(diffStr);
                } catch (Exception e) {
                    difficulty = Difficulty.EASY;
                }

                int duration;
                try { duration = Integer.parseInt(durationStr); }
                catch (Exception e) { duration = 10; }

                int totalQuestions;
                try { totalQuestions = Integer.parseInt(totalQStr); }
                catch (Exception e) { totalQuestions = 10; }

                Quiz q = new Quiz();
                q.setTitle(title);
                q.setCategory(category);
                q.setDescription(desc);
                q.setDifficulty(difficulty);
                q.setDuration(duration);
                q.setTotalQuestions(totalQuestions);

                quizzes.add(q);
                System.out.println("Parsed quiz: " + title);
            }

            System.out.println("Total quizzes ready to save: " + quizzes.size());

        } catch (Exception e) {
            System.err.println("Quiz bulk import error: " + e.getMessage());
            e.printStackTrace();
        }
        return quizzes;
    }

    // ==========================================================
    // PRIVATE HELPERS
    // ==========================================================

    private Map<String, String> parseBlock(String block) {
        Map<String, String> data = new HashMap<>();
        String currentKey = null;
        StringBuilder currentValue = new StringBuilder();

        for (String raw : block.split("\n")) {
            String line = raw.trim();
            if (line.isEmpty()) continue;

            String key = detectKey(line);
            if (key != null) {
                if (currentKey != null) {
                    data.put(currentKey, currentValue.toString().trim());
                }
                currentKey = key;
                currentValue = new StringBuilder(extractValue(line));
            } else {
                if (currentKey != null) {
                    currentValue.append(" ").append(line);
                }
            }
        }
        if (currentKey != null) {
            data.put(currentKey, currentValue.toString().trim());
        }
        return data;
    }

    private Map<String, String> parseQuizBlock(String block) {
        Map<String, String> data = new HashMap<>();
        String currentKey = null;
        StringBuilder currentValue = new StringBuilder();

        for (String raw : block.split("\n")) {
            String line = raw.trim();
            if (line.isEmpty()) continue;

            String key = detectQuizKey(line);
            if (key != null) {
                if (currentKey != null) {
                    data.put(currentKey, currentValue.toString().trim());
                }
                currentKey = key;
                currentValue = new StringBuilder(extractValue(line));
            } else {
                if (currentKey != null) {
                    currentValue.append(" ").append(line);
                }
            }
        }
        if (currentKey != null) {
            data.put(currentKey, currentValue.toString().trim());
        }
        return data;
    }

    private String detectKey(String line) {
        String l = line.toLowerCase();
        if (l.startsWith("question:"))       return "questionText";
        if (l.startsWith("q:"))              return "questionText";
        if (l.startsWith("answer:"))         return "correctAnswer";
        if (l.startsWith("correct answer:")) return "correctAnswer";
        if (l.startsWith("correct:"))        return "correctAnswer";
        if (l.startsWith("option a:"))       return "optionA";
        if (l.startsWith("option b:"))       return "optionB";
        if (l.startsWith("option c:"))       return "optionC";
        if (l.startsWith("option d:"))       return "optionD";
        if (l.startsWith("category:"))       return "category";
        if (l.startsWith("difficulty:"))     return "difficulty";
        if (l.startsWith("a:"))              return "optionA";
        if (l.startsWith("b:"))              return "optionB";
        if (l.startsWith("c:"))              return "optionC";
        if (l.startsWith("d:"))              return "optionD";
        return null;
    }

    private String detectQuizKey(String line) {
        String l = line.toLowerCase();
        if (l.startsWith("title:"))           return "title";
        if (l.startsWith("category:"))        return "category";
        if (l.startsWith("description:"))     return "description";
        if (l.startsWith("desc:"))            return "description";
        if (l.startsWith("difficulty:"))      return "difficulty";
        if (l.startsWith("duration:"))        return "duration";
        if (l.startsWith("totalquestions:"))  return "totalQuestions";
        if (l.startsWith("total questions:")) return "totalQuestions";
        if (l.startsWith("questions:"))       return "totalQuestions";
        return null;
    }

    private String extractValue(String line) {
        int colon = line.indexOf(':');
        if (colon >= 0 && colon < line.length() - 1) {
            return line.substring(colon + 1).trim();
        }
        return "";
    }

    private String clean(String val) {
        return (val == null) ? "" : val.trim();
    }

    private String cleanOr(String val, String fallback) {
        String v = clean(val);
        return v.isEmpty() ? fallback : v;
    }

    private String readFile(MultipartFile file) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
}