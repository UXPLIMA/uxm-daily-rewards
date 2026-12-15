package com.uxplima.dailyrewards.domain;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public record RankLadder(List<String> ranks) {

    public RankLadder {
        Objects.requireNonNull(ranks, "ranks");
        ranks = ranks.stream().map(rank -> rank.toLowerCase(Locale.ROOT)).toList();
        if (ranks.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("a rank id must not be blank");
        }
        if (ranks.size() != ranks.stream().distinct().count()) {
            throw new IllegalArgumentException("a rank id appears twice: " + ranks);
        }
    }

    public static RankLadder empty() {
        return new RankLadder(List.of());
    }

    public Optional<String> best(Collection<String> held) {
        Objects.requireNonNull(held, "held");
        List<String> lowered =
                held.stream().map(rank -> rank.toLowerCase(Locale.ROOT)).toList();

        Optional<String> best = Optional.empty();
        for (String rank : ranks) {
            if (lowered.contains(rank)) {
                best = Optional.of(rank);
            }
        }
        return best;
    }
}
