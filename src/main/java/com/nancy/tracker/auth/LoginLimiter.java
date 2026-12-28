package com.nancy.tracker.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class LoginLimiter {

    private static final int MAX_FAILURES = 5;
    private static final int MAX_TRACKED = 10_000;
    private static final Duration LOCK_TIME = Duration.ofMinutes(15);

    private record Attempts(int failures, Instant last) {
    }

    private final Map<String, Attempts> attempts = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Attempts> eldest) {
            return size() > MAX_TRACKED;
        }
    };

    synchronized boolean isBlocked(String email) {
        Attempts found = attempts.get(key(email));
        if (found == null) {
            return false;
        }
        if (found.last().plus(LOCK_TIME).isBefore(Instant.now())) {
            attempts.remove(key(email));
            return false;
        }
        return found.failures() >= MAX_FAILURES;
    }

    synchronized void failed(String email) {
        if (email == null || email.length() > 255 || isBlocked(email)) {
            return;
        }
        Attempts found = attempts.get(key(email));
        int failures = found == null ? 1 : found.failures() + 1;
        attempts.put(key(email), new Attempts(failures, Instant.now()));
    }

    synchronized void succeeded(String email) {
        attempts.remove(key(email));
    }

    private String key(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
