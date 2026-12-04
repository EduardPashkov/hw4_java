package org.bot.service.Parts.wikiPart.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class WikiArticle {
  private String title;
  private String description;
  private String extract;
}
