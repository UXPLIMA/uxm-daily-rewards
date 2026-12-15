package com.uxplima.dailyrewards.domain;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public record RewardCalendar(int length, Map<Integer, RewardDay> days) {

    public RewardCalendar {
        Objects.requireNonNull(days, "days");
        if (length < 1) {
            throw new IllegalArgumentException("a calendar needs at least one day, got: " + length);
        }
        days = Map.copyOf(days);
        for (Map.Entry<Integer, RewardDay> entry : days.entrySet()) {
            int number = entry.getKey();
            if (number < 1 || number > length) {
                throw new IllegalArgumentException("day " + number + " is outside a calendar of " + length);
            }
            if (entry.getValue().number() != number) {
                throw new IllegalArgumentException("day " + number + " holds the definition of day "
                        + entry.getValue().number());
            }
        }
    }

    public Optional<RewardDay> day(int number) {
        return Optional.ofNullable(days.get(number));
    }
}
