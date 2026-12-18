CREATE TABLE IF NOT EXISTS rate_limit_windows (
    bucket_key VARCHAR(512) PRIMARY KEY,
    expires_at TIMESTAMPTZ NOT NULL,
    request_count INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_rate_limit_windows_expires_at
    ON rate_limit_windows (expires_at);
