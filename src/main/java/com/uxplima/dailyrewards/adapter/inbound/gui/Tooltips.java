package com.uxplima.dailyrewards.adapter.inbound.gui;

import java.util.Objects;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

final class Tooltips {

    private static final String BREAK = MiniMessage.miniMessage().serialize(Component.newline());

    private Tooltips() {}

    static String of(Component lore) {
        Objects.requireNonNull(lore, "lore");
        String written = line(lore).stripTrailing();
        return written.endsWith(BREAK) ? written.substring(0, written.length() - BREAK.length()) : written;
    }

    static String line(Component words) {
        Objects.requireNonNull(words, "words");
        return MiniMessage.miniMessage().serialize(words);
    }
}
