package org.bot.service.Parts.wikiPart;

import org.bot.service.data.BotReply;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
public class WikiSart {

  public BotReply startWiki() {
    return new BotReply("Задавайте вопрос", getWikiStartVariants());
  }

  private ReplyKeyboardMarkup getWikiStartVariants() {
    KeyboardRow keyboardRow1 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(keyboardRow1))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }
}
