package com.uxplima.dailyrewards.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.dailyrewards.application.port.ClaimProgressRepository;
import com.uxplima.dailyrewards.application.port.RewardCatalog;
import com.uxplima.dailyrewards.domain.ClaimDecision;
import com.uxplima.dailyrewards.domain.ClaimProgress;
import com.uxplima.dailyrewards.domain.ClaimRule;
import com.uxplima.dailyrewards.domain.DayState;

public final class ReadClaimStatus {

    private final ClaimProgressRepository repository;
    private final RewardCatalog catalog;
    private final Clock clock;

    public ReadClaimStatus(ClaimProgressRepository repository, RewardCatalog catalog, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public record Status(int streak, int day, boolean available, Duration remaining, List<DayState> days) {

        public Status {
            Objects.requireNonNull(remaining, "remaining");
            days = List.copyOf(days);
        }
    }

    public Status run(UUID player) {
        Objects.requireNonNull(player, "player");

        Instant now = clock.instant();
        ClaimRule rule = catalog.rule();
        Optional<ClaimProgress> progress = repository.find(player);

        List<DayState> days = new ArrayList<>(rule.calendarLength());
        for (int day = 1; day <= rule.calendarLength(); day++) {
            days.add(rule.stateOf(day, progress, now));
        }

        int streak = progress.filter(last -> !rule.hasLapsed(last, now))
                .map(ClaimProgress::streak)
                .orElse(0);

        return switch (rule.decide(progress, now)) {
            case ClaimDecision.Available available -> new Status(streak, available.day(), true, Duration.ZERO, days);
            case ClaimDecision.TooSoon tooSoon -> new Status(streak, tooSoon.day(), false, tooSoon.remaining(), days);
        };
    }
}
