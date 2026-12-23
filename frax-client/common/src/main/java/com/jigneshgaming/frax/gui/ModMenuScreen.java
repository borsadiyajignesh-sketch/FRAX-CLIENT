package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.FraxConstants;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.HudModule;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.module.ToolModule;
import com.jigneshgaming.frax.perf.Profile;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.util.Keys;
import java.util.List;

/** The Right Shift menu: categories, search, favourites and per-module settings. */
public class ModMenuScreen extends FraxScreen {
    private static Category lastCategory;
    private static boolean lastFavorites;
    private static double listScroll;

    private String query = "";
    private Module selected;
    private double settingsScroll;
    private int px;
    private int py;
    private int pw;
    private int ph;

    public ModMenuScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent);
    }

    public ModMenuScreen(FraxClient frax, FraxScreen parent, Category category) {
        this(frax, parent);
        lastCategory = category;
        lastFavorites = false;
        listScroll = 0;
    }

    /** Shows the settings of one module directly. */
    public void select(Module module) {
        selected = module;
        settingsScroll = 0;
        requestRebuild();
    }

    @Override
    protected void build() {
        pw = Math.min(440, width - 8);
        ph = Math.min(280, height - 8);
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        int searchW = Math.min(130, pw / 3);
        Widgets.TextInput search = new Widgets.TextInput(px + pw - searchW - 24, py + 4, searchW, query,
                "Search...", 40);
        search.id = "search";
        search.onChange = s -> {
            query = s;
            selected = null;
            listScroll = 0;
            requestRebuild();
        };
        input(search);
        add(new Widgets.Button(px + pw - 20, py + 4, 16, 16, "x", this::close));

        int side = pw < 300 ? 62 : 82;
        ScrollPanel nav = add(new ScrollPanel(px + 4, py + 26, side, ph - 26 - 16));
        int y = 0;
        y = navButton(nav, y, side, "All", null, false);
        y = navButton(nav, y, side, "★ Favorites", null, true);
        for (Category cat : Category.values()) {
            y = navButton(nav, y, side, cat.label, cat, false);
        }

        int cx = px + side + 10;
        int cw = pw - side - 14;
        ScrollPanel content = add(new ScrollPanel(cx, py + 26, cw, ph - 26 - 16));
        if (selected != null) {
            content.onScroll = v -> settingsScroll = v;
            buildSettings(content, cw - 4);
            content.setScroll(settingsScroll);
        } else {
            content.onScroll = v -> listScroll = v;
            buildList(content, cw - 4);
            content.setScroll(listScroll);
        }
    }

    private int navButton(ScrollPanel nav, int y, int w, String label, Category category, boolean favorites) {
        boolean active = query.isEmpty() && favorites == lastFavorites && category == lastCategory;
        nav.add(new Widgets.Button(0, y, w - 3, 14, label, () -> {
            lastCategory = category;
            lastFavorites = favorites;
            selected = null;
            query = "";
            listScroll = 0;
            requestRebuild();
        })).selected(active);
        return y + 15;
    }

    private void buildList(ScrollPanel content, int w) {
        List<Module> modules = frax.modules.search(query, lastCategory, lastFavorites && query.isEmpty());
        int y = 0;
        if (query.isEmpty() && lastCategory == Category.SETTINGS && !lastFavorites) {
            y = settingRows(content, frax.general.all(), y, w, () -> frax.modules.save());
            y += 4;
        }
        if (query.isEmpty() && lastCategory == Category.PERFORMANCE && !lastFavorites) {
            content.add(new Widgets.Button(0, y, w, 15, () -> "Profile: " + profileName() + "  (change)",
                    () -> frax.game.openScreen(new ProfilesScreen(frax, this))));
            y += 18;
        }
        if (modules.isEmpty()) {
            content.add(new Widgets.Label(2, y + 4, w, () -> lastFavorites && query.isEmpty()
                    ? "No favorites yet. Click ☆ on a module."
                    : query.isEmpty() && lastCategory == Category.AI ? "FRAX AI is not built yet."
                    : "No matching modules.").muted());
            return;
        }
        for (Module m : modules) {
            content.add(new ModuleRow(m, 0, y, w));
            y += 25;
        }
    }

    private String profileName() {
        Profile p = frax.profiles.byId(frax.profiles.active());
        return p == null ? "none" : p.name();
    }

    private void buildSettings(ScrollPanel content, int w) {
        Module m = selected;
        content.add(new Widgets.Button(0, 0, 44, 14, "< Back", () -> {
            selected = null;
            requestRebuild();
        }));
        content.add(new Widgets.Label(50, 2, w - 80, () -> m.name));
        if (!(m instanceof ToolModule)) {
            content.add(new Widgets.Toggle(w - 24, 2, m::enabled, v -> {
                m.setEnabled(v);
                frax.modules.save();
            }));
        }
        int y = 18;
        content.add(new TextBlock(0, y, w, m.description, true));
        y += 22;
        if (m.blockedReason() != null) {
            content.add(new TextBlock(0, y, w, "Unavailable: " + m.blockedReason(), false).danger());
            y += 22;
        }
        if (m.note() != null) {
            content.add(new TextBlock(0, y, w, m.note(), true));
            y += 22;
        }
        y = settingRows(content, m.settings().stream().filter(s -> !s.id.equals("saved")).toList(), y, w,
                () -> frax.modules.save());
        if (!(m instanceof ToolModule)) {
            y = keyRow(content, m.toggleKey, y, w, () -> frax.modules.save());
        }
        if (m instanceof HudModule) {
            content.add(new Widgets.Button(0, y + 2, w, 15, "Edit position in HUD editor",
                    () -> frax.game.openScreen(new HudEditorScreen(frax, this))));
            y += 20;
        }
        if (!m.settings().isEmpty()) {
            content.add(new Widgets.Button(0, y + 2, w, 15, "Reset settings to defaults", () -> {
                m.resetSettings();
                frax.modules.save();
                toast(m.name + " reset");
                requestRebuild();
            }));
            y += 20;
        }
        content.reserve(y + 4);
    }

    private int keyRow(ScrollPanel content, Setting.Key key, int y, int w, Runnable changed) {
        content.add(new Widgets.Label(0, y + 3, w - 96, () -> key.name));
        content.add(new Widgets.KeyCapture(w - 92, y, 92, key::get, v -> {
            key.set(v);
            changed.run();
        }));
        return y + 18;
    }

    private int settingRows(ScrollPanel content, List<? extends Setting<?>> settings, int y, int w,
                            Runnable changed) {
        for (Setting<?> s : settings) {
            if (s instanceof Setting.Bool b) {
                content.add(new Widgets.Label(0, y + 1, w - 30, () -> b.name));
                content.add(new Widgets.Toggle(w - 24, y, b::get, v -> {
                    b.set(v);
                    changed.run();
                }));
                y += 16;
            } else if (s instanceof Setting.Num n) {
                content.add(new Widgets.Slider(0, y, w - 2, n.name, n.min, n.max, n.step, n::get, v -> {
                    n.set(v);
                    changed.run();
                }));
                y += 22;
            } else if (s instanceof Setting.Choice ch) {
                content.add(new Widgets.Label(0, y + 3, w - 96, () -> ch.name));
                content.add(new Widgets.Cycle(w - 92, y, 92, 14, () -> pretty(ch.get()), () -> {
                    ch.next();
                    changed.run();
                }));
                y += 18;
            } else if (s instanceof Setting.Color col) {
                content.add(new Widgets.Label(0, y + 1, w, () -> col.name));
                content.add(new Widgets.Swatches(0, y + 11, col::get, v -> {
                    col.set(v);
                    changed.run();
                }));
                y += 26;
            } else if (s instanceof Setting.Key k) {
                y = keyRow(content, k, y, w, changed);
            } else if (s instanceof Setting.Text t) {
                content.add(new Widgets.Label(0, y + 1, w, () -> t.name));
                Widgets.TextInput field = new Widgets.TextInput(0, y + 11, w - 2, t.get(), t.name, t.maxLength);
                field.id = "setting:" + t.id;
                field.clipboard = () -> frax.game.getClipboard();
                field.copy = v -> frax.game.setClipboard(v);
                field.onChange = v -> {
                    t.set(v);
                    changed.run();
                };
                content.add(field);
                y += 30;
            }
        }
        return y;
    }

    private static String pretty(String value) {
        return value.isEmpty() ? value : Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    @Override
    public void close() {
        frax.modules.save();
        super.close();
    }

    @Override
    public boolean keyPressed(int key, int modifiers) {
        boolean handled = super.keyPressed(key, modifiers);
        if (!handled && key == frax.general.menuKey.get()) {
            close();
            return true;
        }
        return handled;
    }

    @Override
    protected void renderBackground(Canvas c, Theme t, int mx, int my) {
        c.fill(0, 0, width, height, 0x80000000);
        Draw.panel(c, px, py, pw, ph, t.background(), t.border());
        Logo.draw(c, px + 6, py + 5, 14, t.text());
        c.text("FRAX CLIENT", px + 23, py + 8, t.text(), false);
        int after = px + 23 + c.textWidth("FRAX CLIENT") + 4;
        if (after + 30 < px + pw - Math.min(130, pw / 3) - 24) {
            c.text("V" + FraxConstants.VERSION.substring(0, 3), after, py + 8, t.muted(), false);
        }
        c.fill(px + 4, py + 23, px + pw - 4, py + 24, t.border());
        String footer = "Made by " + FraxConstants.CREATOR;
        c.text(footer, px + 6, py + ph - 11, t.muted(), false);
        String hint = Keys.name(frax.general.menuKey.get()) + " to close";
        if (c.textWidth(footer) + c.textWidth(hint) + 20 < pw) {
            Draw.right(c, hint, px + pw - 6, py + ph - 11, t.muted());
        }
    }

    /** One module in the list: star, name, description, settings and toggle. */
    private class ModuleRow extends Widget {
        private final Module module;

        ModuleRow(Module module, int x, int y, int w) {
            super(x, y, w, 23);
            this.module = module;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            boolean hover = contains(mx, my);
            Draw.panel(c, x, y, w, h, hover ? t.panelHover() : t.panel(), t.border());
            boolean blocked = module.blockedReason() != null;
            c.text(module.favorite ? "★" : "☆", x + 4, y + 8, module.favorite ? t.accent() : t.muted(), false);
            int textW = w - 16 - 40;
            c.text(Draw.ellipsize(c, module.name, textW), x + 16, y + 3, blocked ? t.muted() : t.text(), false);
            String desc = blocked ? "Unavailable: " + module.blockedReason() : module.description;
            c.text(Draw.ellipsize(c, desc, textW), x + 16, y + 13, blocked ? t.warning() : t.muted(), false);
            if (module instanceof ToolModule) {
                Draw.panel(c, x + w - 36, y + 5, 31, 13, t.accent(), 0);
                Draw.centered(c, "Open", x + w - 20, y + 8, t.onAccent());
            } else {
                boolean on = module.enabled();
                Draw.panel(c, x + w - 27, y + 6, 22, 11, on ? t.accent() : t.panel(), on ? t.accent() : t.muted());
                int knob = on ? x + w - 15 : x + w - 25;
                c.fill(knob, y + 8, knob + 8, y + 15, on ? t.onAccent() : t.muted());
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (mx < x + 15) {
                module.favorite = !module.favorite;
                frax.modules.save();
                requestRebuild();
            } else if (module instanceof ToolModule tool) {
                tool.open(ModMenuScreen.this);
            } else if (mx >= x + w - 32 && button == 0) {
                module.setEnabled(!module.enabled());
                if (module.blockedReason() != null) {
                    toast(module.blockedReason());
                }
                frax.modules.save();
            } else {
                select(module);
            }
            return true;
        }
    }

    /** Up to two wrapped lines of text. */
    static class TextBlock extends Widget {
        private final String text;
        private final boolean muted;
        private boolean danger;

        TextBlock(int x, int y, int w, String text, boolean muted) {
            super(x, y, w, 20);
            this.text = text;
            this.muted = muted;
        }

        TextBlock danger() {
            danger = true;
            return this;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            List<String> lines = Draw.wrap(c, text, w);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                String line = i == 1 && lines.size() > 2 ? Draw.ellipsize(c, lines.get(i) + "...", w) : lines.get(i);
                c.text(line, x, y + i * 10, danger ? t.danger() : muted ? t.muted() : t.text(), false);
            }
        }
    }
}
