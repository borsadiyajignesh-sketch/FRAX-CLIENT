package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.FraxConstants;
import com.jigneshgaming.frax.gui.FraxScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Shows a version independent {@link FraxScreen} as a vanilla screen. */
public final class McScreen extends Screen {
    private final FraxScreen screen;
    private boolean typing;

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

    /** SDL only reports typed characters while text input is switched on. */
    private void syncTextInput() {
        boolean wanted = screen.wantsTextInput();
        if (wanted == typing) {
            return;
        }
        typing = wanted;
        if (wanted) {
            Minecraft.getInstance().textInputManager().startTextInput(this);
        } else {
            Minecraft.getInstance().textInputManager().stopTextInput(this);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        // FraxScreen draws its own background.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        screen.render(new McCanvas(g), g.mouseX(), g.mouseY());
        syncTextInput();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return screen.mouseClicked(event.x(), event.y(), Sdl.glfwButton(event.button()));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        screen.mouseDragged(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        screen.mouseReleased(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        return screen.mouseScrolled(mx, my, vertical);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return screen.keyPressed(Sdl.glfwKey(event.key()), Sdl.glfwModifiers(event.modifiers()));
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        boolean used = false;
        for (char ch : Character.toChars(event.codepoint())) {
            used |= screen.charTyped(ch);
        }
        return used;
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
        Minecraft.getInstance().textInputManager().stopTextInput(this);
        typing = false;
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
