package org.bot.service.Parts.newsPart;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bot.service.api.devNews.DevNewsApiService;
import org.bot.service.data.BotReply;
import org.bot.service.Parts.newsPart.data.NewsItem;
import org.bot.service.Parts.unknownPart.UnknownFlow;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@RequiredArgsConstructor
@Component
public class NewsFlow {
  @NonNull private DevNewsApiService devNewsApiService;
  @NonNull private UnknownFlow unknownFlow;

  private int counter = 1;

  public BotReply getNextNews() {
    NewsItem news;
    try {
      news = devNewsApiService.getNewsItem(counter);
      counter++;
    } catch (RestClientException e) {
      System.err.println(e.getMessage());
      return unknownFlow.createReplyForUnknownOutput();
    }

    return new BotReply(createArticle(news), getContinueVariants());
  }

  private String createArticle(NewsItem news) {
    String title = news.getTitle();
    String description = news.getDescription();
    String url = news.getUrl();

    return title + "\n\n" + description + "\n" + url;
  }

  private ReplyKeyboardMarkup getContinueVariants() {
    KeyboardRow keyboardRow1 = new KeyboardRow(new KeyboardButton("Следующая новость"));
    KeyboardRow keyboardRow2 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(keyboardRow1, keyboardRow2))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }
}
