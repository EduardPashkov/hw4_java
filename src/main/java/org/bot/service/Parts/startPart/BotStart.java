package org.bot.service.Parts.startPart;

import org.bot.service.data.BotReply;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
public class BotStart {
  public BotReply start() {
    return new BotReply("Бот для любителей Java dev. Чего желаете?", getStartVariants());
  }

  private static ReplyKeyboardMarkup getStartVariants() {
    KeyboardRow keyboardRow1 = new KeyboardRow(new KeyboardButton("Квиз"));
    KeyboardRow keyboardRow2 = new KeyboardRow(new KeyboardButton("Новости"));
    KeyboardRow keyboardRow3 = new KeyboardRow(new KeyboardButton("Запрос к Wiki"));
    KeyboardRow keyboardRow4 = new KeyboardRow(new KeyboardButton("Вакансии"));
    KeyboardRow keyboardRow5 = new KeyboardRow(new KeyboardButton("Таблица лидеров"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(
            keyboardRow1,
            keyboardRow2,
            keyboardRow3,
            keyboardRow4,
            keyboardRow5
        ))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }
}
