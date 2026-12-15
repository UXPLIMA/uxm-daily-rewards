package com.uxplima.dailyrewards.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record ClaimRule(Duration window, Duration grace, int calendarLength) {

    public ClaimRule {
        Objects.requireNonNull(window, "window");
        Objects.requireNonNull(grace, "grace");
        if (window.isZero() || window.isNegative()) {
            throw new IllegalArgumentException("the claim window must be positive, got: " + window);
        }
        if (grace.isNegative()) {
            throw new IllegalArgumentException("the grace must not be negative, got: " + grace);
        }
        if (calendarLength < 1) {
            throw new IllegalArgumentException("a calendar has at least one day, got: " + calendarLength);
        }
    }

    public ClaimDecision decide(Optional<ClaimProgress> progress, Instant now) {
        Objects.requireNonNull(progress, "progress");
        Objects.requireNonNull(now, "now");

        if (progress.isEmpty()) {
            return new ClaimDecision.Available(1, 1, false);
        }
        ClaimProgress last = progress.get();
        Duration elapsed = Duration.between(last.claimedAt(), now);

        if (elapsed.compareTo(window) < 0) {
            return new ClaimDecision.TooSoon(remainingOf(elapsed), last.streak(), dayOf(last.streak()));
        }
        if (hasLapsed(last, now)) {
            return new ClaimDecision.Available(1, 1, true);
        }
        int next = nextStreak(last.streak());
        return new ClaimDecision.Available(next, dayOf(next), false);
    }

    public ClaimProgress apply(UUID player, ClaimDecision.Available available, Instant now) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(available, "available");
        Objects.requireNonNull(now, "now");
        return new ClaimProgress(player, available.streak(), now);
    }

    public boolean hasLapsed(ClaimProgress progress, Instant now) {
        Objects.requireNonNull(progress, "progress");
        Objects.requireNonNull(now, "now");
        return Duration.between(progress.claimedAt(), now).compareTo(window.plus(grace)) >= 0;
    }

    public DayState stateOf(int day, Optional<ClaimProgress> progress, Instant now) {
        Objects.requireNonNull(progress, "progress");
        Objects.requireNonNull(now, "now");
        if (day < 1 || day > calendarLength) {
            throw new IllegalArgumentException("day " + day + " is outside a calendar of " + calendarLength);
        }

        return switch (decide(progress, now)) {
            case ClaimDecision.Available available when available.day() == day -> DayState.CLAIMABLE;
            case ClaimDecision.Available ignored -> settled(day, progress, now);
            case ClaimDecision.TooSoon ignored -> waiting(day, progress, now);
        };
    }

    public int dayOf(int streak) {
        if (streak < 1) {
            throw new IllegalArgumentException("a streak starts at 1, got: " + streak);
        }
        return Math.floorMod(streak - 1, calendarLength) + 1;
    }

    private DayState waiting(int day, Optional<ClaimProgress> progress, Instant now) {
        DayState settled = settled(day, progress, now);
        if (settled != DayState.LOCKED) {
            return settled;
        }
        return progress.filter(last -> !hasLapsed(last, now))
                .filter(last -> day == dayOf(last.streak() + 1))
                .map(last -> DayState.WAITING)
                .orElse(DayState.LOCKED);
    }

    private DayState settled(int day, Optional<ClaimProgress> progress, Instant now) {
        return progress.filter(last -> !hasLapsed(last, now))
                .filter(last -> day <= dayOf(last.streak()))
                .map(last -> DayState.CLAIMED)
                .orElse(DayState.LOCKED);
    }

    private Duration remainingOf(Duration elapsed) {
        Duration remaining = window.minus(elapsed);
        return remaining.compareTo(window) > 0 ? window : remaining;
    }

    private static int nextStreak(int streak) {
        return streak == Integer.MAX_VALUE ? streak : streak + 1;
    }
}
