package org.bot.service;

import lombok.RequiredArgsConstructor;
import org.bot.service.Parts.jobPart.JobFlow;
import org.bot.service.Parts.jobPart.JobStart;
import org.bot.service.Parts.leaderboardPart.LeaderboardFlow;
import org.bot.service.Parts.newsPart.NewsFlow;
import org.bot.service.Parts.newsPart.NewsStart;
import org.bot.service.Parts.quizPart.QuizFlow;
import org.bot.service.Parts.quizPart.QuizStart;
import org.bot.service.Parts.startPart.BotStart;
import org.bot.service.Parts.unknownPart.UnknownFlow;
import org.bot.service.Parts.wikiPart.WikiFlow;
import org.bot.service.Parts.wikiPart.WikiSart;
import org.bot.service.data.BotReply;
import org.bot.service.data.UserInfo;
import org.bot.service.db.UserSessionService;
import org.bot.service.db.data.BotUserSession;
import org.bot.service.db.data.FlowState;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

@RequiredArgsConstructor
@Component
public class MainFlow {

  private final BotStart botStart;
  private final QuizFlow quizFlow;
  private final QuizStart quizStart;
  private final UnknownFlow unknownFlow;
  private final NewsStart newsStart;
  private final NewsFlow newsFlow;
  private final WikiFlow wikiFlow;
  private final WikiSart wikiSart;
  private final JobStart jobStart;
  private final JobFlow jobFlow;
  private final LeaderboardFlow leaderboardFlow;
  private final UserSessionService sessionService;

  public SendMessage takeInput(String input, UserInfo user) {
    BotUserSession session = sessionService.getOrCreate(user);
    BotReply reply = route(input, user, session);
    return createMessage(user.chatId(), reply);
  }

  private BotReply route(String input, UserInfo user, BotUserSession session) {
    if (input.equals("/start") || input.equals("На главную")) {
      reset(session);
      return botStart.start();
    }

    if (input.equals("Квиз")) {
      reset(session);
      return quizStart.startQuiz();
    }

    if (input.equals("Новости")) {
      reset(session);
      return newsStart.startNews();
    }

    if (input.equals("Вакансии")) {
      reset(session);
      return jobStart.startJobs();
    }

    if (input.equals("Запрос к Wiki")) {
      session.setState(FlowState.WIKI_WAIT_QUERY);
      session.setCurrentQuizJson(null);
      sessionService.save(session);
      return wikiSart.startWiki();
    }

    if (input.equals("Таблица лидеров")) {
      reset(session);
      return leaderboardFlow.show();
    }

    if (input.equals("Следующий вопрос") || input.equals("Хочу квиз")) {
      return quizFlow.getNextQuiz(user);
    }

    if (input.equals("Следующая новость") || input.equals("Хочу новости")) {
      return newsFlow.getNextNews();
    }

    if (input.equals("Следующая вакансия") || input.equals("Хочу вакансии")) {
      return jobFlow.getNextJob();
    }

    if (input.equals("Еще запрос к Wiki")) {
      session.setState(FlowState.WIKI_WAIT_QUERY);
      sessionService.save(session);
      return wikiSart.startWiki();
    }

    if (session.getState() == FlowState.WIKI_WAIT_QUERY && !input.isBlank()) {
      session.setState(FlowState.NONE);
      sessionService.save(session);
      return wikiFlow.wikiSearch(input);
    }

    if (session.getState() == FlowState.QUIZ_WAIT_ANSWER && isAnswer(input)) {
      return quizFlow.checkQuiz(user, input);
    }

    return unknownFlow.createReplyForUnknownInput();
  }

  private boolean isAnswer(String input) {
    return input.startsWith("A - ")
        || input.startsWith("B - ")
        || input.startsWith("C - ")
        || input.startsWith("D - ");
  }

  private void reset(BotUserSession session) {
    session.setState(FlowState.NONE);
    session.setCurrentQuizJson(null);
    sessionService.save(session);
  }

  private SendMessage createMessage(long chatId, BotReply reply) {
    return SendMessage.builder()
        .chatId(chatId)
        .text(reply.getText())
        .replyMarkup(reply.getAnswers())
        .build();
  }
}
