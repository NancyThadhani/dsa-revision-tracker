package com.nancy.tracker.problem;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "problems")
public class Problem {

    private static final int[] GAPS_IN_DAYS = {1, 3, 7, 14, 30};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String title;

    private String url;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty;

    @Column(name = "solved_on", nullable = false)
    private LocalDate solvedOn;

    @Column(name = "revision_stage", nullable = false)
    private int revisionStage;

    @Column(name = "next_revision_on", nullable = false)
    private LocalDate nextRevisionOn;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Problem() {
    }

    public Problem(Long userId, String title, String url, Difficulty difficulty, LocalDate solvedOn) {
        this.userId = userId;
        this.title = title;
        this.url = url;
        this.difficulty = difficulty;
        this.solvedOn = solvedOn;
        this.revisionStage = 0;
        this.nextRevisionOn = solvedOn.plusDays(GAPS_IN_DAYS[0]);
        this.createdAt = Instant.now();
    }

    public void markRevised(LocalDate today) {
        revisionStage = Math.min(revisionStage + 1, GAPS_IN_DAYS.length - 1);
        nextRevisionOn = today.plusDays(GAPS_IN_DAYS[revisionStage]);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public LocalDate getSolvedOn() {
        return solvedOn;
    }

    public int getRevisionStage() {
        return revisionStage;
    }

    public LocalDate getNextRevisionOn() {
        return nextRevisionOn;
    }
}
