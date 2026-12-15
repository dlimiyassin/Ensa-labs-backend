package com.ensa.labs.zBase.security.service.impl;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRateLimiterTest {

    private static final class MovableClock extends Clock {
        private Instant now = Instant.parse("2026-12-15T10:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    @Test
    void blocksAnAddressAfterTooManyFailuresOnAnyAccounts() {
        MovableClock clock = new MovableClock();
        LoginRateLimiter limiter = new LoginRateLimiter(clock);
        for (int i = 0; i < LoginRateLimiter.LIMIT - 1; i++) limiter.failed("203.0.113.7");
        assertThat(limiter.blocked("203.0.113.7")).isFalse();
        limiter.failed("203.0.113.7");
        assertThat(limiter.blocked("203.0.113.7")).isTrue();
        assertThat(limiter.blocked("203.0.113.8")).as("other addresses are not affected").isFalse();
        clock.advance(LoginRateLimiter.BLOCK);
        assertThat(limiter.blocked("203.0.113.7")).isFalse();
    }

    @Test
    void failuresOutsideTheWindowDoNotCount() {
        MovableClock clock = new MovableClock();
        LoginRateLimiter limiter = new LoginRateLimiter(clock);
        for (int i = 0; i < LoginRateLimiter.LIMIT - 1; i++) limiter.failed("203.0.113.7");
        clock.advance(LoginRateLimiter.WINDOW.plusSeconds(1));
        limiter.failed("203.0.113.7");
        assertThat(limiter.blocked("203.0.113.7")).isFalse();
    }
}
