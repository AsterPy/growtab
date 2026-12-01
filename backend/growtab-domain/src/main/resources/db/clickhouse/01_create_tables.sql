CREATE TABLE IF NOT EXISTS activity_logs
(
    user_id        UUID,
    packet_id      UUID,
    domain         LowCardinality(String),
    active_seconds UInt16,
    clicks_count   UInt16,
    scroll_pixels  UInt32,
    points_earned  UInt16,
    period_start   DateTime('UTC'),
    period_end     DateTime('UTC'),
    timestamp      DateTime('UTC') DEFAULT now()
)
ENGINE = MergeTree()
PARTITION BY toYYYYMM(timestamp)
ORDER BY (user_id, timestamp)
TTL timestamp + INTERVAL 1 MONTH;

CREATE TABLE IF NOT EXISTS daily_activity_summaries
(
    user_id              UUID,
    date                 Date,
    total_active_seconds UInt32 DEFAULT 0,
    total_clicks         UInt32 DEFAULT 0,
    total_scroll_pixels  UInt64 DEFAULT 0,
    total_points_earned  UInt32 DEFAULT 0,
    top_domains          Map(String, UInt32),
    created_at           DateTime('UTC') DEFAULT now()
)
ENGINE = ReplacingMergeTree(created_at)
ORDER BY (user_id, date);
