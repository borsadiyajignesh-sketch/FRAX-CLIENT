package com.jigneshgaming.frax;

import com.jigneshgaming.frax.config.ConfigManager;
import com.jigneshgaming.frax.gui.BenchmarkScreen;
import com.jigneshgaming.frax.gui.ConfigScreen;
import com.jigneshgaming.frax.gui.DiagnosticsScreen;
import com.jigneshgaming.frax.gui.FraxScreen;
import com.jigneshgaming.frax.gui.HudEditorScreen;
import com.jigneshgaming.frax.gui.KeybindsScreen;
import com.jigneshgaming.frax.gui.MainMenuScreen;
import com.jigneshgaming.frax.gui.ModListScreen;
import com.jigneshgaming.frax.gui.ModMenuScreen;
import com.jigneshgaming.frax.gui.ProfilesScreen;
import com.jigneshgaming.frax.gui.QuickSettingsScreen;
import com.jigneshgaming.frax.gui.ScreenshotsScreen;
import com.jigneshgaming.frax.gui.WaypointsScreen;
import com.jigneshgaming.frax.hud.HudLayouts;
import com.jigneshgaming.frax.hud.HudRenderer;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.GeneralSettings;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.ModuleManager;
import com.jigneshgaming.frax.module.ToolModule;
import com.jigneshgaming.frax.modules.InfoHuds;
import com.jigneshgaming.frax.modules.PerfModules;
import com.jigneshgaming.frax.modules.PvpModules;
import com.jigneshgaming.frax.modules.ScreenshotTool;
import com.jigneshgaming.frax.modules.SmartHud;
import com.jigneshgaming.frax.modules.VisualHuds;
import com.jigneshgaming.frax.modules.VisualModules;
import com.jigneshgaming.frax.modules.WorldModules;
import com.jigneshgaming.frax.perf.AutoConfig;
import com.jigneshgaming.frax.perf.Benchmark;
import com.jigneshgaming.frax.perf.DeviceInfo;
import com.jigneshgaming.frax.perf.FrameStats;
import com.jigneshgaming.frax.perf.Profile;
import com.jigneshgaming.frax.perf.ProfileManager;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.platform.GameBridge;
import com.jigneshgaming.frax.platform.GameState;
import com.jigneshgaming.frax.platform.Option;
import com.jigneshgaming.frax.platform.Platform;
import com.jigneshgaming.frax.platform.VanillaScreen;
import com.jigneshgaming.frax.util.ClickTracker;
import com.jigneshgaming.frax.util.ComboTracker;
import com.jigneshgaming.frax.util.Keys;
import com.jigneshgaming.frax.util.PlaytimeTracker;
import com.jigneshgaming.frax.world.WaypointStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The running client: owns every FRAX service and receives game events. */
public final class FraxClient {
    public static final Logger LOG = LoggerFactory.getLogger("FRAX");
    private static final float BENCHMARK_DEGREES_PER_SECOND = 45;
    private static FraxClient instance;

    public final Platform platform;
    public final GameBridge game;
    public final GameState state = new GameState();
    public final ConfigManager config;
    public final GeneralSettings general = new GeneralSettings();
    public final ModuleManager modules;
    public final HudLayouts layouts;
    public final HudRenderer hud;
    public final ProfileManager profiles;
    public final WaypointStore waypoints;
    public final PlaytimeTracker playtime;
    public final FrameStats frames = new FrameStats();
    public final Benchmark benchmark = new Benchmark();
    public final ClickTracker clicks = new ClickTracker(System::currentTimeMillis);
    public final ComboTracker combo = new ComboTracker();
    public long ticks;
    public boolean hudEditorOpen;
    private Supplier<FraxScreen> pendingScreen;
    private Integer hurtTint;

    private final boolean firstRun;
    private boolean started;
    private boolean welcomed;
    private DeviceInfo device;
    private final Map<String, String> moduleErrors = new LinkedHashMap<>();
    private int benchmarkDelay = -1;
    private int benchmarkSeconds;
    private double benchmarkTurned;
    private long lastBenchmarkFrame;

