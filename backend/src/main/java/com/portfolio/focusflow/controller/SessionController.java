package com.portfolio.focusflow.controller;

import com.portfolio.focusflow.model.PomodoroSession;
import com.portfolio.focusflow.model.Task;
import com.portfolio.focusflow.repo.PomodoroSessionRepository;
import com.portfolio.focusflow.repo.TaskRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final PomodoroSessionRepository sessions;
    private final TaskRepository tasks;

    public record SessionRequest(
            Long taskId,
            PomodoroSession.Type type,
            @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startedAt,
            @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endedAt) {
    }

    @GetMapping
    public List<PomodoroSession> list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDateTime f = (from != null ? from : LocalDate.now().minusDays(30)).atStartOfDay();
        LocalDateTime t = (to != null ? to.plusDays(1) : LocalDate.now().plusDays(1)).atStartOfDay();
        return sessions.findByStartedAtBetweenOrderByStartedAtDesc(f, t);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PomodoroSession log(@RequestBody SessionRequest req) {
        if (!req.endedAt().isAfter(req.startedAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endedAt must be after startedAt");
        }
        PomodoroSession s = new PomodoroSession();
        s.setStartedAt(req.startedAt());
        s.setEndedAt(req.endedAt());
        s.setMinutes((int) Math.max(1, Duration.between(req.startedAt(), req.endedAt()).toMinutes()));
        s.setType(req.type() != null ? req.type() : PomodoroSession.Type.FOCUS);

        if (req.taskId() != null) {
            Task task = tasks.findById(req.taskId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
            s.setTask(task);
            if (s.getType() == PomodoroSession.Type.FOCUS) {
                task.setCompletedPomodoros(task.getCompletedPomodoros() + 1);
                tasks.save(task);
            }
        }
        return sessions.save(s);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sessions.deleteById(id);
    }
}
