package com.uxplima.dailyrewards.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.dailyrewards.adapter.inbound.ClaimFlow;
import com.uxplima.dailyrewards.adapter.inbound.TimeText;
import com.uxplima.dailyrewards.adapter.outbound.PluginSettings;
import com.uxplima.dailyrewards.application.ReadClaimStatus;
import com.uxplima.dailyrewards.application.ResolveRank;
import com.uxplima.dailyrewards.application.message.Keys;
import com.uxplima.dailyrewards.domain.DayIcon;
import com.uxplima.dailyrewards.domain.DayState;
import com.uxplima.dailyrewards.domain.RewardDay;
import com.uxplima.dailyrewards.domain.RewardPart;
import com.uxplima.dailyrewards.domain.RewardSummary;
import com.uxplima.uxmlib.gui.style.Lore;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import org.slf4j.Logger;

public final class CalendarMenu {

    public static final String MENU = "calendar";

    private static final String SOURCE_DAYS = "dailyrewards:days";

    private static final String ACTION_CLAIM = "dailyrewards:claim";

    private static final String PLACEHOLDER_DAY = "day";
    private static final String PLACEHOLDER_DAY_TITLE = "day_title";
    private static final String PLACEHOLDER_ICON = "day_icon";
    private static final String PLACEHOLDER_MODEL = "day_model";
    private static final String PLACEHOLDER_GLOW = "day_glow";
    private static final String PLACEHOLDER_DAY_TILE = "tile_day";
    private static final String PLACEHOLDER_INFO_TILE = "tile_info";

    private static final String ICON = "icon-";

    record Day(int number, DayState state, Optional<RewardDay> reward, List<RewardPart> gives) {}

    private final Windows windows;
    private final PluginSettings settings;
    private final Messages messages;
    private final Styler styler;
    private final ReadClaimStatus status;
    private final ClaimFlow flow;
    private final ResolveRank rank;
    private final RewardWords rewardWords;
    private final Scheduler scheduler;
    private final Logger logger;

    public CalendarMenu(
            MenuBindings bindings,
            Windows windows,
            PluginSettings settings,
            Messages messages,
            Styler styler,
            ReadClaimStatus status,
            ClaimFlow flow,
            ResolveRank rank,
            Scheduler scheduler,
            Logger logger) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.status = Objects.requireNonNull(status, "status");
        this.flow = Objects.requireNonNull(flow, "flow");
        this.rank = Objects.requireNonNull(rank, "rank");
        this.rewardWords = new RewardWords(messages);
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        Objects.requireNonNull(bindings, "bindings");

