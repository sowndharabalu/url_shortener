--sequence for generating Base62 short code start with 6LAze
CREATE SEQUENCE IF NOT EXISTS short_code_seq START WITH 100000000 INCREMENT BY 1;

--table for urls
CREATE TABLE IF NOT EXISTS short_urls(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    short_code VARCHAR(30) NOT NULL,
    original_url TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NULL,
    click_count BIGINT NOT NULL DEFAULT 0,
    last_accessed_at TIMESTAMPTZ NULL,

    --create an unique constraint with index
    CONSTRAINT uk_urls_short_code UNIQUE(short_code),
    --check the custom length for urls
    CONSTRAINT chk_urls_original_url_length CHECK(char_length(original_url) <= 2048)
);

--table for click events
CREATE TABLE IF NOT EXISTS click_events(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    --short_urls foreign key with cascade delete
    short_url_id BIGINT NOT NULL REFERENCES short_urls(id) ON DELETE CASCADE,
    clicked_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    referrer VARCHAR(512),
    user_agent VARCHAR(512),
    --for 64 character hashed url(32 bytes by sha-256 and each byte takes two characters)
    ip_hash CHAR(64)
);

--index for click_events's foreign key and clicked_at timestamp
CREATE INDEX IF NOT EXISTS idx_click_events_url_time ON click_events(short_url_id, clicked_at DESC);