package com.uxplima.dailyrewards.adapter.inbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.dailyrewards.adapter.outbound.PluginSettings;
import com.uxplima.dailyrewards.application.ClaimReward;
import com.uxplima.dailyrewards.application.message.Keys;
import com.uxplima.dailyrewards.application.port.RewardActionRunner;
import com.uxplima.dailyrewards.domain.event.RewardEvent;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.slf4j.Logger;

public final class ClaimPresenter {

    private final Messages messages;
    private final RewardActionRunner actions;
    private final PluginSettings settings;
    private final Logger logger;

    public ClaimPresenter(Messages messages, RewardActionRunner actions, PluginSettings settings, Logger logger) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.actions = Objects.requireNonNull(actions, "actions");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public void present(Player player, ClaimReward.Outcome outcome) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(outcome, "outcome");

        switch (outcome) {
            case ClaimReward.Outcome.Claimed claimed -> reward(player, claimed);
            case ClaimReward.Outcome.TooSoon tooSoon ->
                messages.send(player, Keys.CLAIM_TOO_SOON, TimeText.of(tooSoon.remaining()));
            case ClaimReward.Outcome.NoSuchDay missing ->
                messages.send(player, Keys.CLAIM_NO_SUCH_DAY, Text.placeholder("day", String.valueOf(missing.day())));
            case ClaimReward.Outcome.NotStored notStored -> {
                logger.error("Cannot store the claim of {}", player.getName(), notStored.cause());
                messages.send(player, Keys.CLAIM_NOT_STORED);
            }
            case ClaimReward.Outcome.AlreadyClaiming ignored -> messages.send(player, Keys.CLAIM_IN_PROGRESS);
        }
    }

    private void reward(Player player, ClaimReward.Outcome.Claimed claimed) {
        RewardEvent.DayClaimed fact = claimed.fact();

        if (fact.streakReset()) {
            messages.send(player, Keys.CLAIM_STREAK_RESET, Text.placeholder("day", String.valueOf(fact.day())));
        }
        messages.send(
                player,
                Keys.CLAIMED,
                Text.placeholder("day", String.valueOf(fact.day())),
                Text.placeholder("streak", String.valueOf(fact.streak())));

        List<String> everything = new ArrayList<>(claimed.actions());
        everything.addAll(settings.current().celebration());
        actions.run(player.getUniqueId(), fact.day(), fact.streak(), everything);
    }
}
