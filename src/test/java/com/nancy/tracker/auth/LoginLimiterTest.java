package com.nancy.tracker.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LoginLimiterTest {

    private final LoginLimiter limiter = new LoginLimiter();

    private void fail(int times) {
        for (int i = 0; i < times; i++) {
            limiter.failed("a@example.com");
        }
    }

    @Test
    void blocksOnlyThatEmailAfterFiveFailures() {
        fail(4);
        assertFalse(limiter.isBlocked("a@example.com"));
        fail(1);
        assertTrue(limiter.isBlocked("A@example.com"));
        assertFalse(limiter.isBlocked("b@example.com"));
    }

    @Test
    void successfulLoginResetsTheCount() {
        fail(4);
        limiter.succeeded("a@example.com");
        fail(1);
        assertFalse(limiter.isBlocked("a@example.com"));
    }
}
