package org.bot.service.Parts.quizPart;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.bot.service.Parts.quizPart.data.QuizQuestion;
import org.bot.service.Parts.unknownPart.UnknownFlow;
import org.bot.service.data.BotReply;
import org.bot.service.data.UserInfo;
import org.bot.service.db.LeaderboardService;
import org.bot.service.db.UserSessionService;
import org.bot.service.db.data.BotUserSession;
import org.bot.service.db.data.FlowState;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizFlow {

  private final QuestionsParser questionsParser;
  private final UnknownFlow unknownFlow;
  private final UserSessionService sessionService;
  private final LeaderboardService leaderboardService;
  private final ObjectMapper objectMapper;

  @Transactional
  public BotReply getNextQuiz(UserInfo user) {
    BotUserSession session = sessionService.getOrCreate(user);

    QuizQuestion question;
    try {
      question = questionsParser.getQuizQuestion();
    } catch (IOException e) {
      return unknownFlow.createReplyForUnknownOutput();
    }

    session.setCurrentQuizJson(toJson(question));
    session.setState(FlowState.QUIZ_WAIT_ANSWER);
    sessionService.save(session);

    return new BotReply(question.getQuestion(), getAnswerVariants(question));
  }

  @Transactional
  public BotReply checkQuiz(UserInfo user, String answer) {
    BotUserSession session = sessionService.get(user.userId());

    if (session == null
        || session.getState() != FlowState.QUIZ_WAIT_ANSWER
        || session.getCurrentQuizJson() == null) {
      return unknownFlow.createReplyForUnknownInput();
    }

    QuizQuestion question = fromJson(session.getCurrentQuizJson());

    int userAnswer = ansCharToInt(answer.charAt(0));
    boolean correct = userAnswer == question.getCorrectAnswer();

    leaderboardService.recordAnswer(user.userId(), displayName(user), correct);

    session.setCurrentQuizJson(null);
    session.setState(FlowState.QUIZ_AFTER_ANSWER);
    sessionService.save(session);

    String feedback = (correct ? "Правильно!\n" : "Ошибка(\n")
        + question.getExplanation();

    return new BotReply(feedback, getNextQuizVariants());
  }

  private ReplyKeyboardMarkup getAnswerVariants(QuizQuestion question) {
    KeyboardRow row1 = new KeyboardRow(new KeyboardButton("A - " + question.getAnswers()[0]));
    KeyboardRow row2 = new KeyboardRow(new KeyboardButton("B - " + question.getAnswers()[1]));
    KeyboardRow row3 = new KeyboardRow(new KeyboardButton("C - " + question.getAnswers()[2]));
    KeyboardRow row4 = new KeyboardRow(new KeyboardButton("D - " + question.getAnswers()[3]));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(row1, row2, row3, row4))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }

  private ReplyKeyboardMarkup getNextQuizVariants() {
    KeyboardRow row1 = new KeyboardRow(new KeyboardButton("Следующий вопрос"));
    KeyboardRow row2 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(row1, row2))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }

  private int ansCharToInt(char ch) {
    return switch (ch) {
      case 'A' -> 0;
      case 'B' -> 1;
      case 'C' -> 2;
      default -> 3;
    };
  }

  private String displayName(UserInfo user) {
    if (user.username() != null && !user.username().isBlank()) {
      return "@" + user.username();
    }
    if (user.firstName() != null && !user.firstName().isBlank()) {
      return user.firstName();
    }
    return "user_" + user.userId();
  }

  private String toJson(QuizQuestion question) {
    try {
      return objectMapper.writeValueAsString(question);
    } catch (Exception e) {
      throw new IllegalStateException("Не удалось сохранить вопрос квиза", e);
    }
  }

  private QuizQuestion fromJson(String json) {
    try {
      return objectMapper.readValue(json, QuizQuestion.class);
    } catch (Exception e) {
      throw new IllegalStateException("Не удалось прочитать вопрос квиза", e);
    }
  }
}