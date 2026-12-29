package com.mylian.growtab.domain.clickhouse;

public record UserActivityTotals(
        long totalPointsEarned,
        long totalActiveSeconds,
        long totalClicks,
        long totalScrollPixels
) {
    public static final UserActivityTotals ZERO = new UserActivityTotals(0, 0, 0, 0);
}