package com.nhnacademy.accountapi.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoginAttemptService {

    private final int maxFailedAttempts;
    private final Duration lockDuration;
    private final Duration failureWindow;
    private final Clock clock;
    private final ConcurrentMap<String, LoginAttempt> attempts = new ConcurrentHashMap<>();

    @Autowired
    public LoginAttemptService(
            @Value("${account.security.login.max-failed-attempts:5}") int maxFailedAttempts,
            @Value("${account.security.login.lock-duration:PT10M}") Duration lockDuration,
            @Value("${account.security.login.failure-window:PT10M}") Duration failureWindow) {
        this(maxFailedAttempts, lockDuration, failureWindow, Clock.systemUTC());
    }

    LoginAttemptService(int maxFailedAttempts, Duration lockDuration, Duration failureWindow, Clock clock) {
        if (maxFailedAttempts < 1) {
            throw new IllegalArgumentException("maxFailedAttempts는 1 이상이어야 합니다.");
        }
        if (lockDuration.isZero() || lockDuration.isNegative()) {
            throw new IllegalArgumentException("lockDuration은 0보다 커야 합니다.");
        }
        if (failureWindow.isZero() || failureWindow.isNegative()) {
            throw new IllegalArgumentException("failureWindow는 0보다 커야 합니다.");
        }

        this.maxFailedAttempts = maxFailedAttempts;
        this.lockDuration = lockDuration;
        this.failureWindow = failureWindow;
        this.clock = clock;
    }

    public boolean isLocked(String loginId) {
        String key = normalize(loginId);
        if (key.isEmpty()) {
            return false;
        }

        LoginAttempt attempt = attempts.get(key);
        if (attempt == null || attempt.lockedUntil() == null) {
            return false;
        }

        Instant now = clock.instant();
        if (now.isBefore(attempt.lockedUntil())) {
            return true;
        }

        attempts.remove(key, attempt);
        return false;
    }

    public void recordFailure(String loginId) {
        String key = normalize(loginId);
        if (key.isEmpty()) {
            return;
        }

        attempts.compute(key, (ignored, current) -> {
            Instant now = clock.instant();
            if (current != null && current.lockedUntil() != null && now.isBefore(current.lockedUntil())) {
                return current;
            }

            int failedAttempts = isWithinFailureWindow(current, now) ? current.failedAttempts() + 1 : 1;
            Instant lockedUntil = failedAttempts >= maxFailedAttempts ? now.plus(lockDuration) : null;

            return new LoginAttempt(failedAttempts, now, lockedUntil);
        });
    }

    public void recordSuccess(String loginId) {
        String key = normalize(loginId);
        if (!key.isEmpty()) {
            attempts.remove(key);
        }
    }

    private boolean isWithinFailureWindow(LoginAttempt current, Instant now) {
        return current != null && !now.isAfter(current.lastFailedAt().plus(failureWindow));
    }

    private String normalize(String loginId) {
        return loginId == null ? "" : loginId.trim();
    }

    private record LoginAttempt(int failedAttempts, Instant lastFailedAt, Instant lockedUntil) {
    }
}
