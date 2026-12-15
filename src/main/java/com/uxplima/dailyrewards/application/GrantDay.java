package com.uxplima.dailyrewards.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.dailyrewards.application.port.RewardCatalog;
import com.uxplima.dailyrewards.domain.RewardDay;

public final class GrantDay {

    private final RewardCatalog catalog;

    public GrantDay(RewardCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public sealed interface Outcome {

        record Granted(int day, List<String> actions) implements Outcome {

            public Granted {
                actions = List.copyOf(actions);
            }
        }

        record NoSuchDay(int day, int length) implements Outcome {}
    }

    public Outcome run(int day, Optional<String> rank) {
        Objects.requireNonNull(rank, "rank");

        Optional<RewardDay> found = catalog.calendar().day(day);
        return found.<Outcome>map(reward -> new Outcome.Granted(day, reward.rewardFor(rank)))
                .orElseGet(() -> new Outcome.NoSuchDay(day, catalog.calendar().length()));
    }
}
