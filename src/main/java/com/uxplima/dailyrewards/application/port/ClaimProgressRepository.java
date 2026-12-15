package com.uxplima.dailyrewards.application.port;

import java.util.Optional;
import java.util.UUID;

import com.uxplima.dailyrewards.domain.ClaimProgress;

public interface ClaimProgressRepository {

    Optional<ClaimProgress> find(UUID player);

    void save(ClaimProgress progress);

    boolean delete(UUID player);
}
