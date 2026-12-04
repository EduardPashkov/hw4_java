package org.bot;

import org.bot.service.MainFlow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

@Component
public class Bot implements LongPollingUpdateConsumer, SpringLongPollingBot {
  private final TelegramClient telegramClient;
  private final String botToken;
  private MainFlow mainFlow;


  public Bot(TelegramClient telegramClient, @Value("${telegram.bot.token}") String botToken, MainFlow mainFlow) {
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
        long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText();
        msg = mainFlow.takeInput(text, chatId);
      } else if (update.hasCallbackQuery()) {
        var callback = update.getCallbackQuery();
        long chatId = callback.getMessage().getChatId();
        String data = callback.getData();
        msg = mainFlow.takeInput(data, chatId);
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
}
