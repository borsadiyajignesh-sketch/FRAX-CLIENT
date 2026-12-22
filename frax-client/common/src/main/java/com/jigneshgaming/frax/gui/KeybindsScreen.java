package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.module.ToolModule;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.platform.VanillaScreen;
import com.jigneshgaming.frax.util.Keys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Keybind Manager: every FRAX key in one place, with conflict warnings. */
public class KeybindsScreen extends PanelScreen {
    private record Binding(String owner, Setting.Key key) {
    }

    public KeybindsScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Keybinds");
    }

    private List<Binding> bindings() {
        List<Binding> out = new ArrayList<>();
        for (Setting<?> s : frax.general.all()) {
            if (s instanceof Setting.Key k) {
                out.add(new Binding(k.name, k));
            }
        }
        for (Module m : frax.modules.all()) {
            for (Setting<?> s : m.settings()) {
                if (s instanceof Setting.Key k) {
                    out.add(new Binding(m.name + ": " + k.name, k));
                }
            }
        }
        for (Module m : frax.modules.all()) {
            if (!(m instanceof ToolModule)) {
                out.add(new Binding(m.name + " on/off", m.toggleKey));
            }
        }
        return out;
    }

    @Override
    protected int buildFooter(int y) {
        return footerRow(y, "Minecraft controls", (Runnable) () ->
                frax.game.openVanilla(VanillaScreen.CONTROLS, this));
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        List<Binding> bindings = bindings();
        Map<Integer, Integer> uses = new HashMap<>();
        for (Binding b : bindings) {
            if (b.key().get() != Keys.NONE) {
                uses.merge(b.key().get(), 1, Integer::sum);
            }
        }
        int y = 0;
        for (Binding b : bindings) {
            body.add(new ConflictLabel(0, y + 3, w - 96, b, uses));
            body.add(new Widgets.KeyCapture(w - 92, y, 90, b.key()::get, v -> {
                b.key().set(v);
                if (frax.general.menuKey.get() == Keys.NONE) {
                    frax.general.menuKey.reset();
                }
                frax.modules.save();
                requestRebuild();
            }));
            y += 17;
        }
    }

    private static class ConflictLabel extends Widget {
        private final Binding binding;
        private final Map<Integer, Integer> uses;

        ConflictLabel(int x, int y, int w, Binding binding, Map<Integer, Integer> uses) {
            super(x, y, w, 10);
            this.binding = binding;
            this.uses = uses;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            boolean conflict = uses.getOrDefault(binding.key().get(), 0) > 1;
            String text = conflict ? binding.owner() + " (conflict)" : binding.owner();
            c.text(Draw.ellipsize(c, text, w), x, y, conflict ? t.warning() : t.text(), false);
        }
    }
}
