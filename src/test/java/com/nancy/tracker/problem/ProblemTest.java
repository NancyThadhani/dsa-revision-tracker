package com.nancy.tracker.problem;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ProblemTest {

    private static final LocalDate SOLVED_ON = LocalDate.of(2026, 1, 1);

    private Problem newProblem() {
        return new Problem(1L, "Two Sum", null, Difficulty.EASY, SOLVED_ON);
    }

    @Test
    void firstRevisionIsOneDayAfterSolving() {
        assertEquals(LocalDate.of(2026, 1, 2), newProblem().getNextRevisionOn());
    }

    @Test
    void gapsGrowAndThenStayAtThirtyDays() {
        Problem problem = newProblem();
        for (int gap : new int[] {3, 7, 14, 30, 30}) {
            LocalDate today = problem.getNextRevisionOn();
            problem.markRevised(today);
            assertEquals(today.plusDays(gap), problem.getNextRevisionOn());
        }
    }

    @Test
    void lateRevisionCountsFromTheDayItWasDone() {
        Problem problem = newProblem();
        problem.markRevised(LocalDate.of(2026, 1, 10));
        assertEquals(LocalDate.of(2026, 1, 13), problem.getNextRevisionOn());
    }
}
