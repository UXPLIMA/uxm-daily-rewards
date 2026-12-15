package com.uxplima.dailyrewards.adapter.inbound.command;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import com.uxplima.dailyrewards.adapter.inbound.RewardAdministration;
import com.uxplima.dailyrewards.adapter.outbound.PluginSettings;
import com.uxplima.dailyrewards.application.message.Keys;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = AdminCommand.KEY, fallbackName = "uxmdailyrewards", description = "Administer the plugin")
public final class AdminCommand {

    public static final String KEY = "uxmdailyrewards";

    private final PluginSettings settings;
    private final Messages messages;
    private final RewardAdministration administration;
    private final String version;

    private final Scheduler scheduler;
    private final Supplier<List<HealthCheck>> health;

    public AdminCommand(
            PluginSettings settings,
            Messages messages,
            RewardAdministration administration,
            String version,
            Scheduler scheduler,
            Supplier<List<HealthCheck>> health) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.administration = Objects.requireNonNull(administration, "administration");
        this.version = Objects.requireNonNull(version, "version");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.health = Objects.requireNonNull(health, "health");
    }

    @Subcommand("")
    @Permission("uxmdailyrewards.admin.version")
    public void root(Sender sender) {
        messages.send(sender.bukkit(), Keys.USAGE);
    }

    @FromConfig(value = "reload", fallbackName = "reload", description = "Read the configuration and the content again")
    @Permission("uxmdailyrewards.admin.reload")
    public void reload(Sender sender) {
        long startedAt = System.nanoTime();
        try {
            settings.reload();
        } catch (RuntimeException reloadFailed) {
            messages.send(sender.bukkit(), Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(sender.bukkit(), Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
    }

    @FromConfig(value = "version", fallbackName = "version", description = "Read the version this server runs")
    @Permission("uxmdailyrewards.admin.version")
    public void version(Sender sender) {
        messages.send(sender.bukkit(), Keys.VERSION, Text.placeholder("version", version));
    }

    @FromConfig(value = "reset", fallbackName = "reset", description = "Put a player back to nothing claimed")
    @Permission("uxmdailyrewards.admin.reset")
    public void reset(Sender sender, @Arg("player") @SuggestUsing(PlayerSuggestions.KEY) String player) {
        administration.reset(sender.bukkit(), player);
    }

    @FromConfig(
            value = "grant",
            fallbackName = "grant",
            description = "Give a player one day of the calendar without moving their progress")
    @Permission("uxmdailyrewards.admin.grant")
    public void grant(Sender sender, @Arg("player") Player player, @Arg(value = "day", min = 1) int day) {
        administration.grant(sender.bukkit(), player, day);
    }

    @FromConfig(
            value = "doctor",
            fallbackName = "doctor",
            description = "Say how this plugin is, in one line per thing that can be wrong")
    @Permission("uxmdailyrewards.admin.doctor")
    public void doctor(Sender sender) {
        messages.send(sender.bukkit(), Keys.DOCTOR_HEADER);
        scheduler.async(() -> say(sender, HealthReport.run(health.get())));
    }

    private void say(Sender sender, HealthReport report) {
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    sender.bukkit(),
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.placeholder("check", entry.name()),
                    Text.placeholder("said", entry.result().message()));
        }
        messages.send(sender.bukkit(), report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }
}
