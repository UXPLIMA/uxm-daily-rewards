package com.uxplima.dailyrewards.adapter.inbound;

import java.time.Duration;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.uxmlib.common.Durations;
import com.uxplima.uxmlib.text.Text;

public final class TimeText {

    private TimeText() {}

    public static TagResolver[] of(Duration remaining) {
        Duration span = remaining.isNegative() ? Duration.ZERO : remaining;
        return new TagResolver[] {
            Text.placeholder("time", Durations.format(span)),
            Text.placeholder("days", String.valueOf(span.toDaysPart())),
            Text.placeholder("hours", String.valueOf(span.toHoursPart())),
            Text.placeholder("minutes", String.valueOf(span.toMinutesPart())),
            Text.placeholder("seconds", String.valueOf(span.toSecondsPart())),
        };
    }
}
