package org.bot.service.db.repo;

import org.bot.service.db.data.LeaderboardEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {

  List<LeaderboardEntry> findTop10ByOrderByCorrectAnswersDescTotalAnswersAsc();
}
