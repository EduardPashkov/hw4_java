package org.bot.service.db;

import lombok.RequiredArgsConstructor;
import org.bot.service.db.data.LeaderboardEntry;
import org.bot.service.db.repo.LeaderboardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaderboardService {

  private final LeaderboardRepository repository;

  public void recordAnswer(Long userId, String displayName, boolean correct) {
    LeaderboardEntry entry = repository.findById(userId)
        .orElseGet(() -> new LeaderboardEntry(userId, displayName));

    entry.setDisplayName(displayName);
    entry.setTotalAnswers(entry.getTotalAnswers() + 1);

    if (correct) {
      entry.setCorrectAnswers(entry.getCorrectAnswers() + 1);
    }

    repository.save(entry);
  }

  @Transactional(readOnly = true)
  public List<LeaderboardEntry> top10() {
    return repository.findTop10ByOrderByCorrectAnswersDescTotalAnswersAsc();
  }
}