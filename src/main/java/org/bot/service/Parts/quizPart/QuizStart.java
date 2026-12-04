package org.bot.service.Parts.quizPart;

import org.bot.service.data.BotReply;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
public class QuizStart {

  public BotReply startQuiz() {
    return new BotReply(
        "Будут вопросы которые содержат разные темы для собеседований на Java разработчика. "
            + "Вопросы разных уровней и на разные темы. Хотите начать квиз?",
        getQuizStartVariants());
  }

  private ReplyKeyboardMarkup getQuizStartVariants() {
    KeyboardRow keyboardRow1 = new KeyboardRow(new KeyboardButton("Хочу квиз"));
    KeyboardRow keyboardRow2 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(keyboardRow1, keyboardRow2))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }
}
