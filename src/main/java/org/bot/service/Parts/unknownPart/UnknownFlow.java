package org.bot.service.Parts.unknownPart;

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
public class UnknownFlow {
  public BotReply createReplyForUnknownInput() {
    KeyboardRow keyboardRow = new KeyboardRow(new KeyboardButton("На главную"));

    ReplyKeyboardMarkup markup =
        ReplyKeyboardMarkup.builder()
            .keyboard(List.of(keyboardRow))
            .resizeKeyboard(true)
            .oneTimeKeyboard(true)
            .build();

    return new BotReply("Не понял команду(", markup);
  }

  public BotReply createReplyForUnknownOutput() {
    KeyboardRow keyboardRow = new KeyboardRow(new KeyboardButton("На главную"));

    ReplyKeyboardMarkup markup =
        ReplyKeyboardMarkup.builder()
            .keyboard(List.of(keyboardRow))
            .resizeKeyboard(true)
            .oneTimeKeyboard(true)
            .build();

    return new BotReply("Что то пошло не так(", markup);
  }
}
