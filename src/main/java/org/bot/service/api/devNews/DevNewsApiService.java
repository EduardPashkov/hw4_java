package org.bot.service.api.devNews;

import org.bot.service.Parts.newsPart.data.NewsItem;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class DevNewsApiService {
  private final RestClient devNewsRestClient;

  public DevNewsApiService(@Qualifier("DevNewsRestClient") RestClient devNewsRestClient) {
    this.devNewsRestClient = devNewsRestClient;
  }

  public NewsItem getNewsItem(int page) throws RestClientException {
    NewsItem[] articles =
        devNewsRestClient
            .get()
            .uri(uriBuilder -> uriBuilder
                .path("/articles")
                .queryParam("tag", "java")
                .queryParam("page", page)
                .queryParam("per_page", 1)
                .build())
            .retrieve()
            .body(NewsItem[].class);

    if (articles == null || articles.length == 0) {
      return null;
    }
    return articles[0];
  }
}