    private FraxClient(Platform platform, GameBridge game) {
        this.platform = platform;
        this.game = game;
        this.config = new ConfigManager(platform.configDir(), platform.minecraftVersion());
        this.firstRun = !Files.exists(config.versionFile("config.json"));
        this.modules = new ModuleManager(this, config, general);
        registerModules();
        modules.load();
        this.layouts = new HudLayouts(config, modules);
        this.hud = new HudRenderer(this);
        this.profiles = new ProfileManager(config, modules, game.options());
        this.waypoints = new WaypointStore(config);
        this.playtime = new PlaytimeTracker(config, System::currentTimeMillis);
    }

    /** Called once from the mod entrypoint, before the game window is ready. */
    public static synchronized FraxClient init(Platform platform, GameBridge game) {
        if (instance == null) {
            instance = new FraxClient(platform, game);
            LOG.info("[FRAX] {} {} by {} loaded for Minecraft {}", FraxConstants.NAME, FraxConstants.VERSION,
                    FraxConstants.CREATOR, platform.minecraftVersion());
        }
        return instance;
    }

    public static FraxClient get() {
        return instance;
    }

    private void registerModules() {
        // Performance
        modules.register(new PerfModules.SmartBoost());
        modules.register(new PerfModules.FpsEngine());
        modules.register(new PerfModules.LowEndMode());
        modules.register(new PerfModules.ChunkOptimizer());
        modules.register(new PerfModules.Stabilizer());
        modules.register(new VisualModules.Particles());
        modules.register(new PerfModules.EntityOptimizer());
        modules.register(new PerfModules.AnimationOptimizer());
        modules.register(new PerfModules.BackgroundOptimizer());
        modules.register(new InfoHuds.Memory());
        modules.register(new VisualHuds.Performance());
        tool("diagnostics", "Performance Diagnostics", "Device, frame times, performance mods and advice.",
                Category.PERFORMANCE, from -> new DiagnosticsScreen(this, from));
        tool("auto_config", "Graphics Auto Config", "Pick the best profile for this device.",
                Category.PERFORMANCE, from -> new DiagnosticsScreen(this, from));
        tool("distance_advisor", "Render Distance Advisor", "Advice from your hardware and frame times.",
                Category.PERFORMANCE, from -> new DiagnosticsScreen(this, from));
        tool("benchmark", "FPS Benchmark", "Measure average and 1% low FPS.", Category.PERFORMANCE,
                from -> new BenchmarkScreen(this, from));

        // PvP
        modules.register(new VisualHuds.Keystrokes());
        modules.register(new InfoHuds.Cps());
        modules.register(new InfoHuds.Combo());
        modules.register(new PvpModules.Crosshair());
        modules.register(new PvpModules.HitColor());
        modules.register(new PvpModules.ToggleSprint());
        modules.register(new PvpModules.ToggleSneak());
        modules.register(new PvpModules.Zoom());
        modules.register(new PvpModules.Freelook());
        modules.register(new PvpModules.FovChanger());
        modules.register(new PvpModules.BossBar());
        modules.register(new PvpModules.Scoreboard());
        modules.register(new VisualModules.LowFire());

        // HUD
        modules.register(new SmartHud());
        modules.register(new InfoHuds.Fps());
        modules.register(new InfoHuds.Ping());
        modules.register(new InfoHuds.Coordinates());
        modules.register(new VisualHuds.Compass());
        modules.register(new VisualHuds.Armor());
        modules.register(new VisualHuds.Potions());
        modules.register(new InfoHuds.ItemCounter());
        tool("hud_editor", "HUD Editor", "Move, resize and style HUD elements.", Category.HUD,
                from -> new HudEditorScreen(this, from));

        // Visual
        modules.register(new VisualModules.MainMenu());
        modules.register(new VisualModules.LoadingScreen());
        modules.register(new VisualModules.Nametags());
        modules.register(new VisualModules.Chat());
        modules.register(new VisualModules.TabList());
        modules.register(new VisualModules.WeatherHider());
        modules.register(new VisualModules.Fog());
        modules.register(new VisualModules.ViewModel());

        // World
        modules.register(new WorldModules.Waypoints());
        modules.register(new WorldModules.DeathWaypoints());
        tool("waypoint_manager", "Waypoint Manager", "List, hide and delete waypoints.", Category.WORLD,
                from -> new WaypointsScreen(this, from));
        modules.register(new WorldModules.Minimap());
        modules.register(new InfoHuds.WorldInfo());
        modules.register(new InfoHuds.Biome());
        modules.register(new InfoHuds.DayCounter());
        modules.register(new InfoHuds.Time());
        modules.register(new InfoHuds.Weather());
        modules.register(new InfoHuds.LightLevel());
        modules.register(new WorldModules.LightOverlay());
        modules.register(new WorldModules.ChunkBorders());
        modules.register(new InfoHuds.ItemTracker());

        // Utility
        modules.register(new InfoHuds.Stopwatch());
        modules.register(new InfoHuds.Playtime());
        modules.register(new ScreenshotTool());
        tool("screenshot_manager", "Screenshot Manager", "Browse and delete screenshots.", Category.UTILITY,
                from -> new ScreenshotsScreen(this, from));
        modules.register(new ToolModule("resource_packs", "Resource Pack Manager", "Choose and order resource packs.",
                Category.UTILITY, from -> game.openVanilla(VanillaScreen.RESOURCE_PACKS, from)));
        tool("mod_manager", "Mod Manager", "Installed mods and versions.", Category.UTILITY,
                from -> new ModListScreen(this, from));

        // Settings
        tool("quick_settings", "Quick Settings", "The most used video options.", Category.SETTINGS,
                from -> new QuickSettingsScreen(this, from));
        tool("profiles", "Performance Profiles", "Potato to Quality, plus your own.", Category.SETTINGS,
                from -> new ProfilesScreen(this, from));
        tool("keybinds", "Keybind Manager", "All FRAX keys and conflicts.", Category.SETTINGS,
                from -> new KeybindsScreen(this, from));
        tool("config_backup", "Configuration Backup", "Back up, export, restore or reset.", Category.SETTINGS,
                from -> new ConfigScreen(this, from));
    }

