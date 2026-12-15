package com.uxplima.dailyrewards.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public final class RewardSummary {

    private static final Pattern SPACE = Pattern.compile("\\s+");
    private static final String NAMESPACE = "minecraft:";
    private static final String GIVE = "give";

    private RewardSummary() {}

    public static List<RewardPart> of(List<String> lines) {
        Objects.requireNonNull(lines, "lines");
        List<RewardPart> parts = new ArrayList<>();
        for (String line : lines) {
            if (RewardActions.translate(line) instanceof ActionParse.Parsed parsed) {
                part(parsed.line()).ifPresent(parts::add);
            }
        }
        return List.copyOf(parts);
    }

    private static Optional<RewardPart> part(String line) {
        int close = line.indexOf(']');
        if (!line.startsWith("[") || close < 0) {
            return Optional.empty();
        }
        String verb = line.substring(1, close).strip().toLowerCase(Locale.ROOT);
        String[] words = SPACE.split(withoutModifiers(line.substring(close + 1).strip()));
        return switch (verb) {
            case "give-money" ->
                words.length < 2 ? Optional.empty() : Optional.of(new RewardPart.Money(words[0], words[1]));
            case "console", "player" -> item(words);
            default -> Optional.empty();
        };
    }

    private static Optional<RewardPart> item(String[] words) {
        if (words.length < 3 || !GIVE.equals(bare(words[0]))) {
            return Optional.empty();
        }
        String item = bare(words[2]);
        int components = indexOfAny(item, '[', '{');
        if (components >= 0) {
            item = item.substring(0, components);
        }
        return item.isEmpty() ? Optional.empty() : Optional.of(new RewardPart.Item(item, count(words)));
    }

    private static int count(String[] words) {
        if (words.length < 4) {
            return 1;
        }
        try {
            return Math.max(1, Integer.parseInt(words[3]));
        } catch (NumberFormatException notACount) {
            return 1;
        }
    }

    private static String withoutModifiers(String payload) {
        if (!payload.startsWith("{")) {
            return payload;
        }
        int end = payload.indexOf('}');
        return end < 0 ? payload : payload.substring(end + 1).strip();
    }

    private static String bare(String id) {
        String lower = id.toLowerCase(Locale.ROOT);
        return lower.startsWith(NAMESPACE) ? lower.substring(NAMESPACE.length()) : lower;
    }

    private static int indexOfAny(String text, char first, char second) {
        int a = text.indexOf(first);
        int b = text.indexOf(second);
        if (a < 0) {
            return b;
        }
        return b < 0 ? a : Math.min(a, b);
    }
}
