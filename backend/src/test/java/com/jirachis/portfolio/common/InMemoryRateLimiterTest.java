
package com.jirachis.portfolio.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRateLimiterTest {

    private MutableClock clock;
    private InMemoryRateLimiter limiter;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-16T10:00:00Z"));
        limiter = new InMemoryRateLimiter(clock);
    }

    @Test
    void allowsRequestsUpToLimitAndRejectsAdditionalRequests() {
        assertTrue(limiter.allow("login:127.0.0.1", 2, Duration.ofMinutes(15)));
        assertTrue(limiter.allow("login:127.0.0.1", 2, Duration.ofMinutes(15)));
        assertFalse(limiter.allow("login:127.0.0.1", 2, Duration.ofMinutes(15)));
    }

    @Test
    void differentKeysHaveIndependentLimits() {
        assertTrue(limiter.allow("login:127.0.0.1", 1, Duration.ofMinutes(15)));
        assertTrue(limiter.allow("login:127.0.0.2", 1, Duration.ofMinutes(15)));

        assertFalse(limiter.allow("login:127.0.0.1", 1, Duration.ofMinutes(15)));
    }

    @Test
    void windowsWithDifferentDurationsExpireIndependently() {
        assertTrue(limiter.allow("login:127.0.0.1", 1, Duration.ofMinutes(15)));
        assertTrue(limiter.allow("contact:127.0.0.1", 1, Duration.ofHours(1)));

        clock.advance(Duration.ofMinutes(16));

        // Login's 15-minute window has expired.
        assertTrue(limiter.allow("login:127.0.0.1", 1, Duration.ofMinutes(15)));

        // Contact's one-hour window must still be active.
        assertFalse(limiter.allow("contact:127.0.0.1", 1, Duration.ofHours(1)));
    }

    @Test
    void allowsRequestsAgainAfterWindowExpires() {
        assertTrue(limiter.allow("login:127.0.0.1", 1, Duration.ofMinutes(15)));
        assertFalse(limiter.allow("login:127.0.0.1", 1, Duration.ofMinutes(15)));

        clock.advance(Duration.ofMinutes(15));

        assertTrue(limiter.allow("login:127.0.0.1", 1, Duration.ofMinutes(15)));
    }

    @Test
    void concurrentRequestsCannotExceedLimit() {
        int limit = 10;

        List<CompletableFuture<Boolean>> requests =
                java.util.stream.IntStream.range(0, 100)
                        .mapToObj(i -> CompletableFuture.supplyAsync(
                                () -> limiter.allow(
                                        "login:127.0.0.1",
                                        limit,
                                        Duration.ofMinutes(15)
                                )
                        ))
                        .toList();

        CompletableFuture.allOf(
                requests.toArray(CompletableFuture[]::new)
        ).join();

        long allowedCount = requests.stream()
                .filter(request -> request.join())
                .count();

        assertEquals(limit, allowedCount);
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(
                IllegalArgumentException.class,
                () -> limiter.allow("", 1, Duration.ofMinutes(1))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> limiter.allow("login:test", 0, Duration.ofMinutes(1))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> limiter.allow("login:test", 1, Duration.ZERO)
        );
    }

    private static class MutableClock extends Clock {

        private final AtomicReference<Instant> currentTime;

        private MutableClock(Instant initialTime) {
            this.currentTime = new AtomicReference<>(initialTime);
        }

        void advance(Duration duration) {
            currentTime.updateAndGet(time -> time.plus(duration));
        }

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
            return currentTime.get();
        }
    }
}