    private void tool(String id, String name, String description, Category category,
                      Function<FraxScreen, FraxScreen> screen) {
        modules.register(new ToolModule(id, name, description, category, from -> game.openScreen(screen.apply(from))));
    }

    /** Runs once the game is fully started (options and renderer exist). */
    public void start() {
        if (started) {
            return;
        }
        started = true;
        modules.activate();
        LOG.info("[FRAX] started: {}", device().summary());
        if (firstRun) {
            modules.save();
        }
    }

    public boolean started() {
        return started;
    }

    public DeviceInfo device() {
        if (device == null || device.gpu().isEmpty()) {
            device = DeviceInfo.detect(platform);
        }
        return device;
    }

    public void tick() {
        start();
        ticks++;
        game.readState(state);
        if (pendingScreen != null) {
            if (!game.screenOpen()) {
                game.openScreen(pendingScreen.get());
            }
            pendingScreen = null;
        }
        if (game.onTitleScreen() && modules.get(VisualModules.MainMenu.class).enabled()) {
            game.openScreen(new MainMenuScreen(this));
        }
        Integer tint = Hooks.hitColor();
        if (!Objects.equals(tint, hurtTint)) {
            game.setHurtTint(tint);
            hurtTint = tint;
        }
        PvpModules.Zoom zoom = modules.get(PvpModules.Zoom.class);
        PvpModules.Freelook freelook = modules.get(PvpModules.Freelook.class);
        if (game.screenOpen() || !state.inWorld) {
            zoom.setActive(false);
            freelook.setActive(false);
        }
        if (state.inWorld && !welcomed) {
            welcomed = true;
            welcome();
        }
        combo.tick(state.hurtTime);
        for (Module m : List.copyOf(modules.all())) {
            if (m.enabled()) {
                m.guard(m::onTick);
            }
        }
        playtime.tick();
        if (benchmarkDelay > 0 && --benchmarkDelay == 0) {
            beginBenchmark();
        }
        if (benchmark.running() && !state.inWorld) {
            benchmark.cancel();
        }
    }

