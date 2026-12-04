package org.bot.service.api.wiki;

import org.bot.service.Parts.wikiPart.data.WikiArticle;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class WikiApiService {

  private final RestClient wikipediaRestClient;

  public WikiApiService(@Qualifier("WikiRestClient") RestClient wikipediaRestClient) {
    this.wikipediaRestClient = wikipediaRestClient;
  }

   //title название статьи в Wiki
   //объект WikiArticle или null если не найдено
  public WikiArticle getArticleSummary(String title) throws RestClientException {
    String encodedTitle = title.replace(" ", "_");

    return wikipediaRestClient
        .get()
        .uri("/page/summary/{title}", encodedTitle)
        .retrieve()
        .body(WikiArticle.class);
  }
}
