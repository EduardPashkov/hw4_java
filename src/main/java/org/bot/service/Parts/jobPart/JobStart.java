package org.bot.service.Parts.jobPart;

import org.bot.service.data.BotReply;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
public class JobStart {
  public BotReply startJobs() {
    return new BotReply("Здесь можно посмотреть вакансии", getJobStartVariants());
  }

  private ReplyKeyboardMarkup getJobStartVariants() {
    KeyboardRow keyboardRow1 = new KeyboardRow(new KeyboardButton("Хочу вакансии"));
    KeyboardRow keyboardRow2 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(keyboardRow1, keyboardRow2))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }
}