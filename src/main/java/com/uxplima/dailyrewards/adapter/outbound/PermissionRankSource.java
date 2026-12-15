package com.uxplima.dailyrewards.adapter.outbound;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.dailyrewards.application.port.RankSource;

public final class PermissionRankSource implements RankSource {

    private final Server server;
    private final PluginSettings settings;

    public PermissionRankSource(Server server, PluginSettings settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public Set<String> ranksOf(UUID player) {
        Objects.requireNonNull(player, "player");
        Player online = server.getPlayer(player);
        if (online == null) {
            return Set.of();
        }
        PluginSettings.Ranks ranks = settings.current().ranks();

        Set<String> held = new LinkedHashSet<>();
        for (String rank : ranks.ladder().ranks()) {
            if (online.hasPermission(ranks.permissionPrefix() + rank)) {
                held.add(rank);
            }
        }
        return Set.copyOf(held);
    }
}
