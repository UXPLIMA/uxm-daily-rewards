package com.uxplima.dailyrewards.adapter.inbound.gui;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.Material;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.dailyrewards.application.message.Keys;
import com.uxplima.dailyrewards.domain.RewardPart;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

final class RewardWords {

    private static final String OWN_LINE = "@menu.day.rewards.";
    private static final String ECOBITS = "ecobits:";

    private final Messages messages;

    RewardWords(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    Optional<Component> of(Audience viewer, int day, List<RewardPart> parts) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(parts, "parts");
        String own = OWN_LINE + day;
        if (messages.isCatalogLine(own)) {
            return Optional.of(messages.renderLine(viewer, own));
        }
        if (parts.isEmpty()) {
            return Optional.empty();
        }
        List<Component> named = parts.stream().map(part -> named(viewer, part)).toList();
        Component separator = messages.render(viewer, Keys.MENU_DAY_REWARD_SEPARATOR);
        return Optional.of(Component.join(JoinConfiguration.separator(separator), named));
    }

    private Component named(Audience viewer, RewardPart part) {
        return switch (part) {
            case RewardPart.Money money -> money(viewer, money);
            case RewardPart.Item item ->
                messages.render(
                        viewer,
                        Keys.MENU_DAY_REWARD_ITEM,
                        Text.placeholder("amount", String.valueOf(item.count())),
                        Text.component("item", itemName(item.item())));
        };
    }

    private Component money(Audience viewer, RewardPart.Money money) {
        String economy = money.economy().toLowerCase(Locale.ROOT);
        Keys key =
                switch (economy) {
                    case "vault", "vault-unlocked", "treasury" -> Keys.MENU_DAY_REWARD_COINS;
                    case "exp" -> Keys.MENU_DAY_REWARD_EXPERIENCE;
                    case "levels" -> Keys.MENU_DAY_REWARD_LEVELS;
                    case "playerpoints" -> Keys.MENU_DAY_REWARD_POINTS;
                    default -> Keys.MENU_DAY_REWARD_CURRENCY;
                };
        String currency = economy.startsWith(ECOBITS) ? economy.substring(ECOBITS.length()) : economy;
        return messages.render(
                viewer, key, Text.placeholder("amount", money.amount()), Text.placeholder("currency", currency));
    }

    private static Component itemName(String id) {
        Material material = Material.matchMaterial(id);
        if (material == null || !material.isItem()) {
            return Component.text(id);
        }
        return Component.translatable(material.translationKey());
    }
}
