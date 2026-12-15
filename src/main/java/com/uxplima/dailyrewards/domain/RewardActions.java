package com.uxplima.dailyrewards.domain;

import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import com.uxplima.uxmlib.common.Durations;

public final class RewardActions {

    private static final char SEPARATOR = ':';

    private static final Pattern SPACE = Pattern.compile("\\s+");

    private static final String TITLE_SEPARATOR = "\\|";

    private static final float DEFAULT_VOLUME = 1.0f;
    private static final float DEFAULT_PITCH = 1.0f;
    private static final Duration DEFAULT_FADE = Duration.ofMillis(500L);
    private static final Duration DEFAULT_STAY = Duration.ofSeconds(3L);
    private static final int DEFAULT_PARTICLE_COUNT = 20;
    private static final double DEFAULT_PARTICLE_SPREAD = 0.5d;

    private RewardActions() {}

    public static ActionParse translate(String line) {
        Objects.requireNonNull(line, "line");
        String trimmed = line.strip();
        if (trimmed.startsWith("[")) {
            return new ActionParse.Parsed(trimmed);
        }

        int colon = trimmed.indexOf(SEPARATOR);
        if (colon < 1) {
            return new ActionParse.Failed(line, "the line has no kind before a colon");
        }

        String kind = trimmed.substring(0, colon).strip().toLowerCase(Locale.ROOT);
        String payload = trimmed.substring(colon + 1).strip();
        if (payload.isEmpty()) {
            return new ActionParse.Failed(line, "the kind '" + kind + "' has nothing after the colon");
        }

        return switch (kind) {
            case "console" -> new ActionParse.Parsed("[console] " + payload);
            case "player" -> new ActionParse.Parsed("[player] " + payload);
            case "message" -> new ActionParse.Parsed("[message] " + payload);
            case "money" -> money(line, payload);
            case "sound" -> sound(line, payload);
            case "title" -> title(line, payload);
            case "particle" -> particle(line, payload);
            default -> new ActionParse.Failed(line, "unknown kind '" + kind + "'");
        };
    }

    private static ActionParse money(String line, String payload) {
        String[] parts = SPACE.split(payload.strip(), 2);
        if (parts.length < 2) {
            return new ActionParse.Failed(
                    line, "a money reward is written as the economy, a space, and the amount, as in exp 140");
        }
        if (notANumber(parts[1])) {
            return new ActionParse.Failed(line, "'" + parts[1] + "' is not an amount");
        }
        if (Double.parseDouble(parts[1]) < 0.0d) {
            return new ActionParse.Failed(line, "a reward pays out, so '" + parts[1] + "' cannot be negative");
        }
        return new ActionParse.Parsed("[give-money] " + parts[0] + " " + parts[1]);
    }

    private static ActionParse sound(String line, String payload) {
        String[] parts = SPACE.split(payload, -1);
        String volume = parts.length > 1 ? parts[1] : String.valueOf(DEFAULT_VOLUME);
        String pitch = parts.length > 2 ? parts[2] : String.valueOf(DEFAULT_PITCH);
        if (notANumber(volume) || notANumber(pitch)) {
            return new ActionParse.Failed(line, "a sound volume and pitch must be numbers");
        }
        return new ActionParse.Parsed("[sound] " + parts[0] + " " + volume + " " + pitch);
    }

    private static ActionParse title(String line, String payload) {
        String[] parts = payload.split(TITLE_SEPARATOR, -1);
        String title = parts[0].strip();
        String subtitle = parts.length > 1 ? parts[1].strip() : "";
        Optional<Duration> fadeIn = duration(parts, 2, DEFAULT_FADE);
        Optional<Duration> stay = duration(parts, 3, DEFAULT_STAY);
        Optional<Duration> fadeOut = duration(parts, 4, DEFAULT_FADE);
        if (fadeIn.isEmpty() || stay.isEmpty() || fadeOut.isEmpty()) {
            return new ActionParse.Failed(line, "a title timing must read like 500ms, 3s or 1m");
        }
        return new ActionParse.Parsed("[subtitle] %s | %s %s %s %s"
                .formatted(title, subtitle, seconds(fadeIn.get()), seconds(stay.get()), seconds(fadeOut.get())));
    }

    private static ActionParse particle(String line, String payload) {
        String[] parts = SPACE.split(payload, -1);
        String count = parts.length > 1 ? parts[1] : String.valueOf(DEFAULT_PARTICLE_COUNT);
        String spread = parts.length > 2 ? parts[2] : String.valueOf(DEFAULT_PARTICLE_SPREAD);
        if (notANumber(count) || notANumber(spread)) {
            return new ActionParse.Failed(line, "a particle count and spread must be numbers");
        }
        String data = parts.length > 3 ? " " + parts[3] : "";
        return new ActionParse.Parsed("[particle] " + parts[0] + " " + count + " " + spread + data);
    }

    private static Optional<Duration> duration(String[] parts, int index, Duration fallback) {
        if (parts.length <= index || parts[index].isBlank()) {
            return Optional.of(fallback);
        }
        return Durations.tryParse(parts[index].strip());
    }

    private static String seconds(Duration duration) {
        return String.valueOf(duration.toMillis() / 1000.0d);
    }

    private static boolean notANumber(String written) {
        try {
            Double.parseDouble(written);
            return false;
        } catch (NumberFormatException rejected) {
            return true;
        }
    }
}
