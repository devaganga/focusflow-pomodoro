package com.portfolio.focusflow.controller;

import com.portfolio.focusflow.model.Goal;
import com.portfolio.focusflow.repo.GoalRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalRepository goals;

    public record GoalRequest(
            @NotBlank String title,
            Goal.Period period,
            Integer targetMinutes,
            LocalDate date) {
    }

    @GetMapping
    public List<Goal> list() {
        return goals.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Goal create(@Valid @RequestBody GoalRequest req) {
        Goal g = new Goal(req.title(),
                req.period() != null ? req.period() : Goal.Period.DAILY,
                req.targetMinutes() != null ? req.targetMinutes() : 50);
        if (req.date() != null) g.setDate(req.date());
        return goals.save(g);
    }

    @PatchMapping("/{id}/toggle")
    public Goal toggle(@PathVariable Long id) {
        Goal g = goals.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goal not found"));
        g.setDone(!g.isDone());
        return goals.save(g);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        goals.deleteById(id);
    }
}
