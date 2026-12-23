package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.FraxConstants;
import com.jigneshgaming.frax.gui.FraxScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Shows a version independent {@link FraxScreen} as a vanilla screen. */
public final class McScreen extends Screen {
    private final FraxScreen screen;

    public McScreen(FraxScreen screen) {
        super(Component.literal(FraxConstants.NAME));
        this.screen = screen;
    }

    public FraxScreen frax() {
        return screen;
    }

    @Override
    protected void init() {
        screen.init(width, height);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        // FraxScreen draws its own background.
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        screen.render(new McCanvas(g), mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        return screen.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        screen.mouseDragged(mx, my);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        screen.mouseReleased(mx, my);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        return screen.mouseScrolled(mx, my, vertical);
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        return screen.keyPressed(key, modifiers);
    }

    @Override
    public boolean charTyped(char ch, int modifiers) {
        return screen.charTyped(ch);
    }

    @Override
    public void tick() {
        screen.tick();
    }

    @Override
    public void onClose() {
        screen.close();
    }

    @Override
    public void removed() {
        screen.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return screen.pausesGame();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
