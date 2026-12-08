package com.portfolio.focusflow.config;

import com.portfolio.focusflow.model.Goal;
import com.portfolio.focusflow.model.Task;
import com.portfolio.focusflow.repo.GoalRepository;
import com.portfolio.focusflow.repo.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final TaskRepository tasks;
    private final GoalRepository goals;

    @Override
    public void run(String... args) {
        if (tasks.count() > 0) return;

        Task t1 = new Task("Finish FocusFlow backend APIs");
        t1.setPriority(Task.Priority.HIGH);
        t1.setEstimatedPomodoros(4);
        t1.setDueDate(LocalDate.now().plusDays(1));

        Task t2 = new Task("Record demo video for portfolio");
        t2.setEstimatedPomodoros(2);

        tasks.save(t1);
        tasks.save(t2);

        goals.save(new Goal("2 focus sessions", Goal.Period.DAILY, 50));
        goals.save(new Goal("10 focus hours", Goal.Period.WEEKLY, 600));
    }
}
