package com.uxplima.dailyrewards.adapter.outbound;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.dailyrewards.application.port.ClaimProgressRepository;
import com.uxplima.dailyrewards.domain.ClaimProgress;
import org.slf4j.Logger;

public final class OnlineProgressMirror implements ClaimProgressRepository, Listener {

    private final ClaimProgressRepository stored;
    private final Logger logger;
    private final Map<UUID, ClaimProgress> mirror = new ConcurrentHashMap<>();

    public OnlineProgressMirror(ClaimProgressRepository stored, Logger logger) {
        this.stored = Objects.requireNonNull(stored, "stored");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public Optional<ClaimProgress> find(UUID player) {
        Objects.requireNonNull(player, "player");
        Optional<ClaimProgress> found = stored.find(player);
        found.ifPresentOrElse(progress -> mirror.put(player, progress), () -> mirror.remove(player));
        return found;
    }

    @Override
    public void save(ClaimProgress progress) {
        Objects.requireNonNull(progress, "progress");
        stored.save(progress);
        mirror.put(progress.player(), progress);
    }

    @Override
    public boolean delete(UUID player) {
        Objects.requireNonNull(player, "player");
        boolean removed = stored.delete(player);
        mirror.remove(player);
        return removed;
    }

    public ClaimProgressRepository cached() {
        return new Cached();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        try {
            find(event.getUniqueId());
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the claim of {}", event.getUniqueId(), readFailed);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        mirror.remove(event.getPlayer().getUniqueId());
    }

    private final class Cached implements ClaimProgressRepository {

        @Override
        public Optional<ClaimProgress> find(UUID player) {
            Objects.requireNonNull(player, "player");
            return Optional.ofNullable(mirror.get(player));
        }

        @Override
        public void save(ClaimProgress progress) {
            OnlineProgressMirror.this.save(progress);
        }

        @Override
        public boolean delete(UUID player) {
            return OnlineProgressMirror.this.delete(player);
        }
    }
}
