package org.bot.service.db.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bot_user_session")
@Getter
@Setter
@NoArgsConstructor
public class BotUserSession {

  @Id
  private Long userId;

  private Long chatId;
  private String username;
  private String firstName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private FlowState state = FlowState.NONE;

  @Column(columnDefinition = "TEXT")
  private String currentQuizJson;

  public BotUserSession(Long userId, Long chatId, String username, String firstName) {
    this.userId = userId;
    this.chatId = chatId;
    this.username = username;
    this.firstName = firstName;
    this.state = FlowState.NONE;
  }
}