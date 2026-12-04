package org.bot.service.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

@Getter
@AllArgsConstructor
public class BotReply<T extends ReplyKeyboard> {
  private String text;
  private T answers;
}
