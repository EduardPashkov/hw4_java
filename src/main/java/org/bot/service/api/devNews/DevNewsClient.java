package org.bot.service.api.devNews;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DevNewsClient {

  @Bean("DevNewsRestClient")
  public RestClient restClient(RestClient.Builder builder) {
    return builder
        .baseUrl("https://dev.to/api")
        .defaultHeader("User-Agent", "FindYourJavaOfferBot/1.0")
        .build();
  }
}
