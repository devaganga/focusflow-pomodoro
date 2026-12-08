package com.portfolio.focusflow.controller;

import com.portfolio.focusflow.repo.PomodoroSessionRepository;
import com.portfolio.focusflow.repo.TaskRepository;
import com.portfolio.focusflow.model.Task;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final PomodoroSessionRepository sessions;
    private final TaskRepository tasks;

    public record Stats(
            int focusMinutesToday,
            int focusMinutesThisWeek,
            int sessionsToday,
            int currentStreakDays,
            long tasksDone,
            long tasksOpen,
            Map<String, Integer> last7Days) {
    }

    @GetMapping
    public Stats stats() {
        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime tomorrow = today.plusDays(1).atStartOfDay();
        LocalDateTime weekStart = today.with(DayOfWeek.MONDAY).atStartOfDay();

        int todayMin = sessions.focusMinutesBetween(dayStart, tomorrow);
        int weekMin = sessions.focusMinutesBetween(weekStart, tomorrow);
        int sessionsToday = (int) sessions.findByStartedAtBetweenOrderByStartedAtDesc(dayStart, tomorrow)
                .stream().filter(s -> s.getType() == com.portfolio.focusflow.model.PomodoroSession.Type.FOCUS).count();

        return new Stats(
                todayMin,
                weekMin,
                sessionsToday,
                streak(),
                tasks.findByStatusOrderByCreatedAtDesc(Task.Status.DONE).size(),
                tasks.findAll().stream().filter(t -> t.getStatus() != Task.Status.DONE).count(),
                last7());
    }

    private int streak() {
        List<String> days = sessions.distinctFocusDays();
        LocalDate cursor = LocalDate.now();
        // Streak may include today or start from yesterday if today has none yet.
        if (!days.contains(cursor.toString())) cursor = cursor.minusDays(1);
        int streak = 0;
        while (days.contains(cursor.toString())) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private Map<String, Integer> last7() {
        LocalDate today = LocalDate.now();
        Map<String, Integer> map = new java.util.LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            map.put(d.toString(), sessions.focusMinutesBetween(d.atStartOfDay(), d.plusDays(1).atStartOfDay()));
        }
        return map;
    }
}
