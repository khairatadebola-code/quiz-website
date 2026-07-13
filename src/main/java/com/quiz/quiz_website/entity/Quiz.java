package com.quiz.quiz_website.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "quizzes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    // Category is now optional — not used for question filtering
    @Column(length = 50)
    private String category;

    @Column(nullable = false)
    private Integer duration;

    @Column(nullable = false)
    private Integer totalQuestions;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Difficulty is now optional — not used for question filtering
    @Enumerated(EnumType.STRING)
    private com.quiz.quiz_website.enums.Difficulty difficulty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<QuizAttempt> attempts;
}