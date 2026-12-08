package com.portfolio.focusflow.controller;

import com.portfolio.focusflow.model.Task;
import com.portfolio.focusflow.repo.TaskRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository tasks;

    public record TaskRequest(
            @NotBlank String title,
            Task.Status status,
            Task.Priority priority,
            Integer estimatedPomodoros,
            LocalDate dueDate) {
    }

    @GetMapping
    public List<Task> list(@RequestParam(required = false) Task.Status status) {
        return status == null ? tasks.findAll() : tasks.findByStatusOrderByCreatedAtDesc(status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody TaskRequest req) {
        Task t = new Task(req.title());
        apply(t, req);
        return tasks.save(t);
    }

    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @Valid @RequestBody TaskRequest req) {
        Task t = tasks.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        t.setTitle(req.title());
        apply(t, req);
        return tasks.save(t);
    }

    @PatchMapping("/{id}/status")
    public Task setStatus(@PathVariable Long id, @RequestParam Task.Status status) {
        Task t = tasks.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        t.setStatus(status);
        return tasks.save(t);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        tasks.deleteById(id);
    }

    private void apply(Task t, TaskRequest req) {
        if (req.status() != null) t.setStatus(req.status());
        if (req.priority() != null) t.setPriority(req.priority());
        if (req.estimatedPomodoros() != null) t.setEstimatedPomodoros(req.estimatedPomodoros());
        if (req.dueDate() != null) t.setDueDate(req.dueDate());
    }
}
