package com.jigneshgaming.frax;

import com.jigneshgaming.frax.modules.PerfModules;
import com.jigneshgaming.frax.modules.PvpModules;
import com.jigneshgaming.frax.modules.VisualModules;

/**
 * Entry points for the version adapters' mixins. Every method is safe to call
 * before FRAX has started (it then behaves like vanilla).
 */
public final class Hooks {
    private Hooks() {
    }

    private static <T extends com.jigneshgaming.frax.module.Module> T on(Class<T> type) {
        FraxClient c = FraxClient.get();
        if (c == null) {
            return null;
        }
        T m = c.modules.get(type);
        return m != null && m.enabled() ? m : null;
    }

    public static double modifyFov(double fov) {
        PvpModules.FovChanger changer = on(PvpModules.FovChanger.class);
        if (changer != null) {
            fov *= changer.multiplier();
        }
        PvpModules.Zoom zoom = on(PvpModules.Zoom.class);
        if (zoom != null) {
            fov /= zoom.zoomLevel(System.nanoTime());
        }
        fov = Math.min(170, fov);
        FraxClient c = FraxClient.get();
        if (c != null) {
            c.state.fov = fov;
        }
        return fov;
    }

    /** Mouse movement multiplier so zoomed aiming stays precise. */
    public static double mouseSensitivity() {
        PvpModules.Zoom zoom = on(PvpModules.Zoom.class);
        return zoom != null && zoom.currentLevel() > 1 ? 1 / Math.sqrt(zoom.currentLevel()) : 1;
    }

    public static boolean cancelScroll(double amount) {
        PvpModules.Zoom zoom = on(PvpModules.Zoom.class);
        return zoom != null && zoom.onScroll(Math.signum(amount));
    }

    public static boolean freelookActive() {
        PvpModules.Freelook f = on(PvpModules.Freelook.class);
        return f != null && f.active();
    }

    public static void freelookTurn(double dx, double dy) {
        PvpModules.Freelook f = on(PvpModules.Freelook.class);
        if (f != null) {
            f.turn(dx, dy);
        }
    }

    public static float freelookYaw() {
        PvpModules.Freelook f = on(PvpModules.Freelook.class);
        return f == null ? 0 : f.yaw();
    }

    public static float freelookPitch() {
        PvpModules.Freelook f = on(PvpModules.Freelook.class);
        return f == null ? 0 : f.pitch();
    }

    public static boolean allowParticle(String id) {
        VisualModules.Particles p = on(VisualModules.Particles.class);
        return p == null || p.allow(id);
    }

    public static boolean particleFilterActive() {
        return on(VisualModules.Particles.class) != null;
    }

    public static boolean entityFilterActive() {
        return on(PerfModules.EntityOptimizer.class) != null;
    }

    public static boolean shouldRenderEntity(String typeId, double distanceSq) {
        PerfModules.EntityOptimizer e = on(PerfModules.EntityOptimizer.class);
        return e == null || e.shouldRender(typeId, distanceSq);
    }

    public static boolean skipTextureAnimation() {
        return on(PerfModules.AnimationOptimizer.class) != null;
    }

    public static boolean replaceCrosshair() {
        FraxClient c = FraxClient.get();
        return on(PvpModules.Crosshair.class) != null && !c.state.debugOpen && !"spectator".equals(c.state.gameMode);
    }

    /** ARGB hurt tint, or {@code null} for vanilla. */
    public static Integer hitColor() {
        PvpModules.HitColor h = on(PvpModules.HitColor.class);
        return h == null ? null : h.overlayColor();
    }

    public static boolean hideBossBar() {
        PvpModules.BossBar b = on(PvpModules.BossBar.class);
        return b != null && b.hide.get();
    }

    public static float bossBarScale() {
        PvpModules.BossBar b = on(PvpModules.BossBar.class);
        return b == null ? 1f : b.scale.get().floatValue();
    }

    public static int bossBarOffset() {
        PvpModules.BossBar b = on(PvpModules.BossBar.class);
        return b == null ? 0 : b.offset.asInt();
    }

    public static boolean hideScoreboard() {
        PvpModules.Scoreboard s = on(PvpModules.Scoreboard.class);
        return s != null && s.hide.get();
    }

    public static float scoreboardScale() {
        PvpModules.Scoreboard s = on(PvpModules.Scoreboard.class);
        return s == null ? 1f : s.scale.get().floatValue();
    }

    public static int scoreboardOffset() {
        PvpModules.Scoreboard s = on(PvpModules.Scoreboard.class);
        return s == null ? 0 : s.offset.asInt();
    }

    public static boolean numericPing() {
        return on(VisualModules.TabList.class) != null;
    }

    /** Fog is only removed while nothing else limits sight, so it gives no blindness bypass. */
    public static boolean noFog() {
        FraxClient c = FraxClient.get();
        return on(VisualModules.Fog.class) != null && c.state.clearVision;
    }

    public static boolean hideWeather() {
        return on(VisualModules.WeatherHider.class) != null;
    }

    public static float lowFireOffset() {
        VisualModules.LowFire f = on(VisualModules.LowFire.class);
        return f == null ? 0f : f.offset.get().floatValue();
    }

    /** {x, y, z, scale} for the first person item, or {@code null}. */
    public static float[] viewModel() {
        VisualModules.ViewModel v = on(VisualModules.ViewModel.class);
        return v == null ? null : new float[]{v.x.get().floatValue(), v.y.get().floatValue(),
                v.z.get().floatValue(), v.scale.get().floatValue()};
    }

    public static boolean showOwnNametag() {
        VisualModules.Nametags n = on(VisualModules.Nametags.class);
        return n != null && n.own.get();
    }

    public static String chatPrefix() {
        VisualModules.Chat c = on(VisualModules.Chat.class);
        return c == null ? null : c.prefix();
    }

    public static boolean customLoadingScreen() {
        FraxClient c = FraxClient.get();
        if (c == null) {
            return true;
        }
        VisualModules.LoadingScreen l = c.modules.get(VisualModules.LoadingScreen.class);
        // Asked while the game is still loading, before modules are activated.
        return l == null || c.modules.wants(l.id);
    }

    public static void onKey(int key, int action, int modifiers) {
        FraxClient c = FraxClient.get();
        if (c != null) {
            c.onKey(key, action, modifiers);
        }
    }

    public static void onMouseButton(int button, int action) {
        FraxClient c = FraxClient.get();
        if (c != null) {
            c.onMouseButton(button, action);
        }
    }
}
