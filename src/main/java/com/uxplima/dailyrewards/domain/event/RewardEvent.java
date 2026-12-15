package com.uxplima.dailyrewards.domain.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public sealed interface RewardEvent {

    record DayClaimed(UUID player, int day, int streak, boolean streakReset, Instant at) implements RewardEvent {

        public DayClaimed {
            Objects.requireNonNull(player, "player");
            Objects.requireNonNull(at, "at");
            if (day < 1) {
                throw new IllegalArgumentException("a day starts at 1, got: " + day);
            }
            if (streak < 1) {
                throw new IllegalArgumentException("a streak starts at 1, got: " + streak);
            }
        }
    }
}
