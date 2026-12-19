package org.bot.service.db.repo;

import org.bot.service.db.data.BotUserSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BotUserSessionRepository extends JpaRepository<BotUserSession, Long> {
}