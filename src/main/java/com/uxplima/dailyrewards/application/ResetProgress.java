package com.uxplima.dailyrewards.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.dailyrewards.application.port.ClaimProgressRepository;

public final class ResetProgress {

    private final ClaimProgressRepository repository;

    public ResetProgress(ClaimProgressRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    public boolean run(UUID player) {
        Objects.requireNonNull(player, "player");
        return repository.delete(player);
    }
}
