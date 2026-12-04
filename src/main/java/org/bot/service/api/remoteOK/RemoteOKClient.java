package org.bot.service.api.remoteOK;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RemoteOKClient {

  @Bean("RemoteOKRestClient")
  public RestClient remoteOkRestClient(RestClient.Builder builder) {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(10_000);
    factory.setReadTimeout(10_000);

    return builder
        .baseUrl("https://remoteok.com")
        .defaultHeader("User-Agent", "FindYourJavaOfferBot/1.0 (rfhfcbr07@mail.ru)")
        .requestFactory(factory)
        .build();
  }
}