    private void welcome() {
        if (!general.welcome.get()) {
            return;
        }
        game.localMessage("[FRAX] " + FraxConstants.NAME + " V1.0 by " + FraxConstants.CREATOR + " - press "
                + Keys.name(general.menuKey.get()) + " for the menu.");
        if (firstRun) {
            Profile p = profiles.byId(AutoConfig.recommend(device()).profileId());
            if (p != null) {
                game.localMessage("[FRAX] Suggested for this device: " + p.name()
                        + ". Apply it in Menu > Performance Diagnostics.");
            }
        }
    }

    /** Called once per rendered frame. */
    public void frame() {
        long now = System.nanoTime();
        frames.frame(now);
        if (benchmark.running()) {
            double seconds = Math.min(0.25, (now - lastBenchmarkFrame) / 1e9);
            lastBenchmarkFrame = now;
            double turn = BENCHMARK_DEGREES_PER_SECOND * seconds;
            benchmarkTurned += turn;
            game.turnPlayer((float) turn);
            FrameStats.Summary result = benchmark.frame(now);
            if (result != null) {
                finishBenchmark(result);
            }
        }
    }

    public void renderHud(Canvas canvas) {
        if (!started) {
            return;
        }
        game.readCamera(state);
        hud.render(canvas);
    }

    public void startBenchmark(int seconds) {
        if (!state.inWorld) {
            game.localMessage("[FRAX] Join a world to run the benchmark.");
            return;
        }
        game.closeScreen();
        benchmarkSeconds = seconds;
        benchmarkDelay = 40;
        game.localMessage("[FRAX] Benchmark starts in 2 seconds; keep the game focused.");
    }

    private void beginBenchmark() {
        if (!state.inWorld || game.screenOpen()) {
            game.localMessage("[FRAX] Benchmark cancelled.");
            return;
        }
        long now = System.nanoTime();
        lastBenchmarkFrame = now;
        benchmarkTurned = 0;
        benchmark.start(benchmarkSeconds, now);
    }

    private void finishBenchmark(FrameStats.Summary s) {
        // Face the original direction again.
        game.turnPlayer((float) -(benchmarkTurned % 360));
        int distance = (int) Math.round(game.options().get(Option.RENDER_DISTANCE));
        Benchmark.Result r = Benchmark.record(config, s, benchmarkSeconds, distance, profiles.active());
        game.localMessage("[FRAX] Benchmark: " + r.line());
    }

