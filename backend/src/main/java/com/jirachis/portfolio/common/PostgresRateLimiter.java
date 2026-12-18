package com.jirachis.portfolio.common;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;

@Component
@ConditionalOnProperty(
        name = "app.rate-limit.distributed",
        havingValue = "true"
)
public class PostgresRateLimiter implements RateLimiter {

    private final JdbcTemplate jdbcTemplate;

    public PostgresRateLimiter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate);
    }

    @Override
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

        long durationMillis = duration.toMillis();
        Integer count = jdbcTemplate.queryForObject(
                """
                INSERT INTO rate_limit_windows (bucket_key, expires_at, request_count)
                VALUES (?, clock_timestamp() + (? * INTERVAL '1 millisecond'), 1)
                ON CONFLICT (bucket_key) DO UPDATE
                SET request_count = CASE
                        WHEN rate_limit_windows.expires_at <= clock_timestamp() THEN 1
                        ELSE rate_limit_windows.request_count + 1
                    END,
                    expires_at = CASE
                        WHEN rate_limit_windows.expires_at <= clock_timestamp()
                            THEN clock_timestamp() + (? * INTERVAL '1 millisecond')
                        ELSE rate_limit_windows.expires_at
                    END
                RETURNING request_count
                """,
                Integer.class,
                key,
                durationMillis,
                durationMillis
        );

        jdbcTemplate.update(
                "DELETE FROM rate_limit_windows WHERE expires_at <= clock_timestamp()"
        );

        return count != null && count <= limit;
    }
}
