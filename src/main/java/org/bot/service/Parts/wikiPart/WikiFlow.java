package org.bot.service.Parts.wikiPart;

import lombok.AllArgsConstructor;
import org.bot.service.api.wiki.WikiApiService;
import org.bot.service.data.BotReply;
import org.bot.service.Parts.unknownPart.UnknownFlow;
import org.bot.service.Parts.wikiPart.data.WikiArticle;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@AllArgsConstructor
@Component
public class WikiFlow {
  private WikiApiService wikiApiService;
  private UnknownFlow unknownFlow;

  public BotReply wikiSearch(String query) {
    WikiArticle article;
    try {
      article = wikiApiService.getArticleSummary(query);
    } catch (HttpClientErrorException.NotFound e) {
      return getContinueVariants("Не нашли такую статью(");
    } catch (RestClientException e) {
      System.err.println("Wikipedia API error: " + e.getMessage());
      return getContinueVariants("Ошибка соеднинения");
    }

    if (article == null || article.getTitle() == null) {
      return unknownFlow.createReplyForUnknownOutput();
    }

    StringBuilder text = new StringBuilder(article.getTitle());

    text.append("\n\n").append(article.getDescription());
    if (article.getExtract() != null && !article.getExtract().isBlank()) {
      text.append("\n\n").append(article.getExtract());
    }

    return getContinueVariants(text.toString());
  }

  private BotReply getContinueVariants(String text) {
    KeyboardRow row1 = new KeyboardRow(new KeyboardButton("Еще запрос к Wiki"));
    KeyboardRow row2 = new KeyboardRow(new KeyboardButton("На главную"));

    ReplyKeyboardMarkup markup =
        ReplyKeyboardMarkup.builder()
            .keyboard(List.of(row1, row2))
            .resizeKeyboard(true)
            .oneTimeKeyboard(true)
            .build();

    return new BotReply(text, markup);
  }
}
