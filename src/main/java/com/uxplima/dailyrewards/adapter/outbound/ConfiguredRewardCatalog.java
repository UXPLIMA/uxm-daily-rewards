package com.uxplima.dailyrewards.adapter.outbound;

import java.util.Objects;

import com.uxplima.dailyrewards.application.port.RewardCatalog;
import com.uxplima.dailyrewards.domain.ClaimRule;
import com.uxplima.dailyrewards.domain.RankLadder;
import com.uxplima.dailyrewards.domain.RewardCalendar;

public final class ConfiguredRewardCatalog implements RewardCatalog {

    private final PluginSettings settings;

    public ConfiguredRewardCatalog(PluginSettings settings) {
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public RewardCalendar calendar() {
        return settings.current().calendar();
    }

    @Override
    public ClaimRule rule() {
        return settings.current().rule();
    }

    @Override
    public RankLadder ranks() {
        return settings.current().ranks().ladder();
    }
}
