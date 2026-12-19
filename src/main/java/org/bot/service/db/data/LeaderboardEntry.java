package org.bot.service.db.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "leaderboard")
@Getter
@Setter
@NoArgsConstructor
public class LeaderboardEntry {

  @Id
  private Long userId;

  private String displayName;

  private int correctAnswers;

  private int totalAnswers;

  public LeaderboardEntry(Long userId, String displayName) {
    this.userId = userId;
    this.displayName = displayName;
    this.correctAnswers = 0;
    this.totalAnswers = 0;
  }
}