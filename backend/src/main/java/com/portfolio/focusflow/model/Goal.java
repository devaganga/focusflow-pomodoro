package com.portfolio.focusflow.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "goals")
@Data
@NoArgsConstructor
public class Goal {

    public enum Period { DAILY, WEEKLY, MONTHLY }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    private Period period = Period.DAILY;

    /** Target number of focus minutes for the period. */
    private int targetMinutes = 50;

    private boolean done = false;

    /** The date this goal applies to (week goals use the week's Monday). */
    private LocalDate date = LocalDate.now();

    public Goal(String title, Period period, int targetMinutes) {
        this.title = title;
        this.period = period;
        this.targetMinutes = targetMinutes;
    }
}
