package com.uxplima.dailyrewards.adapter.outbound;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.dailyrewards.application.port.RankSource;
import com.uxplima.uxmlib.hook.permission.LuckPermsHook;

public final class LuckPermsRankSource implements RankSource {

    private final LuckPermsHook luckPerms;
    private final Server server;

    public LuckPermsRankSource(LuckPermsHook luckPerms, Server server) {
        this.luckPerms = Objects.requireNonNull(luckPerms, "luckPerms");
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public Set<String> ranksOf(UUID player) {
        Objects.requireNonNull(player, "player");
        Player online = server.getPlayer(player);
        if (online == null) {
            return Set.of();
        }
        Set<String> held = new LinkedHashSet<>(luckPerms.groups(online));
        luckPerms.primaryGroup(online).ifPresent(held::add);
        return Set.copyOf(held);
    }
}
