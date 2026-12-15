package com.uxplima.dailyrewards.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.dailyrewards.application.port.RankSource;
import com.uxplima.dailyrewards.application.port.RewardCatalog;

public final class ResolveRank {

    private final RankSource ranks;
    private final RewardCatalog catalog;

    public ResolveRank(RankSource ranks, RewardCatalog catalog) {
        this.ranks = Objects.requireNonNull(ranks, "ranks");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public Optional<String> run(UUID player) {
        Objects.requireNonNull(player, "player");
        return catalog.ranks().best(ranks.ranksOf(player));
    }
}
