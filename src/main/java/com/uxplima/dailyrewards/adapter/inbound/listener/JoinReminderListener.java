package com.uxplima.dailyrewards.adapter.inbound.listener;

import java.util.List;
import java.util.Objects;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import com.uxplima.dailyrewards.adapter.outbound.PluginSettings;
import com.uxplima.dailyrewards.application.ReadClaimStatus;
import com.uxplima.dailyrewards.application.port.RewardActionRunner;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.slf4j.Logger;

public final class JoinReminderListener implements Listener {

    private final PluginSettings settings;
    private final ReadClaimStatus status;
    private final RewardActionRunner actions;
    private final Scheduler scheduler;
    private final Logger logger;

    public JoinReminderListener(
            PluginSettings settings,
            ReadClaimStatus status,
            RewardActionRunner actions,
            Scheduler scheduler,
            Logger logger) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.status = Objects.requireNonNull(status, "status");
        this.actions = Objects.requireNonNull(actions, "actions");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        PluginSettings.Reminder reminder = settings.current().reminder();
        if (!reminder.enabled()) {
            return;
        }
        Player player = event.getPlayer();

        scheduler.asyncLater(reminder.delay(), () -> {
            if (!player.isOnline()) {
                return;
            }
            readAndRemind(player, reminder);
        });
    }

    private void readAndRemind(Player player, PluginSettings.Reminder reminder) {
        ReadClaimStatus.Status snapshot;
        try {
            snapshot = status.run(player.getUniqueId());
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the reward status of {}", player.getName(), readFailed);
            return;
        }
        if (!snapshot.available()) {
            return;
        }
        scheduler.entity(player, () -> remind(player, reminder, snapshot));
    }

    private void remind(Player player, PluginSettings.Reminder reminder, ReadClaimStatus.Status snapshot) {
        List<String> lines = reminder.actions();
        if (!lines.isEmpty()) {
            actions.run(player.getUniqueId(), snapshot.day(), snapshot.streak(), lines);
        }
    }
}
