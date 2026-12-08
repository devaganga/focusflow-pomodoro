package com.portfolio.focusflow.repo;

import com.portfolio.focusflow.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalRepository extends JpaRepository<Goal, Long> {
}
