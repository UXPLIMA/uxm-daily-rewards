package com.uxplima.dailyrewards.domain;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public record RewardDay(int number, DayIcon icon, List<String> reward, Map<String, List<String>> byRank) {

    public RewardDay {
        Objects.requireNonNull(icon, "icon");
        Objects.requireNonNull(reward, "reward");
        Objects.requireNonNull(byRank, "byRank");
        if (number < 1) {
            throw new IllegalArgumentException("a day number starts at 1, got: " + number);
        }
        reward = List.copyOf(reward);
        byRank = Map.copyOf(byRank);
    }

    public List<String> rewardFor(Optional<String> rank) {
        Objects.requireNonNull(rank, "rank");
        return rank.flatMap(id -> Optional.ofNullable(byRank.get(id))).orElse(reward);
    }
}