        bindings.list(SOURCE_DAYS, this::days);
        bindings.action(ACTION_CLAIM, this::claim);
        bindings.placeholder(
                PLACEHOLDER_DAY, context -> String.valueOf(day(context).number()));
        bindings.placeholder(PLACEHOLDER_DAY_TITLE, this::dayTitle);
        bindings.placeholder(PLACEHOLDER_ICON, this::icon);
        bindings.placeholder(
                PLACEHOLDER_MODEL,
                context -> String.valueOf(day(context)
                        .reward()
                        .map(RewardDay::icon)
                        .map(DayIcon::modelData)
                        .orElse(0)));
        bindings.placeholder(PLACEHOLDER_GLOW, CalendarMenu::glowing);
        bindings.placeholder(PLACEHOLDER_DAY_TILE, this::dayTile);
        bindings.placeholder(PLACEHOLDER_INFO_TILE, this::infoTile);
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        scheduler.async(() -> {
            ReadClaimStatus.Status snapshot;
            try {
                snapshot = status.run(player.getUniqueId());
            } catch (RuntimeException readFailed) {
                logger.warn("Cannot read the calendar of {}", player.getName(), readFailed);
                scheduler.entity(player, () -> messages.send(player, Keys.MENU_UNAVAILABLE));
                return;
            }
            scheduler.entity(player, () -> windows.open(player, MENU, new CalendarView(snapshot)));
        });
    }

    private void claim(MenuActionContext context) {
        if (day(context.context()).state() != DayState.CLAIMABLE) {
            context.refuse();
            return;
        }
        Player player = context.player();
        CalendarView view = context.subject(CalendarView.class);
        flow.claim(player, () -> redraw(player, view));
    }

    private void redraw(Player player, CalendarView view) {
        scheduler.async(() -> {
            try {
                view.replace(status.run(player.getUniqueId()));
            } catch (RuntimeException readFailed) {
                logger.warn("Cannot read the calendar of {}", player.getName(), readFailed);
                return;
            }
            windows.redraw(player, MENU);
        });
    }

    private String icon(MenuContext context) {
        Day day = day(context);
        String named = context.localPlaceholders().getOrDefault(ICON + word(day.state()), "");
        if (!named.isBlank()) {
            return named;
        }
        return day.reward().map(RewardDay::icon).map(DayIcon::material).orElse("");
    }

    private String dayTitle(MenuContext context) {
        return Tooltips.line(messages.render(
                context.viewer(),
                Keys.MENU_DAY_TITLE,
                Text.placeholder("day", String.valueOf(day(context).number()))));
    }

    private String dayTile(MenuContext context) {
        Player viewer = context.viewer();
        Day day = day(context);
        DayState state = day.state();
        Lore lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_DAY_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_DAY_DESCRIPTION))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS));
        rewardWords
                .of(viewer, day.number(), day.gives())
                .ifPresent(gives -> lore.row(messages.render(viewer, Keys.MENU_DAY_REWARD_LABEL), gives));
        lore.status(messages.render(viewer, Keys.MENU_DAY_STATE_LABEL), messages.render(viewer, stateKey(state)))
                .action(messages.render(viewer, actionKey(state)));
        return Tooltips.of(lore.build());
    }

    private String infoTile(MenuContext context) {
        Player viewer = context.viewer();
        ReadClaimStatus.Status snapshot = snapshot(context);
        Component state = snapshot.available()
                ? messages.render(viewer, Keys.MENU_INFO_STATE_READY)
                : messages.render(viewer, Keys.MENU_INFO_STATE_WAITING, TimeText.of(snapshot.remaining()));
        Component lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_INFO_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_INFO_DESCRIPTION))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS))
                .row(messages.render(viewer, Keys.MENU_INFO_STREAK_LABEL), Text.mini(String.valueOf(snapshot.streak())))
                .status(messages.render(viewer, Keys.MENU_INFO_STATE_LABEL), state)
                .action(messages.render(
                        viewer, snapshot.available() ? Keys.MENU_INFO_ACTION_READY : Keys.MENU_INFO_ACTION_WAITING))
                .build();
        return Tooltips.of(lore);
    }

    private List<Day> days(MenuContext context) {
        List<DayState> states = snapshot(context).days();
        Optional<String> held = rank.run(context.viewer().getUniqueId());
        List<Day> rows = new ArrayList<>(states.size());
        for (int index = 0; index < states.size(); index++) {
            int number = index + 1;
            Optional<RewardDay> file = settings.current().calendar().day(number);
            List<RewardPart> gives =
                    file.map(found -> RewardSummary.of(found.rewardFor(held))).orElse(List.of());
            rows.add(new Day(number, states.get(index), file, gives));
        }
        return rows;
    }

    private static String glowing(MenuContext context) {
        Day day = day(context);
        boolean own = day.reward().map(RewardDay::icon).map(DayIcon::glow).orElse(false);
        return String.valueOf(day.state() == DayState.CLAIMABLE || own);
    }

    private static Keys stateKey(DayState state) {
        return switch (state) {
            case CLAIMED -> Keys.MENU_DAY_STATE_CLAIMED;
            case CLAIMABLE -> Keys.MENU_DAY_STATE_CLAIMABLE;
            case WAITING -> Keys.MENU_DAY_STATE_WAITING;
            case LOCKED -> Keys.MENU_DAY_STATE_LOCKED;
        };
    }

    private static Keys actionKey(DayState state) {
        return switch (state) {
            case CLAIMED -> Keys.MENU_DAY_ACTION_CLAIMED;
            case CLAIMABLE -> Keys.MENU_DAY_ACTION_CLAIMABLE;
            case WAITING -> Keys.MENU_DAY_ACTION_WAITING;
            case LOCKED -> Keys.MENU_DAY_ACTION_LOCKED;
        };
    }

    private static String word(DayState state) {
        return state.name().toLowerCase(Locale.ROOT);
    }

    private static Day day(MenuContext context) {
        return context.entry(Day.class);
    }

    private static ReadClaimStatus.Status snapshot(MenuContext context) {
        return context.subject(CalendarView.class).current();
    }
}
