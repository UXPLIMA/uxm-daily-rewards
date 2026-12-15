package com.uxplima.dailyrewards.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.dailyrewards.application.port.ClaimProgressRepository;
import com.uxplima.dailyrewards.application.port.RewardCatalog;
import com.uxplima.dailyrewards.domain.ClaimDecision;
import com.uxplima.dailyrewards.domain.ClaimRule;
import com.uxplima.dailyrewards.domain.RewardDay;
import com.uxplima.dailyrewards.domain.event.RewardEvent;

public final class ClaimReward {

    private final ClaimProgressRepository repository;
    private final RewardCatalog catalog;
    private final Clock clock;

    private final Set<UUID> inFlight = ConcurrentHashMap.newKeySet();

    public ClaimReward(ClaimProgressRepository repository, RewardCatalog catalog, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public sealed interface Outcome {

        record Claimed(RewardEvent.DayClaimed fact, List<String> actions) implements Outcome {

            public Claimed {
                Objects.requireNonNull(fact, "fact");
                actions = List.copyOf(actions);
            }
        }

        record TooSoon(Duration remaining, int streak, int day) implements Outcome {

            public TooSoon {
                Objects.requireNonNull(remaining, "remaining");
            }
        }

        record NoSuchDay(int day) implements Outcome {}

        record NotStored(RuntimeException cause) implements Outcome {

            public NotStored {
                Objects.requireNonNull(cause, "cause");
            }
        }

        record AlreadyClaiming() implements Outcome {}
    }

    public Outcome run(UUID player, Optional<String> rank) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(rank, "rank");

        if (!inFlight.add(player)) {
            return new Outcome.AlreadyClaiming();
        }
        try {
            return claim(player, rank);
        } finally {
            inFlight.remove(player);
        }
    }

    private Outcome claim(UUID player, Optional<String> rank) {
        Instant now = clock.instant();
        ClaimRule rule = catalog.rule();

        return switch (rule.decide(repository.find(player), now)) {
            case ClaimDecision.TooSoon tooSoon ->
                new Outcome.TooSoon(tooSoon.remaining(), tooSoon.streak(), tooSoon.day());
            case ClaimDecision.Available available -> give(player, rank, rule, available, now);
        };
    }

    private Outcome give(
            UUID player, Optional<String> rank, ClaimRule rule, ClaimDecision.Available available, Instant now) {
        Optional<RewardDay> day = catalog.calendar().day(available.day());
        if (day.isEmpty()) {
            return new Outcome.NoSuchDay(available.day());
        }

        try {
            repository.save(rule.apply(player, available, now));
        } catch (RuntimeException writeFailed) {
            return new Outcome.NotStored(writeFailed);
        }

        RewardEvent.DayClaimed fact =
                new RewardEvent.DayClaimed(player, available.day(), available.streak(), available.streakReset(), now);
        return new Outcome.Claimed(fact, day.get().rewardFor(rank));
    }
}
