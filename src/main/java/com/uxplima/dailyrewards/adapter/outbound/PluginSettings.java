package com.uxplima.dailyrewards.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

import com.uxplima.dailyrewards.application.message.Keys;
import com.uxplima.dailyrewards.domain.ActionParse;
import com.uxplima.dailyrewards.domain.ClaimRule;
import com.uxplima.dailyrewards.domain.RankLadder;
import com.uxplima.dailyrewards.domain.RewardActions;
import com.uxplima.dailyrewards.domain.RewardCalendar;
import com.uxplima.uxmlib.common.Durations;
import com.uxplima.uxmlib.condition.action.ActionCostException;
import com.uxplima.uxmlib.condition.action.ActionList;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;

public final class PluginSettings {

    private static final String DEFAULT_WINDOW = "24h";
    private static final String DEFAULT_GRACE = "24h";
    private static final int DEFAULT_LENGTH = 28;

    public enum RankMode {
        AUTO,

        LUCKPERMS,

        PERMISSION
    }

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources);
    }

    public record Ranks(RankLadder ladder, RankMode mode, String permissionPrefix) {

        public Ranks {
            Objects.requireNonNull(ladder, "ladder");
            Objects.requireNonNull(mode, "mode");
            Objects.requireNonNull(permissionPrefix, "permissionPrefix");
        }
    }

    public record Reminder(boolean enabled, Duration delay, List<String> actions) {

        public Reminder {
            Objects.requireNonNull(delay, "delay");
            if (delay.isNegative()) {
                throw new IllegalArgumentException("a reminder timing must not be negative");
            }
            actions = List.copyOf(Objects.requireNonNull(actions, "actions"));
        }
    }

    public record Economy(java.time.Duration treasuryWait) {

        public Economy {
            Objects.requireNonNull(treasuryWait, "treasuryWait");
            if (treasuryWait.isZero() || treasuryWait.isNegative()) {
                throw new IllegalArgumentException("economy.treasury-wait-ms must be positive, got: " + treasuryWait);
            }
        }
    }

    public record Snapshot(
            LanguageSettings language,
            StorageSettings storage,
            Economy economy,
            ClaimRule rule,
            RewardCalendar calendar,
            Ranks ranks,
            Reminder reminder,
            List<String> celebration) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(economy, "economy");
            Objects.requireNonNull(rule, "rule");
            Objects.requireNonNull(calendar, "calendar");
            Objects.requireNonNull(ranks, "ranks");
            Objects.requireNonNull(reminder, "reminder");
            celebration = List.copyOf(celebration);
            if (rule.calendarLength() != calendar.length()) {
                throw new IllegalArgumentException("the rule wraps at " + rule.calendarLength()
                        + " but the calendar is " + calendar.length() + " days long");
            }
        }
    }

    private final Path file;
    private final Path dataFolder;
    private final Consumer<String> problems;

    private volatile Snapshot current;

    public PluginSettings(Path file, Path dataFolder, Consumer<String> problems) {
        this.file = Objects.requireNonNull(file, "file");
        this.dataFolder = Objects.requireNonNull(dataFolder, "dataFolder");
        this.problems = Objects.requireNonNull(problems, "problems");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);

        int length = Math.max(1, config.getInt("calendar.length", DEFAULT_LENGTH));
        RewardCalendar calendar = CalendarFiles.load(dataFolder.resolve("days"), length, problems);
        ClaimRule rule = new ClaimRule(
                span(config, "claim.window", DEFAULT_WINDOW), span(config, "claim.grace", DEFAULT_GRACE), length);

        return new Snapshot(
                language(config),
                storage(config),
                economy(config),
                rule,
                calendar,
                ranks(config),
                reminder(config),
                actions(config, "celebration.actions"));
    }

    private Economy economy(HoconConfig config) {
        return new Economy(java.time.Duration.ofMillis(config.getLong("economy.treasury-wait-ms", 250L)));
    }

    private static StorageSettings storage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "dailyrewards.db", "uxmdailyrewards_");
    }

    private Ranks ranks(HoconConfig config) {
        return new Ranks(
                new RankLadder(config.getList("ranks.ladder", String.class)),
                mode(config.getString("ranks.source", "auto")),
                config.getString("ranks.permission-prefix", "uxmdailyrewards.rank."));
    }

    private RankMode mode(String named) {
        try {
            return RankMode.valueOf(named.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            problems.accept("ranks.source names '" + named + "', which is not auto, luckperms or permission");
            return RankMode.AUTO;
        } catch (ActionCostException unaffordable) {
            problems.accept("ranks.source names '" + named + "', which is not auto, luckperms or permission");
            return RankMode.AUTO;
        }
    }

    private Reminder reminder(HoconConfig config) {
        return new Reminder(
                config.getBoolean("reminder.enabled", true),
                span(config, "reminder.delay", "5s"),
                reminderActions(config));
    }

    private List<String> reminderActions(HoconConfig config) {
        if (!config.nodeAt("reminder", "effects").virtual()) {
            return actions(config, "reminder.effects");
        }
        List<String> folded = new ArrayList<>();
        if (config.getBoolean("reminder.title", true)) {
            folded.add("[subtitle] @%s | @%s %s %s %s"
                    .formatted(
                            Keys.REMINDER_TITLE.path(),
                            Keys.REMINDER_SUBTITLE.path(),
                            seconds(span(config, "reminder.fade-in", "500ms")),
                            seconds(span(config, "reminder.stay", "3s")),
                            seconds(span(config, "reminder.fade-out", "500ms"))));
        }
        if (config.getBoolean("reminder.action-bar", true)) {
            folded.add("[actionbar] @" + Keys.REMINDER_ACTION_BAR.path());
        }
        folded.addAll(actions(config, "reminder.actions"));
        return List.copyOf(folded);
    }

    private static String seconds(Duration duration) {
        return String.valueOf(duration.toMillis() / 1000.0d);
    }

    private Duration span(HoconConfig config, String path, String fallback) {
        String written = config.getString(path, fallback);
        return Durations.tryParse(written).orElseGet(() -> {
            problems.accept(path + " reads '" + written + "', which is not a span such as 24h. Using " + fallback);
            return Durations.parse(fallback);
        });
    }

    private List<String> actions(HoconConfig config, String path) {
        List<String> parsed = new ArrayList<>();
        for (String line : config.getList(path, String.class)) {
            switch (RewardActions.translate(line)) {
                case ActionParse.Parsed good -> validated(good.line(), parsed, path, problems);
                case ActionParse.Failed bad -> problems.accept(path + ": " + bad.reason() + ", in: " + bad.line());
            }
        }
        return List.copyOf(parsed);
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }

    private static void validated(String line, List<String> kept, String where, Consumer<String> problems) {
        try {
            ActionList.parse(List.of(line));
            kept.add(line);
        } catch (IllegalArgumentException refused) {
            problems.accept(where + ": " + refused.getMessage() + ", in: " + line);
        }
    }
}
