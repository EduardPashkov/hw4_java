package org.bot.service.Parts.quizPart.data;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QuizQuestion {
  private String question;
  private String[] answers;
  private int correctAnswer;
  private String explanation;
}
