package com.quiz.quiz_website.config;

import com.quiz.quiz_website.entity.Question;
import com.quiz.quiz_website.entity.Quiz;
import com.quiz.quiz_website.entity.User;
import com.quiz.quiz_website.enums.Difficulty;
import com.quiz.quiz_website.enums.Role;
import com.quiz.quiz_website.repository.QuestionRepository;
import com.quiz.quiz_website.repository.QuizRepository;
import com.quiz.quiz_website.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // Create admin
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@quiz.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }

        // Create sample user
        if (!userRepository.existsByUsername("user")) {
            User user = User.builder()
                    .username("user")
                    .email("user@quiz.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .build();
            userRepository.save(user);
        }

        // Create sample quiz
        if (quizRepository.count() == 0) {
            Quiz quiz = Quiz.builder()
                    .title("General Knowledge Quiz")
                    .category("General")
                    .duration(10)
                    .totalQuestions(5)
                    .description("Test your general knowledge!")
                    .difficulty(Difficulty.EASY)
                    .build();
            quizRepository.save(quiz);
        }

        // Create sample questions
        if (questionRepository.count() == 0) {
            questionRepository.save(Question.builder()
                    .questionText("What is the capital of France?")
                    .optionA("Berlin").optionB("Madrid")
                    .optionC("Paris").optionD("Rome")
                    .correctAnswer("C").category("General")
                    .difficulty(Difficulty.EASY).build());

            questionRepository.save(Question.builder()
                    .questionText("Which planet is known as the Red Planet?")
                    .optionA("Venus").optionB("Mars")
                    .optionC("Jupiter").optionD("Saturn")
                    .correctAnswer("B").category("Science")
                    .difficulty(Difficulty.EASY).build());

            questionRepository.save(Question.builder()
                    .questionText("What is 2 + 2?")
                    .optionA("3").optionB("5")
                    .optionC("6").optionD("4")
                    .correctAnswer("D").category("Math")
                    .difficulty(Difficulty.EASY).build());

            questionRepository.save(Question.builder()
                    .questionText("Who wrote Romeo and Juliet?")
                    .optionA("Charles Dickens").optionB("William Shakespeare")
                    .optionC("Jane Austen").optionD("Mark Twain")
                    .correctAnswer("B").category("Literature")
                    .difficulty(Difficulty.MEDIUM).build());

            questionRepository.save(Question.builder()
                    .questionText("What is the largest ocean on Earth?")
                    .optionA("Atlantic").optionB("Indian")
                    .optionC("Arctic").optionD("Pacific")
                    .correctAnswer("D").category("Geography")
                    .difficulty(Difficulty.EASY).build());
        }
    }
}