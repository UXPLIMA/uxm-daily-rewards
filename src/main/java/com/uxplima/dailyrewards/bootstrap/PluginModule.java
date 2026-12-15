package com.uxplima.dailyrewards.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.dailyrewards.adapter.inbound.ClaimFlow;
import com.uxplima.dailyrewards.adapter.inbound.ClaimPresenter;
import com.uxplima.dailyrewards.adapter.inbound.RewardAdministration;
import com.uxplima.dailyrewards.adapter.inbound.command.AdminCommand;
import com.uxplima.dailyrewards.adapter.inbound.command.DailyRewardsCommand;
import com.uxplima.dailyrewards.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.dailyrewards.adapter.inbound.command.PlayerSuggestions;
import com.uxplima.dailyrewards.adapter.inbound.gui.CalendarMenu;
import com.uxplima.dailyrewards.adapter.inbound.gui.Windows;
import com.uxplima.dailyrewards.adapter.inbound.listener.JoinReminderListener;
import com.uxplima.dailyrewards.adapter.inbound.listener.LanguageListener;
import com.uxplima.dailyrewards.adapter.outbound.BukkitRewardActions;
import com.uxplima.dailyrewards.adapter.outbound.ConfiguredRewardCatalog;
import com.uxplima.dailyrewards.adapter.outbound.DailyRewardsPlaceholders;
import com.uxplima.dailyrewards.adapter.outbound.LuckPermsRankSource;
import com.uxplima.dailyrewards.adapter.outbound.OnlineProgressMirror;
import com.uxplima.dailyrewards.adapter.outbound.PermissionRankSource;
import com.uxplima.dailyrewards.adapter.outbound.PluginHealth;
import com.uxplima.dailyrewards.adapter.outbound.PluginSettings;
import com.uxplima.dailyrewards.adapter.outbound.SqlClaimProgressRepository;
import com.uxplima.dailyrewards.adapter.outbound.economy.DailyRewardsWallet;
import com.uxplima.dailyrewards.adapter.outbound.economy.ServerCurrencies;
import com.uxplima.dailyrewards.application.ClaimReward;
import com.uxplima.dailyrewards.application.GrantDay;
import com.uxplima.dailyrewards.application.ReadClaimStatus;
import com.uxplima.dailyrewards.application.ResetProgress;
import com.uxplima.dailyrewards.application.ResolveRank;
import com.uxplima.dailyrewards.application.message.Keys;
import com.uxplima.dailyrewards.application.port.RankSource;
import com.uxplima.dailyrewards.application.port.RewardActionRunner;
import com.uxplima.dailyrewards.application.port.RewardCatalog;
import com.uxplima.dailyrewards.domain.RewardDay;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandLine;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.CatalogueWords;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.hook.Hooks;
import com.uxplima.uxmlib.hook.permission.LuckPermsHook;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.binding.MenuPlaceholders;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.migration.MigrationResources;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private boolean placeholdersPublished;

    private static final String MESSAGES = "messages";

    private static final String MIGRATIONS = "db/migration";

    private static final int SHIPPED_DAYS = 28;

    private static final String MENUS = "menus";

    private static final int CALENDAR_ROWS = 6;

    private final JavaPlugin plugin;
    private final PluginSettings settings;

    private @Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @Nullable Runnable unpublish;

    private @Nullable Styler styler;

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private @Nullable Menus menus;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(
                dataFolder.resolve("config.conf"),
                dataFolder,
                problem -> plugin.getSLF4JLogger().warn("{}", problem));
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Scheduler scheduler = new PaperScheduler(plugin);
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices languageChoices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);
        Guis.install(plugin, scheduler);

        Database openDatabase = openDatabase();
        this.database = openDatabase;

        OnlineProgressMirror progress = new OnlineProgressMirror(
                new SqlClaimProgressRepository(
                        openDatabase, settings.current().storage().table("progress"), plugin.getSLF4JLogger()),
                plugin.getSLF4JLogger());

        Clock clock = Clock.systemUTC();
        RewardCatalog catalog = new ConfiguredRewardCatalog(settings);
        DailyRewardsWallet wallet = buildWallet();
        reportUnpayableDays(wallet, catalog);
        RankSource ranks = rankSource();
        RewardActionRunner actions = new BukkitRewardActions(
                plugin.getServer(), scheduler, wallet, plugin.getSLF4JLogger(), messages, styler());

        ClaimReward claimReward = new ClaimReward(progress, catalog, clock);
        ReadClaimStatus stored = new ReadClaimStatus(progress, catalog, clock);
        ReadClaimStatus cached = new ReadClaimStatus(progress.cached(), catalog, clock);
        ResolveRank resolveRank = new ResolveRank(ranks, catalog);
        ResetProgress resetProgress = new ResetProgress(progress);
        GrantDay grantDay = new GrantDay(catalog);

        ClaimPresenter presenter = new ClaimPresenter(messages, actions, settings, plugin.getSLF4JLogger());
        ClaimFlow flow = new ClaimFlow(claimReward, resolveRank, presenter, scheduler);
        MenuBindings bindings = new MenuBindings();
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(
                        new CatalogueWords(messages, styler()), () -> styler().theme(), bindings.placeholders()),
                bindings.conditions());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .openRegistries(bindings.actions(), bindings.conditions())
                // pair every open falls through to a chest and a Bedrock player is left with a
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        this.menus = engine;
        MenuBasics.register(bindings, engine);
        MenuPlaceholders.registerPaging(bindings.placeholders());
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;
        Windows openWindows = new Windows(engine, messages, dataFolder, Log.of(plugin.getLogger()));
        this.windows = openWindows;

        CalendarMenu menu = new CalendarMenu(
                bindings,
                openWindows,
                settings,
                messages,
                styler(),
                stored,
                flow,
                resolveRank,
                scheduler,
                plugin.getSLF4JLogger());
        readWindows();
        for (String unanswered : bindings.validate(openWindows.specs())) {
            plugin.getSLF4JLogger().warn("A window file names '{}', and nothing answers it.", unanswered);
        }
        RewardAdministration administration = new RewardAdministration(
                plugin.getServer(), scheduler, messages, resetProgress, grantDay, stored, resolveRank, actions);

        plugin.getServer().getPluginManager().registerEvents(progress, plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new JoinReminderListener(settings, stored, actions, scheduler, plugin.getSLF4JLogger()),
                        plugin);

        registerCommands(dataFolder, scheduler, messages, menu, flow, administration, languageChoices);
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        registerPlaceholders(cached);
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        Windows open = this.windows;
        return java.util.List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.windows(() -> open == null ? 0 : open.specs().size()),
                PluginHealth.placeholders(() -> placeholdersPublished));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        saveChoices();
        if (menuClicks != null) {
            menuClicks.uninstall();
            menuClicks = null;
        }
        if (menus != null) {
            menus.shutdown();
            menus = null;
        }
        Guis.uninstall();
        if (database != null) {
            database.close();
        }
    }

    private void registerPlaceholders(ReadClaimStatus cached) {
        this.unpublish = PlaceholderExpansions.registered(
                        DailyRewardsPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry().fallback(new DailyRewardsPlaceholders(cached)),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersPublished = unpublish != null;
    }

    private RankSource rankSource() {
        PluginSettings.RankMode mode = settings.current().ranks().mode();
        if (mode == PluginSettings.RankMode.PERMISSION) {
            return new PermissionRankSource(plugin.getServer(), settings);
        }
        Optional<RankSource> luckPerms = Hooks.isPresent("LuckPerms")
                ? LuckPermsHook.find().map(hook -> new LuckPermsRankSource(hook, plugin.getServer()))
                : Optional.empty();

        if (luckPerms.isPresent()) {
            return luckPerms.get();
        }
        if (mode == PluginSettings.RankMode.LUCKPERMS) {
            plugin.getSLF4JLogger()
                    .warn("ranks.source asks for LuckPerms, which is not installed. No rank will apply.");
        }
        return new PermissionRankSource(plugin.getServer(), settings);
    }

    private DailyRewardsWallet buildWallet() {
        return new DailyRewardsWallet(ServerCurrencies.of(
                plugin.getName(), settings.current().economy().treasuryWait(), System.getLogger(plugin.getName())));
    }

    private static final String GIVE_MONEY = "[give-money]";

    private void reportUnpayableDays(DailyRewardsWallet wallet, RewardCatalog catalog) {
        for (RewardDay day : catalog.calendar().days().values()) {
            List<String> everyLine = new ArrayList<>(day.reward());
            day.byRank().values().forEach(everyLine::addAll);
            for (String line : everyLine) {
                economyOf(line)
                        .flatMap(wallet::problemWith)
                        .ifPresent(problem -> plugin.getSLF4JLogger().warn("Day {} {}", day.number(), problem));
            }
        }
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            Messages messages,
            CalendarMenu menu,
            ClaimFlow flow,
            RewardAdministration administration,
            LanguageChoices languageChoices) {
        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(languageChoices))
                .suggestions(PlayerSuggestions.KEY, new PlayerSuggestions(plugin.getServer()));

        if (commands.isEnabled(DailyRewardsCommand.KEY, "dailyrewards")) {
            AnnotatedCommands.register(
                    plugin,
                    new DailyRewardsCommand(
                            menu,
                            flow,
                            messages,
                            languageChoices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmdailyrewards")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            settings,
                            messages,
                            administration,
                            plugin.getPluginMeta().getVersion(),
                            scheduler,
                            this::healthChecks),
                    resolvers,
                    scheduler);
        }
    }

    private Database openDatabase() {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(plugin.getDataFolder().toPath(), plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate = into -> storage.migrate(
                into, MigrationResources.loadRequired(getClass().getClassLoader(), MIGRATIONS), "progress");
        StorageCopy.atStart(storage, plugin.getDataFolder().toPath(), migrate, opened);
        return opened;
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
        readWindows();
    }

    private void readWindows() {
        Windows open = windows;
        if (open != null) {
            open.read(CalendarMenu.MENU, CALENDAR_ROWS);
        }
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(read.catalog(), everyKey(), read.entries(), defaultLocale());
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private static List<MessageKey> everyKey() {
        List<MessageKey> keys = new ArrayList<>(List.of(Keys.values()));
        keys.addAll(List.of(CommandLine.values()));
        return keys;
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        saveIfAbsent(dataFolder, "config.conf");
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveSharedTheme(dataFolder);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
        for (int day = 1; day <= SHIPPED_DAYS; day++) {
            saveIfAbsent(dataFolder, "days/" + day + ".conf");
        }
        for (String window : ClasspathFiles.list(getClass().getClassLoader(), MENUS)) {
            saveIfAbsent(dataFolder, MENUS + "/" + window);
        }
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private static Optional<String> economyOf(String line) {
        String trimmed = line.strip();
        if (!trimmed.startsWith(GIVE_MONEY)) {
            return Optional.empty();
        }
        String[] parts = trimmed.substring(GIVE_MONEY.length()).strip().split("\\s+", 2);
        return parts.length == 0 || parts[0].isBlank() ? Optional.empty() : Optional.of(parts[0]);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
