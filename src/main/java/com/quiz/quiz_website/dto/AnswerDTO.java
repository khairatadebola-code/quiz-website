package com.quiz.quiz_website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerDTO {

    private Long questionId;

    // The option selected by the user
  private String selectedAnswer;
}