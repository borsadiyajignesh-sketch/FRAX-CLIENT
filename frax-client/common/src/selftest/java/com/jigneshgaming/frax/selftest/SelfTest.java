package com.jigneshgaming.frax.selftest;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.Hooks;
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
import com.jigneshgaming.frax.mc.Client;
import com.jigneshgaming.frax.mc.McScreen;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.ToolModule;
import com.jigneshgaming.frax.modules.PvpModules;
import com.jigneshgaming.frax.modules.WorldModules;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.MixinEnvironment;

/**
 * Runs the real client through FRAX: title screen, every FRAX screen, a new
 * flat world, the HUD with every module on, zoom, freelook and a resource
 * reload. Screenshots land in the run directory; the process exits non-zero on
 * any failure.
 */
public final class SelfTest implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("FRAX-SELFTEST");
    /** Longest any single wait may take, in client ticks. */
    private static final int TIMEOUT_TICKS = 20 * 180;

    private record Step(String name, BooleanSupplier ready, Runnable action) {
    }

    private final Deque<Step> steps = new ArrayDeque<>();
    private final List<String> failures = new ArrayList<>();
    private int waited;
    private boolean planned;
    private double baseFov;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("frax.selftest")) {
            return;
        }
        watchdog(12 * 60);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static void watchdog(int seconds) {
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(seconds * 1000L);
            } catch (InterruptedException e) {
                return;
            }
            LOG.error("SELFTEST FAILED: no result after {} s", seconds);
            Thread.getAllStackTraces().forEach((t, stack) -> {
                StringBuilder s = new StringBuilder(t.getName());
                for (StackTraceElement frame : stack) {
                    s.append("\n    at ").append(frame);
                }
                LOG.error("{}", s);
            });
            Runtime.getRuntime().halt(2);
        }, "frax-selftest-watchdog");
        thread.setDaemon(true);
        thread.start();
    }

    private void tick(Minecraft mc) {
        FraxClient frax = FraxClient.get();
        if (frax == null) {
            return;
        }
        if (!planned) {
            planned = true;
            plan(mc, frax);
        }
        Step step = steps.peek();
        if (step == null) {
            return;
        }
        try {
            if (!step.ready.getAsBoolean()) {
                if (++waited > TIMEOUT_TICKS) {
                    Object screen = Client.screen();
                    fail("timed out waiting for " + step.name + " (screen: "
                            + (screen == null ? "none" : screen.getClass().getName()) + ")", null);
                    finish(mc);
                }
                return;
            }
            steps.poll();
            waited = 0;
            LOG.info("SELFTEST step: {}", step.name);
            step.action.run();
        } catch (Throwable e) {
            fail(step.name, e);
            if (steps.peek() == step) {
                steps.poll();
            }
        }
    }

    private void fail(String what, Throwable e) {
        String message = e == null ? what : what + ": " + e;
        failures.add(message);
        LOG.error("SELFTEST problem: {}", message, e);
    }

    private void then(String name, Runnable action) {
        steps.add(new Step(name, () -> true, action));
    }

    private void when(String name, BooleanSupplier ready, Runnable action) {
        steps.add(new Step(name, ready, action));
    }

    private void pause(int ticks) {
        int[] left = {ticks};
        steps.add(new Step("pause", () -> --left[0] <= 0, () -> {
        }));
    }

    private void shot(String label) {
        pause(10);
        then("screenshot " + label, () -> FraxClient.get().game.takeScreenshot());
        pause(25);
    }

    private static FraxScreen fraxScreen() {
        return Client.screen() instanceof McScreen screen ? screen.frax() : null;
    }

    private void check(String what, boolean ok) {
        if (ok) {
            LOG.info("SELFTEST ok: {}", what);
        } else {
            fail("check failed: " + what, null);
        }
    }

    private void screen(FraxClient frax, String label, Function<FraxScreen, FraxScreen> factory) {
        then("open " + label, () -> {
            FraxScreen screen = factory.apply(null);
            frax.game.openScreen(screen);
        });
        pause(10);
        then("check " + label, () -> check(label + " is open", fraxScreen() != null));
        shot(label);
    }

    private void command(Minecraft mc, String command) {
        then("/" + command, () -> mc.getConnection().sendCommand(command));
        pause(3);
    }

    private void plan(Minecraft mc, FraxClient frax) {
        when("title screen", () -> !Client.overlayOpen() && (Client.screen() instanceof TitleScreen
                || fraxScreen() instanceof MainMenuScreen), () -> {
        });
        pause(60);
        then("check main menu", () -> check("FRAX main menu replaced the title screen",
                fraxScreen() instanceof MainMenuScreen));
        shot("main-menu");

        screen(frax, "mod-menu", p -> new ModMenuScreen(frax, new MainMenuScreen(frax)));
        screen(frax, "diagnostics", p -> new DiagnosticsScreen(frax, p));
        screen(frax, "profiles", p -> new ProfilesScreen(frax, p));
        screen(frax, "quick-settings", p -> new QuickSettingsScreen(frax, p));
        screen(frax, "keybinds", p -> new KeybindsScreen(frax, p));
        screen(frax, "config", p -> new ConfigScreen(frax, p));
        screen(frax, "mod-list", p -> new ModListScreen(frax, p));
        screen(frax, "benchmark", p -> new BenchmarkScreen(frax, p));

        then("create world", () -> {
            Client.setScreen(new TitleScreen());
            SelfTestWorld.create(mc);
        });
        when("world", () -> mc.level != null && mc.player != null && Client.screen() == null && !Client.overlayOpen(),
                () -> {
                });
        pause(100);
        command(mc, "gamerule doDaylightCycle false");
        command(mc, "time set noon");
        command(mc, "tp @s ~ ~ ~ 0 10");
        command(mc, "scoreboard objectives add frax dummy \"FRAX\"");
        command(mc, "scoreboard objectives setdisplay sidebar frax");
        command(mc, "scoreboard players set Tester frax 5");
        command(mc, "bossbar add frax:test \"FRAX CLIENT\"");
        command(mc, "bossbar set frax:test players @s");
        command(mc, "summon minecraft:zombie ~ ~ ~4 {NoAI:1b,Silent:1b}");
        command(mc, "give @s minecraft:diamond_sword");
        command(mc, "item replace entity @s armor.head with minecraft:iron_helmet");
        command(mc, "item replace entity @s armor.chest with minecraft:diamond_chestplate");
        // Without particles, which can cover the screenshots.
        command(mc, "effect give @s minecraft:speed 600 0 true");
        command(mc, "weather rain");
        pause(100);
        shot("world-default-modules");

        then("enable every module", () -> {
            for (Module module : List.copyOf(frax.modules.all())) {
                if (!(module instanceof ToolModule) && module.blockedReason() == null) {
                    module.setEnabled(true);
                }
            }
            frax.modules.get(WorldModules.Waypoints.class).addHere("Selftest");
        });
        pause(60);
        then("check HUD layout", () -> checkLayout(mc, frax));
        shot("world-all-modules");

        then("record field of view", () -> baseFov = frax.state.fov);
        then("hold zoom", () -> Hooks.onKey(frax.modules.get(PvpModules.Zoom.class).key.get(), 1, 0));
        pause(40);
        then("check zoom", () -> check("zoom narrows the field of view (" + baseFov + " -> " + frax.state.fov + ")",
                frax.state.fov < baseFov * 0.6));
        shot("zoom");
        then("release zoom", () -> Hooks.onKey(frax.modules.get(PvpModules.Zoom.class).key.get(), 0, 0));

        then("hold freelook", () -> Hooks.onKey(frax.modules.get(PvpModules.Freelook.class).key.get(), 1, 0));
        then("turn freelook", () -> frax.modules.get(PvpModules.Freelook.class).turn(600, 0));
        pause(10);
        then("check freelook", () -> {
            float turned = Math.abs(((frax.state.camYaw - frax.state.yaw) % 360 + 540) % 360 - 180);
            check("freelook turns the camera only (" + turned + " degrees)", turned > 45);
        });
        shot("freelook");
        then("release freelook", () -> Hooks.onKey(frax.modules.get(PvpModules.Freelook.class).key.get(), 0, 0));

        then("open menu with its key", () -> Hooks.onKey(frax.general.menuKey.get(), 1, 0));
        pause(10);
        then("check menu key", () -> check("menu key opens the mod menu", fraxScreen() instanceof ModMenuScreen));
        shot("world-mod-menu");
        then("close menu", () -> Client.setScreen(null));
        screen(frax, "hud-editor", p -> new HudEditorScreen(frax, p));
        screen(frax, "waypoints", p -> new WaypointsScreen(frax, p));
        screen(frax, "screenshots", p -> new ScreenshotsScreen(frax, p));
        then("close screenshots", () -> Client.setScreen(null));

        then("reload resources", () -> mc.reloadResourcePacks());
        when("loading overlay", Client::overlayOpen, () -> {
        });
        shot("loading");
        when("resources reloaded", () -> !Client.overlayOpen(), () -> {
        });
        pause(40);

        then("audit mixins", () -> MixinEnvironment.getCurrentEnvironment().audit());
        then("check modules", () -> {
            frax.moduleErrors().forEach((id, message) -> fail("module " + id + ": " + message, null));
            frax.problems().forEach(problem -> LOG.info("SELFTEST note: {}", problem));
        });
        then("finish", () -> finish(mc));
    }

    /** With every module on, the default HUD must be visible and free of overlaps. */
    private void checkLayout(Minecraft mc, FraxClient frax) {
        Map<String, int[]> drawn = new LinkedHashMap<>(frax.hud.drawn);
        int count = drawn.size();
        check("HUD is drawn with every module on (" + count + " elements)", count >= 15);
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        // Vanilla's hotbar with its hearts, and the first boss bar.
        drawn.put("(hotbar)", new int[]{width / 2 - 91, height - 39, 182, 39});
        drawn.put("(boss bar)", new int[]{width / 2 - 91, 3, 182, 14});
        List<String> ids = new ArrayList<>(drawn.keySet());
        List<String> overlaps = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                int[] a = drawn.get(ids.get(i));
                int[] b = drawn.get(ids.get(j));
                if (a[0] < b[0] + b[2] && b[0] < a[0] + a[2] && a[1] < b[1] + b[3] && b[1] < a[1] + a[3]) {
                    overlaps.add(ids.get(i) + Arrays.toString(a) + " / " + ids.get(j) + Arrays.toString(b));
                }
            }
        }
        check("default HUD elements do not overlap at " + width + "x" + height + " " + overlaps, overlaps.isEmpty());
    }

    private void finish(Minecraft mc) {
        steps.clear();
        if (failures.isEmpty()) {
            LOG.info("SELFTEST PASSED");
            mc.stop();
            return;
        }
        LOG.error("SELFTEST FAILED ({}):", failures.size());
        failures.forEach(f -> LOG.error("  {}", f));
        // Screenshots are written on another thread.
        Thread exit = new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ignored) {
                // exit anyway
            }
            Runtime.getRuntime().halt(1);
        });
        exit.start();
    }
}
