package com.uxplima.dailyrewards.bootstrap;

import org.bukkit.plugin.java.JavaPlugin;

import org.bstats.bukkit.Metrics;
import org.jspecify.annotations.Nullable;

public class DailyRewardsPlugin extends JavaPlugin {

    private static final int METRICS_ID = 34240;

    private @Nullable PluginModule module;

    @Override
    public void onEnable() {
        PluginModule built = new PluginModule(this);
        built.wire();
        this.module = built;
        startMetrics();
    }

    @Override
    public void onDisable() {
        if (module != null) {
            module.shutdown();
        }
    }

    private void startMetrics() {
        if (METRICS_ID <= 0) {
            return;
        }
        new Metrics(this, METRICS_ID);
    }
}
