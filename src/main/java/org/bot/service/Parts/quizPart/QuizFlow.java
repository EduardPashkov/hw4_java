package org.bot.service.Parts.quizPart;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bot.service.data.BotReply;
import org.bot.service.Parts.quizPart.data.QuizQuestion;
import org.bot.service.Parts.unknownPart.UnknownFlow;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizFlow {
  @NonNull private QuestionsParser questionsParser;
  @NonNull private UnknownFlow unknownFlow;

  private QuizQuestion quizQuestion;

  public BotReply getNextQuiz() {
    try {
      this.quizQuestion = questionsParser.getQuizQuestion();
    } catch (IOException e) {
      return unknownFlow.createReplyForUnknownInput();
    }

    return new BotReply(quizQuestion.getQuestion(), getAnswerVariants());
  }

  public BotReply chekQuiz(String answer) {
    if (quizQuestion == null) {
      return unknownFlow.createReplyForUnknownInput();
    }

    int userAnswer = ansCharToInt(answer.charAt(0));

    String feedBack;
    if (userAnswer == quizQuestion.getCorrectAnswer()) {
      feedBack = "Правильно! \n";
    } else {
      feedBack = "Ошибка( \n";
    }

    return new BotReply(feedBack + quizQuestion.getExplanation(), getNextQuizVariants());
  }

  private ReplyKeyboardMarkup getAnswerVariants() {
    KeyboardRow keyboardRow1 =
        new KeyboardRow(new KeyboardButton("A - " + quizQuestion.getAnswers()[0]));
    KeyboardRow keyboardRow2 =
        new KeyboardRow(new KeyboardButton("B - " + quizQuestion.getAnswers()[1]));
    KeyboardRow keyboardRow3 =
        new KeyboardRow(new KeyboardButton("C - " + quizQuestion.getAnswers()[2]));
    KeyboardRow keyboardRow4 =
        new KeyboardRow(new KeyboardButton("D - " + quizQuestion.getAnswers()[3]));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(keyboardRow1, keyboardRow2, keyboardRow3, keyboardRow4))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }

  private ReplyKeyboardMarkup getNextQuizVariants() {
    KeyboardRow keyboardRow1 = new KeyboardRow(new KeyboardButton("Следующий вопрос"));
    KeyboardRow keyboardRow2 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(keyboardRow1, keyboardRow2))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }

  private int ansCharToInt(char ch) {
    switch (ch) {
      case 'A' -> {
        return 0;
      }
      case 'B' -> {
        return 1;
      }
      case 'C' -> {
        return 2;
      }
      default -> {
        return 3;
      }
    }
  }
}
