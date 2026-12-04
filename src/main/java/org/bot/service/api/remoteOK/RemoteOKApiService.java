package org.bot.service.api.remoteOK;

import org.bot.service.Parts.jobPart.data.JobItem;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.List;

@Service
public class RemoteOKApiService {

  private final RestClient remoteOkRestClient;

  public RemoteOKApiService(@Qualifier("RemoteOKRestClient") RestClient remoteOkRestClient) {
    this.remoteOkRestClient = remoteOkRestClient;
  }

  public List<JobItem> getAllJobs() throws RestClientException {
    JobItem[] jobs = remoteOkRestClient
        .get()
        .uri("/api")
        .retrieve()
        .body(JobItem[].class);

    if (jobs == null || jobs.length == 0) {
      return List.of();
    }

    return Arrays.stream(jobs)
        .skip(1)
        .toList();
  }
}