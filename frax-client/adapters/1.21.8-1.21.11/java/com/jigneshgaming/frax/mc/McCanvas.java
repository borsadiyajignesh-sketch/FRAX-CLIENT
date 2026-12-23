package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.platform.Canvas;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class McCanvas implements Canvas {
    private final GuiGraphics g;

    public McCanvas(GuiGraphics g) {
        this.g = g;
    }

    @Override
    public int width() {
        return g.guiWidth();
    }

    @Override
    public int height() {
        return g.guiHeight();
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        g.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void text(String text, int x, int y, int argb, boolean shadow) {
        g.drawString(Minecraft.getInstance().font, text, x, y, argb, shadow);
    }

    @Override
    public int textWidth(String text) {
        return Minecraft.getInstance().font.width(text);
    }

    @Override
    public void push() {
        g.pose().pushMatrix();
    }

    @Override
    public void pop() {
        g.pose().popMatrix();
    }

    @Override
    public void translate(float x, float y) {
        g.pose().translate(x, y);
    }

    @Override
    public void scale(float factor) {
        g.pose().scale(factor, factor);
    }

    @Override
    public void clip(int x1, int y1, int x2, int y2) {
        g.enableScissor(x1, y1, x2, y2);
    }

    @Override
    public void unclip() {
        g.disableScissor();
    }

    @Override
    public void item(Object stack, int x, int y) {
        g.renderItem((ItemStack) stack, x, y);
    }

    @Override
    public void image(String textureId, int x, int y, int width, int height) {
        Texture texture = TextureStore.get(textureId);
        if (texture == null) {
            return;
        }
        int tw = texture.image().getWidth();
        int th = texture.image().getHeight();
        g.blit(RenderPipelines.GUI_TEXTURED, Names.texture(textureId), x, y, 0f, 0f, width, height, tw, th, tw, th);
    }
}
