package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.perf.Profile;
import com.jigneshgaming.frax.platform.GameOptions;
import com.jigneshgaming.frax.platform.Option;
import java.util.List;

/** The most used video settings in one small panel. */
public class QuickSettingsScreen extends PanelScreen {
    private static final String[] GRAPHICS = {"Fast", "Fancy", "Fabulous"};
    private static final String[] PARTICLES = {"All", "Decreased", "Minimal"};
    private static final String[] CLOUDS = {"Off", "Fast", "Fancy"};
    private boolean changed;

    public QuickSettingsScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Quick settings");
    }

    @Override
    protected int preferredWidth() {
        return 260;
    }

    @Override
    protected int buildFooter(int y) {
        return footerRow(y, "FRAX menu", (Runnable) () -> frax.game.openScreen(new ModMenuScreen(frax, this)),
                "HUD editor", (Runnable) () -> frax.game.openScreen(new HudEditorScreen(frax, this)));
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        GameOptions o = frax.game.options();
        int y = 0;
        body.add(new Widgets.Label(0, y + 3, w - 110, () -> "Profile"));
        body.add(new Widgets.Cycle(w - 104, y, 102, 14, () -> {
            Profile p = frax.profiles.byId(frax.profiles.active());
            return p == null ? "Custom" : p.name();
        }, this::nextProfile));
        y += 18;
        y = slider(body, y, w, o, Option.RENDER_DISTANCE, 1, 32);
        y = slider(body, y, w, o, Option.MAX_FPS, 10, 260);
        y = slider(body, y, w, o, Option.GUI_SCALE, 1, 6);
        y = cycle(body, y, w, o, Option.GRAPHICS, GRAPHICS);
        y = cycle(body, y, w, o, Option.PARTICLES, PARTICLES);
        y = cycle(body, y, w, o, Option.CLOUDS, CLOUDS);
        y = toggle(body, y, w, o, Option.VSYNC);
        y = toggle(body, y, w, o, Option.ENTITY_SHADOWS);
        y = toggle(body, y, w, o, Option.VIEW_BOBBING);
        body.reserve(y);
    }

    private void nextProfile() {
        List<Profile> all = frax.profiles.all();
        int i = 0;
        for (int k = 0; k < all.size(); k++) {
            if (all.get(k).id().equals(frax.profiles.active())) {
                i = k + 1;
            }
        }
        frax.profiles.apply(all.get(i % all.size()));
        requestRebuild();
    }

    private int slider(ScrollPanel body, int y, int w, GameOptions o, Option option, double step, double max) {
        if (Double.isNaN(o.get(option))) {
            return y;
        }
        body.add(new Widgets.Slider(0, y, w - 2, option.label, option.min, max, step, () -> o.get(option), v -> {
            o.set(option, v);
            changed = true;
        }));
        return y + 22;
    }

    private int cycle(ScrollPanel body, int y, int w, GameOptions o, Option option, String[] names) {
        if (Double.isNaN(o.get(option))) {
            return y;
        }
        body.add(new Widgets.Label(0, y + 3, w - 110, () -> option.label));
        body.add(new Widgets.Cycle(w - 104, y, 102, 14,
                () -> names[Math.max(0, Math.min(names.length - 1, (int) Math.round(o.get(option))))], () -> {
            o.set(option, (Math.round(o.get(option)) + 1) % names.length);
            changed = true;
        }));
        return y + 18;
    }

    private int toggle(ScrollPanel body, int y, int w, GameOptions o, Option option) {
        if (Double.isNaN(o.get(option))) {
            return y;
        }
        body.add(new Widgets.Label(0, y + 1, w - 30, () -> option.label));
        body.add(new Widgets.Toggle(w - 24, y, () -> o.get(option) >= 0.5, v -> {
            o.set(option, v ? 1 : 0);
            changed = true;
        }));
        return y + 16;
    }

    @Override
    public void removed() {
        if (changed) {
            frax.game.options().save();
            changed = false;
        }
    }
}
