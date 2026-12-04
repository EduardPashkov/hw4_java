package org.bot.service.Parts.jobPart;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bot.service.api.remoteOK.RemoteOKApiService;
import org.bot.service.data.BotReply;
import org.bot.service.Parts.jobPart.data.JobItem;
import org.bot.service.Parts.unknownPart.UnknownFlow;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@RequiredArgsConstructor
@Component
public class JobFlow {
  @NonNull private RemoteOKApiService remoteOkApiService;
  @NonNull private UnknownFlow unknownFlow;

  private int counter = 0;

  public BotReply getNextJob() {
    List<JobItem> jobs;
    try {
      jobs = remoteOkApiService.getAllJobs();
    } catch (RestClientException e) {
      System.err.println("RemoteOK API error: " + e.getMessage());
      return unknownFlow.createReplyForUnknownOutput();
    }

    if (jobs.isEmpty()) {
      return new BotReply("Вакансии временно недоступны", getContinueVariants());
    }

    if (counter >= jobs.size()) {
      counter = 0;
    }

    JobItem job = jobs.get(counter++);
    return new BotReply(createJobMessage(job), getContinueVariants());
  }

  private String createJobMessage(JobItem job) {
    StringBuilder sb = new StringBuilder();

    sb.append("Должность: ").append(job.getPosition()).append("\n");
    sb.append("\nКомпания: ").append(job.getCompany()).append("\n");

    if (job.getLocation() != null && !job.getLocation().isBlank()) {
      sb.append("\nМесто:  ").append(job.getLocation()).append("\n");
    }

    if (job.getSalaryMin() > 0 || job.getSalaryMax() > 0) {
      sb.append("Зарплата: ");

      if (job.getSalaryMin() > 0) {
        sb.append(job.getSalaryMin());
      }

      if (job.getSalaryMax() > 0) {
        if (job.getSalaryMin() > 0) {
          sb.append("-");
        }
        sb.append(job.getSalaryMax());
      }

      sb.append(" USD\n");
    }

    String description = job.getDescription();
    if (description != null && !description.isBlank()) {
      //у иишки спросил как убрать html разметку, думал есть какой то отдельный
      //способ в том же спринге но как то нет
      description = description.replaceAll("<[^>]+>", "");
      if (description.length() > 500) {
        description = description.substring(0, 500) + "...";
      }
      sb.append("\n").append(description);
    }

    if (job.getUrl() != null) {
      sb.append("\nСсалка: ").append(job.getUrl());
    }

    return sb.toString();
  }

  private ReplyKeyboardMarkup getContinueVariants() {
    KeyboardRow row1 = new KeyboardRow(new KeyboardButton("Следующая вакансия"));
    KeyboardRow row2 = new KeyboardRow(new KeyboardButton("На главную"));

    return ReplyKeyboardMarkup.builder()
        .keyboard(List.of(row1, row2))
        .resizeKeyboard(true)
        .oneTimeKeyboard(true)
        .build();
  }
}
