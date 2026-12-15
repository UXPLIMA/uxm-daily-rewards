package com.uxplima.dailyrewards.adapter.inbound;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.uxplima.dailyrewards.application.GrantDay;
import com.uxplima.dailyrewards.application.ReadClaimStatus;
import com.uxplima.dailyrewards.application.ResetProgress;
import com.uxplima.dailyrewards.application.ResolveRank;
import com.uxplima.dailyrewards.application.message.Keys;
import com.uxplima.dailyrewards.application.port.RewardActionRunner;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class RewardAdministration {

    private final Server server;
    private final Scheduler scheduler;
    private final Messages messages;
    private final ResetProgress resetProgress;
    private final GrantDay grantDay;
    private final ReadClaimStatus status;
    private final ResolveRank resolveRank;
    private final RewardActionRunner actions;

    public RewardAdministration(
            Server server,
            Scheduler scheduler,
            Messages messages,
            ResetProgress resetProgress,
            GrantDay grantDay,
            ReadClaimStatus status,
            ResolveRank resolveRank,
            RewardActionRunner actions) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.resetProgress = Objects.requireNonNull(resetProgress, "resetProgress");
        this.grantDay = Objects.requireNonNull(grantDay, "grantDay");
        this.status = Objects.requireNonNull(status, "status");
        this.resolveRank = Objects.requireNonNull(resolveRank, "resolveRank");
        this.actions = Objects.requireNonNull(actions, "actions");
    }

    public void reset(CommandSender operator, String name) {
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(name, "name");

        Optional<UUID> target = idOf(name);
        if (target.isEmpty()) {
            messages.send(operator, Keys.PLAYER_OFFLINE, Text.placeholder("player", name));
            return;
        }
        scheduler.async(() -> {
            boolean removed = resetProgress.run(target.get());
            scheduler.global(() -> messages.send(
                    operator, removed ? Keys.RESET_DONE : Keys.RESET_NOTHING, Text.placeholder("player", name)));
        });
    }

    public void grant(CommandSender operator, Player target, int day) {
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(target, "target");

        Optional<String> rank = resolveRank.run(target.getUniqueId());
        switch (grantDay.run(day, rank)) {
            case GrantDay.Outcome.NoSuchDay missing ->
                messages.send(
                        operator,
                        Keys.GRANT_NO_SUCH_DAY,
                        Text.placeholder("day", String.valueOf(missing.day())),
                        Text.placeholder("length", String.valueOf(missing.length())));
            case GrantDay.Outcome.Granted granted ->
                scheduler.async(() -> {
                    int streak = status.run(target.getUniqueId()).streak();
                    scheduler.entity(
                            target, () -> actions.run(target.getUniqueId(), granted.day(), streak, granted.actions()));
                    scheduler.global(() -> messages.send(
                            operator,
                            Keys.GRANTED,
                            Text.placeholder("day", String.valueOf(granted.day())),
                            Text.placeholder("player", target.getName())));
                });
        }
    }

    private Optional<UUID> idOf(String name) {
        Player online = server.getPlayerExact(name);
        if (online != null) {
            return Optional.of(online.getUniqueId());
        }
        OfflinePlayer cached = server.getOfflinePlayerIfCached(name);
        return Optional.ofNullable(cached).map(OfflinePlayer::getUniqueId);
    }
}
