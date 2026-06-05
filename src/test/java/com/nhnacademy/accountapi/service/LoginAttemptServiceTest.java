package com.nhnacademy.accountapi.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LoginAttemptServiceTest {

    @Test
    @DisplayName("실패 횟수가 기준에 도달하면 로그인 ID를 임시 잠금 처리한다")
    void recordFailure_locksLoginId() {
        TestClock clock = new TestClock();
        LoginAttemptService service = new LoginAttemptService(3, Duration.ofMinutes(10), Duration.ofMinutes(5), clock);

        service.recordFailure("user");
        service.recordFailure("user");

        assertThat(service.isLocked("user")).isFalse();

        service.recordFailure("user");

        assertThat(service.isLocked("user")).isTrue();
    }

    @Test
    @DisplayName("로그인에 성공하면 실패 이력을 초기화한다")
    void recordSuccess_clearsFailures() {
        TestClock clock = new TestClock();
        LoginAttemptService service = new LoginAttemptService(2, Duration.ofMinutes(10), Duration.ofMinutes(5), clock);

        service.recordFailure("user");
        service.recordSuccess("user");
        service.recordFailure("user");

        assertThat(service.isLocked("user")).isFalse();
    }

    @Test
    @DisplayName("실패 집계 시간이 지나면 실패 횟수를 새로 집계한다")
    void recordFailure_resetsAfterFailureWindow() {
        TestClock clock = new TestClock();
        LoginAttemptService service = new LoginAttemptService(2, Duration.ofMinutes(10), Duration.ofMinutes(5), clock);

        service.recordFailure("user");
        clock.advance(Duration.ofMinutes(6));
        service.recordFailure("user");

        assertThat(service.isLocked("user")).isFalse();
    }

    @Test
    @DisplayName("임시 잠금 시간이 지나면 잠금 상태를 해제한다")
    void isLocked_unlocksAfterLockDuration() {
        TestClock clock = new TestClock();
        LoginAttemptService service = new LoginAttemptService(1, Duration.ofMinutes(10), Duration.ofMinutes(5), clock);

        service.recordFailure("user");

        assertThat(service.isLocked("user")).isTrue();

        clock.advance(Duration.ofMinutes(11));

        assertThat(service.isLocked("user")).isFalse();
    }

    private static class TestClock extends Clock {

        private Instant now = Instant.parse("2026-06-01T00:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }
    }
}
