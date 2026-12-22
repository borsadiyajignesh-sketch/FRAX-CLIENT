package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.FraxConstants;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.platform.VanillaScreen;
import com.jigneshgaming.frax.util.Keys;

/** The FRAX title screen. No textures or panorama: cheap to draw on weak GPUs. */
public class MainMenuScreen extends FraxScreen {
    private int top;

    public MainMenuScreen(FraxClient frax) {
        super(frax, null);
    }

    @Override
    protected void build() {
        int bw = Math.min(200, width - 20);
        int half = (bw - 4) / 2;
        int x = (width - bw) / 2;
        int rows = 5;
        int block = rows * 20;
        top = Math.max(64, (height - block) / 2 + 24);
        int y = top;
        add(new Widgets.Button(x, y, bw, 18, "Singleplayer", () -> open(VanillaScreen.SINGLEPLAYER)).primary());
        y += 20;
        Widgets.Button multi = add(new Widgets.Button(x, y, half, 18, "Multiplayer",
                () -> open(VanillaScreen.MULTIPLAYER)));
        multi.enabled = () -> frax.game.multiplayerAllowed();
        add(new Widgets.Button(x + half + 4, y, half, 18, "Realms", () -> open(VanillaScreen.REALMS)))
                .enabled = () -> frax.game.multiplayerAllowed();
        y += 20;
        add(new Widgets.Button(x, y, half, 18, "Options", () -> open(VanillaScreen.OPTIONS)));
        add(new Widgets.Button(x + half + 4, y, half, 18, "FRAX Menu",
                () -> frax.game.openScreen(new ModMenuScreen(frax, this))));
        y += 20;
        add(new Widgets.Button(x, y, half, 18, "Mods", () -> {
            if (frax.game.modsScreenAvailable()) {
                open(VanillaScreen.MODS);
            } else {
                frax.game.openScreen(new ModListScreen(frax, this));
            }
        }));
        add(new Widgets.Button(x + half + 4, y, half, 18, "Quick Settings",
                () -> frax.game.openScreen(new QuickSettingsScreen(frax, this))));
        y += 20;
        add(new Widgets.Button(x, y, bw, 18, "Quit Game", () -> frax.game.quitGame()));
    }

    private void open(VanillaScreen screen) {
        frax.game.openVanilla(screen, this);
    }

    @Override
    protected void renderBackground(Canvas c, Theme t, int mx, int my) {
        boolean dark = t == Theme.DARK;
        int base = dark ? 0xFF050505 : 0xFFF2F2F2;
        c.fill(0, 0, width, height, base);
        // Slow diagonal speed lines: a handful of rectangles per frame.
        long time = System.currentTimeMillis() / 60;
        int lineColor = dark ? 0x16FFFFFF : 0x16000000;
        for (int i = 0; i < 6; i++) {
            int x = (int) ((i * (width / 5) + time) % (width + 120)) - 60;
            for (int y = 0; y < height; y += 6) {
                c.fill(x - y / 3, y, x - y / 3 + 2, y + 6, lineColor);
            }
        }
        int logo = Math.min(34, Math.max(20, top - 46));
        int cx = width / 2;
        float scale = width < 300 ? 1.6f : 2.2f;
        int titleW = Math.round(c.textWidth("FRAX CLIENT") * scale);
        int totalW = logo + 6 + titleW;
        int lx = cx - totalW / 2;
        int ly = top - 32 - logo / 2;
        Logo.draw(c, lx, ly, logo, t.text());
        Draw.scaledText(c, "FRAX CLIENT", lx + logo + 6, ly + (logo - Math.round(8 * scale)) / 2, scale, t.text());
        Draw.centered(c, FraxConstants.TAGLINE, cx, top - 13, t.muted());
        c.text("Made by " + FraxConstants.CREATOR, 4, height - 11, t.muted(), false);
        String version = "V" + FraxConstants.VERSION + "  MC " + frax.platform.minecraftVersion();
        Draw.right(c, version, width - 4, height - 11, t.muted());
        if (height - 24 > top + 102) {
            Draw.right(c, "Minecraft © Mojang AB", width - 4, height - 21, t.muted());
        }
    }

    @Override
    public boolean keyPressed(int key, int modifiers) {
        if (key == frax.general.menuKey.get()) {
            frax.game.openScreen(new ModMenuScreen(frax, this));
            return true;
        }
        return key == Keys.ESCAPE || super.keyPressed(key, modifiers);
    }

    @Override
    public void close() {
        // The title screen has nowhere to go back to.
    }
}
