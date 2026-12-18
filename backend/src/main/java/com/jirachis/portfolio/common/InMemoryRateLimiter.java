
package com.jirachis.portfolio.common;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
        name = "app.rate-limit.distributed",
        havingValue = "false",
        matchIfMissing = true
)
public class InMemoryRateLimiter implements RateLimiter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final ConcurrentHashMap<String, Window> windows =
            new ConcurrentHashMap<>();

    private final Clock clock;

    public InMemoryRateLimiter() {
        this(Clock.systemUTC());
    }

    // Package-private constructor allows deterministic time-based tests.
    InMemoryRateLimiter(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public boolean allow(String key, int limit, Duration duration) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Rate-limit key must not be blank.");
        }

        if (limit < 1) {
            throw new IllegalArgumentException("Rate limit must be at least 1.");
        }

        if (duration == null || duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Duration must be positive.");
        }

        Instant now = clock.instant();
        Instant expiresAt = now.plus(duration);

        boolean[] allowed = {false};

        windows.compute(key, (ignored, current) -> {
            if (current == null || !now.isBefore(current.expiresAt())) {
                allowed[0] = true;
                return new Window(expiresAt, 1);
            }

            if (current.count() >= limit) {
                allowed[0] = false;
                return current;
            }

            allowed[0] = true;
            return new Window(current.expiresAt(), current.count() + 1);
        });

        cleanupExpiredWindows(now);

        return allowed[0];
    }

    private void cleanupExpiredWindows(Instant now) {
        if (windows.size() > CLEANUP_THRESHOLD) {
            windows.entrySet().removeIf(entry ->
                    !now.isBefore(entry.getValue().expiresAt())
            );
        }
    }

    private record Window(Instant expiresAt, int count) {
    }
}
