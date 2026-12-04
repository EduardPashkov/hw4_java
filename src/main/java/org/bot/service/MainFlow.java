package org.bot.service;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bot.service.Parts.jobPart.JobFlow;
import org.bot.service.Parts.jobPart.JobStart;
import org.bot.service.data.BotReply;
import org.bot.service.Parts.newsPart.NewsFlow;
import org.bot.service.Parts.newsPart.NewsStart;
import org.bot.service.Parts.quizPart.QuizFlow;
import org.bot.service.Parts.quizPart.QuizStart;
import org.bot.service.Parts.startPart.BotStart;
import org.bot.service.Parts.unknownPart.UnknownFlow;
import org.bot.service.Parts.wikiPart.WikiFlow;
import org.bot.service.Parts.wikiPart.WikiSart;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import java.util.List;

@RequiredArgsConstructor
@Component
public class MainFlow {
  @NonNull private BotStart botStart;
  @NonNull private QuizFlow quizFlow;
  @NonNull private QuizStart quizStart;
  @NonNull private UnknownFlow unknownFlow;
  @NonNull private NewsStart newsStart;
  @NonNull private NewsFlow newsFlow;
  @NonNull private WikiFlow wikiFlow;
  @NonNull private WikiSart wikiSart;
  @NonNull private JobStart jobStart;
  @NonNull private JobFlow jobFlow;

  private boolean lastWiki = false;
  private boolean lastQuiz = false;

  public SendMessage takeInput(String input, long chatId) {
    BotReply reply;

    switch (input) {
      case "Квиз" -> reply = quizStart.startQuiz();
      case "/start", "На главную" -> reply = botStart.start();
      case "Следующий вопрос", "Хочу квиз" -> reply = quizFlow.getNextQuiz();
      case "Новости" -> reply = newsStart.startNews();
      case "Следующая новость", "Хочу новости" -> reply = newsFlow.getNextNews();
      case "Вакансии" -> reply = jobStart.startJobs();
      case "Хочу вакансии", "Следующая вакансия"  -> reply = jobFlow.getNextJob();
      default -> {
        if (input.equals("Запрос к Wiki") || input.equals("Еще запрос к Wiki")) {
          reply = wikiSart.startWiki();
        } else if (!input.trim().isEmpty() && lastWiki) {
          reply = wikiFlow.wikiSearch(input);
        } else if ((input.contains("A - ")
                || input.contains("B - ")
                || input.contains("C - ")
                || input.contains("D - "))
            && lastQuiz) {
          reply = quizFlow.chekQuiz(input);
        } else {
          reply = unknownFlow.createReplyForUnknownInput();
        }
      }
    }

    markLast(input);

    return createMessage(chatId, reply);
  }

  private SendMessage createMessage(long chatId, BotReply reply) {
    return SendMessage.builder()
        .chatId(chatId)
        .text(reply.getText())
        .replyMarkup(reply.getAnswers())
        .build();
  }

  private void markLast(String input) {
    if (isLast(input, List.of("Запрос к Wiki", "Еще запрос к Wiki"))) {
      lastWiki = true;
    } else {
      lastWiki = false;
    }

    if (isLast(input, List.of("Хочу квиз", "Следующий вопрос"))) {
      lastQuiz = true;
    } else {
      lastQuiz = false;
    }
  }

  private boolean isLast(String input, List<String> answers) {
    for (String answer : answers) {
      if (input.equals(answer)) {
        return true;
      }
    }
    return false;
  }
}
