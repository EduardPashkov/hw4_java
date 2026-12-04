package org.bot.service.Parts.newsPart;

import org.bot.service.data.BotReply;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
public class NewsStart {
  public BotReply startNews() {
    return new BotReply("Хотите почитать новости по Java?", getNewsStartVariants());
  }

  private ReplyKeyboardMarkup getNewsStartVariants() {
    KeyboardRow keyboardRow1 = new KeyboardRow(new KeyboardButton("Хочу новости"));
    KeyboardRow keyboardRow2 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(keyboardRow1, keyboardRow2))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
    }
}