    public void onKey(int key, int action, int modifiers) {
        if (!started || key == Keys.NONE || key <= 0) {
            return;
        }
        PvpModules.Zoom zoom = modules.get(PvpModules.Zoom.class);
        PvpModules.Freelook freelook = modules.get(PvpModules.Freelook.class);
        if (action == 0) {
            if (key == zoom.key.get()) {
                zoom.setActive(false);
            }
            if (key == freelook.key.get()) {
                freelook.setActive(false);
            }
            return;
        }
        // F3 combinations belong to vanilla.
        if (action != 1 || !state.inWorld || game.screenOpen() || game.isKeyDown(Keys.F3)) {
            return;
        }
        // Screens open on the next tick, so vanilla never forwards this key press to them.
        if (key == general.menuKey.get()) {
            pendingScreen = () -> new ModMenuScreen(this, null);
            return;
        }
        if (key == general.quickKey.get()) {
            pendingScreen = () -> new QuickSettingsScreen(this, null);
            return;
        }
        if (key == general.editorKey.get()) {
            pendingScreen = () -> new HudEditorScreen(this, null);
            return;
        }
        if (key == general.layoutKey.get()) {
            layouts.setActive(layouts.active().equals(HudLayouts.PVP) ? HudLayouts.SURVIVAL : HudLayouts.PVP);
            layouts.save();
            game.localMessage("[FRAX] HUD layout: " + layouts.active());
        }
        if (key == zoom.key.get()) {
            zoom.setActive(true);
        }
        if (key == freelook.key.get()) {
            freelook.setActive(true);
        }
        WorldModules.Waypoints wp = modules.get(WorldModules.Waypoints.class);
        if (wp.enabled() && key == wp.addKey.get()) {
            wp.guard(() -> {
                var added = wp.addHere(null);
                game.localMessage("[FRAX] " + added.name + " saved at " + added.x + " " + added.y + " " + added.z);
            });
        }
        InfoHuds.Stopwatch stopwatch = modules.get(InfoHuds.Stopwatch.class);
        if (stopwatch.enabled()) {
            stopwatch.onKey(key);
        }
        ScreenshotTool shot = modules.get(ScreenshotTool.class);
        if (key == shot.key.get()) {
            shot.guard(shot::capture);
        }
        for (Module m : List.copyOf(modules.all())) {
            if (m.toggleKey.get() == key) {
                m.setEnabled(!m.enabled());
                modules.save();
                game.localMessage("[FRAX] " + m.name + (m.enabled() ? " enabled" : " disabled"));
            }
        }
    }

    public void onMouseButton(int button, int action) {
        if (action == 1 && started && state.inWorld && !game.screenOpen()) {
            clicks.click(button);
        }
    }

    /** The local player attacked a living entity. */
    public void onAttack(int entityId) {
        combo.hit(entityId);
        SmartHud smart = modules.get(SmartHud.class);
        if (smart.enabled()) {
            smart.onCombat();
        }
    }

    public void requestScreenshot() {
        ScreenshotTool shot = modules.get(ScreenshotTool.class);
        shot.guard(shot::capture);
    }

    public void applyRecommendedProfile() {
        Profile p = profiles.byId(AutoConfig.recommend(device()).profileId());
        if (p != null) {
            profiles.apply(p);
        }
    }

    public void recordModuleError(String id, Throwable e) {
        String message = e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
        if (moduleErrors.put(id, message) == null && started && state.inWorld) {
            game.localMessage("[FRAX] " + id + " hit an error and may have been disabled. See diagnostics.");
        }
    }

    /** Exceptions caught from modules, by module id. */
    public Map<String, String> moduleErrors() {
        return Map.copyOf(moduleErrors);
    }

    /** Warnings shown in diagnostics. */
    public List<String> problems() {
        List<String> out = new ArrayList<>(config.warnings());
        moduleErrors.forEach((id, message) -> out.add(id + ": " + message));
        for (Module m : modules.all()) {
            if (m.blockedReason() != null) {
                out.add(m.name + ": " + m.blockedReason());
            }
        }
        return out;
    }

    public void saveAll() {
        modules.save();
        layouts.save();
        profiles.save();
        waypoints.save();
        playtime.save();
    }

    private void reload() {
        modules.load();
        layouts.reload();
        profiles.reload();
        waypoints.reload();
    }

    public void importConfig(Path zip) throws IOException {
        config.importZip(zip);
        reload();
    }

    public void resetAll() throws IOException {
        config.resetAll();
        reload();
        saveAll();
    }

    /** Game is closing: restore temporary option changes and save. */
    public void shutdown() {
        if (!started) {
            return;
        }
        benchmark.cancel();
        for (Module m : modules.all()) {
            if (m.enabled()) {
                m.guard(m::onShutdown);
            }
        }
        saveAll();
        game.options().save();
    }
}
