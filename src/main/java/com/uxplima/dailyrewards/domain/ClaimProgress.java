package com.uxplima.dailyrewards.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ClaimProgress(UUID player, int streak, Instant claimedAt) {

    public ClaimProgress {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(claimedAt, "claimedAt");
        if (streak < 1) {
            throw new IllegalArgumentException("a streak starts at 1, got: " + streak);
        }
    }
}
