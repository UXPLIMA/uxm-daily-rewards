package com.uxplima.dailyrewards.application.message;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    LANGUAGE_CURRENT("language.current", "<tag:'DAILY'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'DAILY'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'DAILY'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'DAILY'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'DAILY'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER(
            "language.set-player", "<tag:'DAILY'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'DAILY'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'DAILY'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'DAILY'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'DAILY'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    USAGE("admin.usage", "<tag:'DAILY'> <body>Add <value>help<body> after this command to see everything it does."),
    VERSION("admin.version", "<tag:'DAILY'> <body>uxmDailyRewards <value><version>"),
    RELOADED("admin.reloaded", "<tag:'DAILY'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),
    RESET_DONE("admin.reset-done", "<tag:'DAILY'> <body>The progress of <value><player><body> is cleared."),
    RESET_NOTHING("admin.reset-nothing", "<tag:'DAILY'> <warn><value><player><body> had nothing stored."),
    GRANTED("admin.granted", "<tag:'DAILY'> <body>Day <value><day><body> is given to <value><player><body>."),
    GRANT_NO_SUCH_DAY(
            "admin.grant-no-such-day",
            "<etag:'ERROR'> <body>Day <value><day><body> is outside a calendar of <value><length><body> days."),
    PLAYER_OFFLINE("admin.player-offline", "<etag:'ERROR'> <body><value><player><body> is not online."),

    CLAIMED(
            "claim.claimed",
            "<tag:'DAILY'> <body>You claimed day <value><day><body>. Your streak is <value><streak><body>."),
    CLAIM_STREAK_RESET(
            "claim.streak-reset",
            "<tag:'DAILY'> <warn>Your streak ran out, so you start again at day <value><day><body>."),
    CLAIM_TOO_SOON(
            "claim.too-soon",
            "<etag:'ERROR'> <body>You have claimed today. Come back in <value><caps><time></caps><body>."),
    CLAIM_NOT_STORED(
            "claim.not-stored", "<etag:'ERROR'> <body>Your claim could not be saved, so nothing was given. Try again."),
    CLAIM_NO_SUCH_DAY(
            "claim.no-such-day", "<etag:'ERROR'> <body>Day <value><day><body> has no reward set up. Tell an operator."),
    CLAIM_IN_PROGRESS("claim.in-progress", "<etag:'ERROR'> <body>Your claim is already being handled. Wait a moment."),

    MENU_TITLE("menu.title", "Daily rewards"),
    MENU_UNAVAILABLE(
            "menu.unavailable", "<etag:'ERROR'> <body>The calendar cannot be read right now. Try again in a moment."),
    MENU_LORE_DESCRIPTION("menu.lore.description", "Description"),
    MENU_LORE_DETAILS("menu.lore.details", "Details"),
    MENU_MISSING("menu.missing", "<etag:'ERROR'> <body>There is no window file called <value><menu><body>."),
    MENU_BUTTON_PREVIOUS("menu.button.previous", "<accent>← Previous page"),
    MENU_BUTTON_NEXT("menu.button.next", "<accent>→ Next page"),
    MENU_DAY_TITLE("menu.day.title", "Day <day>"),
    MENU_DAY_CRUMB("menu.day.crumb", "Daily rewards"),
    MENU_DAY_DESCRIPTION("menu.day.description", "One day of the calendar.\nA day you miss ends the streak."),
    MENU_DAY_STATE_LABEL("menu.day.state-label", "State"),
    MENU_DAY_REWARD_LABEL("menu.day.reward.label", "Reward"),
    MENU_DAY_REWARD_SEPARATOR("menu.day.reward.separator", ", "),
    MENU_DAY_REWARD_ITEM("menu.day.reward.item", "<amount> <item>"),
    MENU_DAY_REWARD_COINS("menu.day.reward.coins", "<amount> coins"),
    MENU_DAY_REWARD_EXPERIENCE("menu.day.reward.experience", "<amount> experience"),
    MENU_DAY_REWARD_LEVELS("menu.day.reward.levels", "<amount> levels"),
    MENU_DAY_REWARD_POINTS("menu.day.reward.points", "<amount> points"),
    MENU_DAY_REWARD_CURRENCY("menu.day.reward.currency", "<amount> <currency>"),
    MENU_DAY_STATE_CLAIMED("menu.day.state-claimed", "<good>Taken"),
    MENU_DAY_STATE_CLAIMABLE("menu.day.state-claimable", "<cta>Ready"),
    MENU_DAY_STATE_WAITING("menu.day.state-waiting", "<warn>Next up"),
    MENU_DAY_STATE_LOCKED("menu.day.state-locked", "<subtext>Not yet"),
    MENU_DAY_ACTION_CLAIMABLE("menu.day.action-claimable", "<cta>Click<subtext> to claim it"),
    MENU_DAY_ACTION_CLAIMED("menu.day.action-claimed", "<subtext>You have taken this day"),
    MENU_DAY_ACTION_WAITING("menu.day.action-waiting", "<subtext>Come back when the wait is over"),
    MENU_DAY_ACTION_LOCKED("menu.day.action-locked", "<subtext>Come back on this day"),
    MENU_INFO_TITLE("menu.info.title", "Your streak"),
    MENU_INFO_CRUMB("menu.info.crumb", "Daily rewards"),
    MENU_INFO_DESCRIPTION(
            "menu.info.description", "How many days you have claimed in a row.\nOne missed day starts it again."),
    MENU_INFO_STREAK_LABEL("menu.info.streak-label", "Streak"),
    MENU_INFO_STATE_LABEL("menu.info.state-label", "Next reward"),
    MENU_INFO_STATE_READY("menu.info.state-ready", "<good>Waiting for you"),
    MENU_INFO_STATE_WAITING("menu.info.state-waiting", "<value><time>"),
    MENU_INFO_ACTION_READY("menu.info.action-ready", "<cta>Click a day<subtext> to claim it"),
    MENU_INFO_ACTION_WAITING("menu.info.action-waiting", "<subtext>Come back when the time is up"),

    REMINDER_TITLE("reminder.title", "<cta>Daily reward"),
    REMINDER_SUBTITLE("reminder.subtitle", "<subtext>Day <value><day><subtext> is waiting for you."),
    REMINDER_ACTION_BAR("reminder.action-bar", "<body>Day <value><day><body> is waiting for you."),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'DAILY'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT("admin.doctor.storage.silent", "the storage did not answer, so no streak or claim is saved"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so no menu can open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");
    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
