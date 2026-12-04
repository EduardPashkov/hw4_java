package org.bot.service.Parts.newsPart.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NewsItem {
  private long id;
  private String title;
  private String description;
  private String url;
}
