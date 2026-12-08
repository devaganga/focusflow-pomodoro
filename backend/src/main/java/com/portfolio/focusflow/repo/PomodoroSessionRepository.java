package com.portfolio.focusflow.repo;

import com.portfolio.focusflow.model.PomodoroSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PomodoroSessionRepository extends JpaRepository<PomodoroSession, Long> {

    List<PomodoroSession> findByStartedAtBetweenOrderByStartedAtDesc(LocalDateTime from, LocalDateTime to);

    @Query("select coalesce(sum(s.minutes), 0) from PomodoroSession s " +
           "where s.type = 'FOCUS' and s.startedAt >= :from and s.startedAt < :to")
    int focusMinutesBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("select distinct function('formatdatetime', s.startedAt, 'yyyy-MM-dd') from PomodoroSession s " +
           "where s.type = 'FOCUS' order by 1 desc")
    List<String> distinctFocusDays();
}
