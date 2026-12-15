package com.uxplima.dailyrewards.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import com.uxplima.dailyrewards.domain.ActionParse;
import com.uxplima.dailyrewards.domain.DayIcon;
import com.uxplima.dailyrewards.domain.RewardActions;
import com.uxplima.dailyrewards.domain.RewardCalendar;
import com.uxplima.dailyrewards.domain.RewardDay;
import com.uxplima.uxmlib.condition.action.ActionList;
import com.uxplima.uxmlib.config.HoconConfig;

public final class CalendarFiles {

    private static final String ICON_MATERIAL = "icon.material";
    private static final String ICON_MODEL_DATA = "icon.model-data";
    private static final String ICON_GLOW = "icon.glow";
    private static final String REWARD = "reward";
    private static final String RANKS = "ranks";

    private static final String DEFAULT_MATERIAL = "CHEST";

    private CalendarFiles() {}

    public static RewardCalendar load(Path folder, int length, Consumer<String> problems) {
        Objects.requireNonNull(folder, "folder");
        Objects.requireNonNull(problems, "problems");

        Map<Integer, RewardDay> days = new HashMap<>();
        for (int number = 1; number <= length; number++) {
            Path file = folder.resolve(number + ".conf");
            if (!Files.isRegularFile(file)) {
                problems.accept("day " + number + " has no file at " + file + ", so it gives nothing");
                continue;
            }
            readDay(number, file, problems).ifPresent(day -> days.put(day.number(), day));
        }
        return new RewardCalendar(length, days);
    }

    private static Optional<RewardDay> readDay(int number, Path file, Consumer<String> problems) {
        try {
            HoconConfig config = HoconConfig.load(file);
            DayIcon icon = new DayIcon(
                    config.getString(ICON_MATERIAL, DEFAULT_MATERIAL),
                    config.getInt(ICON_MODEL_DATA, 0),
                    config.getBoolean(ICON_GLOW, false));

            List<String> reward = actions(config, REWARD, file, problems);

            Map<String, List<String>> byRank = new LinkedHashMap<>();
            for (String rank : config.keys(RANKS)) {
                byRank.put(
                        rank.toLowerCase(Locale.ROOT),
                        actions(config, RANKS + "." + rank + "." + REWARD, file, problems));
            }
            return Optional.of(new RewardDay(number, icon, reward, byRank));
        } catch (RuntimeException unreadable) {
            problems.accept("day " + number + " in " + file + " could not be read: " + unreadable.getMessage());
            return Optional.empty();
        }
    }

    private static List<String> actions(HoconConfig config, String path, Path file, Consumer<String> problems) {
        List<String> parsed = new ArrayList<>();
        for (String line : config.getList(path, String.class)) {
            switch (RewardActions.translate(line)) {
                case ActionParse.Parsed good -> validated(good.line(), parsed, file + " at " + path, problems);
                case ActionParse.Failed bad ->
                    problems.accept(file + " at " + path + ": " + bad.reason() + ", in: " + bad.line());
            }
        }
        return List.copyOf(parsed);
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
