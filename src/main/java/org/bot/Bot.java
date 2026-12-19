package org.bot;

import org.bot.service.MainFlow;
import org.bot.service.data.UserInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

@Component
public class Bot implements LongPollingUpdateConsumer, SpringLongPollingBot {
  private final TelegramClient telegramClient;
  private final String botToken;
  private MainFlow mainFlow;

  public Bot(
      TelegramClient telegramClient,
      @Value("${telegram.bot.token}") String botToken,
      MainFlow mainFlow) {
    this.telegramClient = telegramClient;
    this.botToken = botToken;
    this.mainFlow = mainFlow;
  }

  @Override
  public String getBotToken() {
    return botToken;
  }

  @Override
  public LongPollingUpdateConsumer getUpdatesConsumer() {
    return this;
  }

  @Override
  public void consume(List<Update> list) {
    if (list.isEmpty()) {
      return;
    }

    for (Update update : list) {
      SendMessage msg = null;

      if (update.hasMessage() && update.getMessage().hasText()) {
        var message = update.getMessage();
        UserInfo user = toUserInfo(message.getFrom(), message.getChatId());
        msg = mainFlow.takeInput(message.getText(), user);
      } else if (update.hasCallbackQuery()) {
        var callback = update.getCallbackQuery();
        if (callback.getMessage() == null) {
          continue;
        }
        long chatId = callback.getMessage().getChatId();
        UserInfo user = toUserInfo(callback.getFrom(), chatId);
        msg = mainFlow.takeInput(callback.getData(), user);
      }

      if (msg != null) {
        try {
          telegramClient.execute(msg);
        } catch (TelegramApiException e) {
          e.printStackTrace();
        }
      }
    }
  }

  private UserInfo toUserInfo(User from, long chatId) {
    String username = from.getUserName();
    String firstName = from.getFirstName();

    String displayName;
    if (username != null && !username.isBlank()) {
      displayName = username;
    } else if (firstName != null && !firstName.isBlank()) {
      displayName = firstName;
    } else {
      displayName = "user_" + from.getId();
    }

    return new UserInfo(from.getId(), chatId, displayName, firstName);
  }
}
