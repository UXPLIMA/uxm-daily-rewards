package com.uxplima.dailyrewards.adapter.outbound;

import java.util.Locale;
import java.util.Objects;

import org.bukkit.OfflinePlayer;

import com.uxplima.dailyrewards.application.ReadClaimStatus;
import com.uxplima.uxmlib.common.Durations;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import org.jspecify.annotations.Nullable;

public final class DailyRewardsPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmdailyrewards";

    private static final String NOTHING = "";

    private final ReadClaimStatus status;

    public DailyRewardsPlaceholders(ReadClaimStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        if (player == null) {
            return null;
        }
        ReadClaimStatus.Status current = status.run(player.getUniqueId());

        return switch (parameter.toLowerCase(Locale.ROOT)) {
            case "streak" -> String.valueOf(current.streak());
            case "day" -> String.valueOf(current.day());
            case "available" -> String.valueOf(current.available());
            case "time_left" -> current.available() ? NOTHING : Durations.format(current.remaining());
            case "seconds_left" -> String.valueOf(current.remaining().toSeconds());
            default -> null;
        };
    }
}
