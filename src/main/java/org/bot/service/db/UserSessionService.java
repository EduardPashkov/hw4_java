package org.bot.service.db;

import lombok.RequiredArgsConstructor;
import org.bot.service.data.UserInfo;
import org.bot.service.db.data.BotUserSession;
import org.bot.service.db.repo.BotUserSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserSessionService {

  private final BotUserSessionRepository repository;

  public BotUserSession getOrCreate(UserInfo user) {
    return repository
        .findById(user.userId())
        .map(
            session -> {
              session.setChatId(user.chatId());
              session.setUsername(user.username());
              session.setFirstName(user.firstName());
              return repository.save(session);
            })
        .orElseGet(
            () ->
                repository.save(
                    new BotUserSession(
                        user.userId(), user.chatId(), user.username(), user.firstName())));
  }

  public BotUserSession get(Long userId) {
    return repository.findById(userId).orElse(null);
  }

  public void save(BotUserSession session) {
    repository.save(session);
  }
}
