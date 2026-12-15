package com.uxplima.dailyrewards.adapter.inbound;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.entity.Player;

import com.uxplima.dailyrewards.application.ClaimReward;
import com.uxplima.dailyrewards.application.ResolveRank;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class ClaimFlow {

    private final ClaimReward claimReward;
    private final ResolveRank resolveRank;
    private final ClaimPresenter presenter;
    private final Scheduler scheduler;

    public ClaimFlow(ClaimReward claimReward, ResolveRank resolveRank, ClaimPresenter presenter, Scheduler scheduler) {
        this.claimReward = Objects.requireNonNull(claimReward, "claimReward");
        this.resolveRank = Objects.requireNonNull(resolveRank, "resolveRank");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    public void claim(Player player) {
        claim(player, () -> {});
    }

    public void claim(Player player, Runnable afterwards) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(afterwards, "afterwards");
        Optional<String> rank = resolveRank.run(player.getUniqueId());

        scheduler.async(() -> {
            ClaimReward.Outcome outcome = claimReward.run(player.getUniqueId(), rank);
            scheduler.entity(player, () -> {
                presenter.present(player, outcome);
                afterwards.run();
            });
        });
    }
}
