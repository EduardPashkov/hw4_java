package org.bot.service.Parts.leaderboardPart;

import lombok.RequiredArgsConstructor;
import org.bot.service.data.BotReply;
import org.bot.service.db.LeaderboardService;
import org.bot.service.db.data.LeaderboardEntry;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LeaderboardFlow {

  private final LeaderboardService leaderboardService;

  public BotReply show() {
    List<LeaderboardEntry> top = leaderboardService.top10();

    StringBuilder text = new StringBuilder("Таблица лидеров квиза:\n\n");

    if (top.isEmpty()) {
      text.append("Пока никто не ответил ни на один вопрос.");
    } else {
      int place = 1;
      for (LeaderboardEntry entry : top) {
        text.append(place++)
            .append(". ")
            .append(entry.getDisplayName())
            .append(" - ")
            .append(entry.getCorrectAnswers())
            .append("/")
            .append(entry.getTotalAnswers())
            .append(" правильных\n");
      }
    }

    return new BotReply(text.toString(), getHomeKeyboard());
  }

  private ReplyKeyboardMarkup getHomeKeyboard() {
    KeyboardRow row = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(row))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }
}
