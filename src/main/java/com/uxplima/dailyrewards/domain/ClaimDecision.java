package com.uxplima.dailyrewards.domain;

import java.time.Duration;
import java.util.Objects;

public sealed interface ClaimDecision {

    record Available(int streak, int day, boolean streakReset) implements ClaimDecision {

        public Available {
            if (streak < 1) {
                throw new IllegalArgumentException("a streak starts at 1, got: " + streak);
            }
            if (day < 1) {
                throw new IllegalArgumentException("a day starts at 1, got: " + day);
            }
        }
    }

    record TooSoon(Duration remaining, int streak, int day) implements ClaimDecision {

        public TooSoon {
            Objects.requireNonNull(remaining, "remaining");
            if (remaining.isNegative()) {
                throw new IllegalArgumentException("a remaining time must not be negative, got: " + remaining);
            }
        }
    }
}
