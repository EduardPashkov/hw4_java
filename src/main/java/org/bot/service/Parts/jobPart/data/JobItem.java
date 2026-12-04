package org.bot.service.Parts.jobPart.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class JobItem {
  private String id;
  private String position;
  private String company;
  private String location;
  private String description;
  private String url;
  @JsonProperty("salary_min")
  private long salaryMin;
  @JsonProperty("salary_max")
  private long salaryMax;
}