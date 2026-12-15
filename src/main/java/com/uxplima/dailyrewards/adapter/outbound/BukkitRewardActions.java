package com.uxplima.dailyrewards.adapter.outbound;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.MiniMessage;

import com.uxplima.dailyrewards.application.port.RewardActionRunner;
import com.uxplima.uxmlib.condition.ItemStore;
import com.uxplima.uxmlib.condition.Wallet;
import com.uxplima.uxmlib.condition.action.ActionContext;
import com.uxplima.uxmlib.condition.action.ActionList;
import com.uxplima.uxmlib.condition.action.NameFill;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import org.slf4j.Logger;

public final class BukkitRewardActions implements RewardActionRunner {

    private static final String DAY_TOKEN = "%day%";
    private static final String STREAK_TOKEN = "%streak%";

    private final Server server;
    private final Scheduler scheduler;
    private final Wallet wallet;
    private final Logger logger;
    private final Messages messages;
    private final Styler styler;

    public BukkitRewardActions(
            Server server, Scheduler scheduler, Wallet wallet, Logger logger, Messages messages, Styler styler) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.wallet = Objects.requireNonNull(wallet, "wallet");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
    }

    @Override
    public void run(UUID playerId, int day, int streak, List<String> actions) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(actions, "actions");

        Player player = server.getPlayer(playerId);
        if (player == null) {
            logger.warn("{} left before their reward ran. The claim stands, and day {} was not given.", playerId, day);
            return;
        }
        ActionContext context = contextFor(player, day, streak);
        for (String line : actions) {
            Optional<String> named = fill(line, player, day, streak);
            if (named.isEmpty()) {
                logger.warn(
                        "{} is not a name an account can have, so this reward line was skipped: {}",
                        player.getName(),
                        line);
                continue;
            }
            String filled = named.get();
            try {
                ActionList.parse(List.of(filled)).run(context);
            } catch (RuntimeException failed) {
                logger.warn("A reward action failed for {}: {}", player.getName(), filled, failed);
            }
        }
    }

    private ActionContext contextFor(Player player, int day, int streak) {
        return ActionContext.builder(Operands.standard())
                .player(player)
                .style(line -> styler.tokens(line, messages.localeOf(player)))
                .words(path -> MiniMessage.miniMessage()
                        .serialize(messages.render(
                                player,
                                MessageKey.of(path, path),
                                Text.placeholder("day", String.valueOf(day)),
                                Text.placeholder("streak", String.valueOf(streak)))))
                .perReader(
                        (each, path) -> MiniMessage.miniMessage()
                                .serialize(messages.render(
                                        each,
                                        MessageKey.of(path, path),
                                        Text.placeholder("day", String.valueOf(day)),
                                        Text.placeholder("streak", String.valueOf(streak)))),
                        (each, line) -> styler.tokens(line, messages.localeOf(each)))
                .itemStore(ItemStore.inventory())
                .broadcast(server)
                .wallet(wallet)
                .consoleSink(line -> scheduler.global(() -> server.dispatchCommand(server.getConsoleSender(), line)))
                .barShown((reader, bar) -> {})
                .playerSink(player::performCommand)
                .later(takesTheBarDown(player))
                .build();
    }

    private static Optional<String> fill(String text, Player player, int day, int streak) {
        return NameFill.into(text, player.getName())
                .map(named ->
                        named.replace(DAY_TOKEN, String.valueOf(day)).replace(STREAK_TOKEN, String.valueOf(streak)));
    }

    private BiConsumer<Duration, Runnable> takesTheBarDown(Player subject) {
        return (delay, what) -> scheduler.entityLater(subject, delay, what);
    }
}
