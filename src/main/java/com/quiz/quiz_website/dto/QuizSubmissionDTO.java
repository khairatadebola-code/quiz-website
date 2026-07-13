package com.quiz.quiz_website.dto;

import lombok.Data;
import java.util.List;

@Data
public class QuizSubmissionDTO {
    private Long quizId;
    private List<AnswerDTO> answers;
    private Integer timeTaken;
}