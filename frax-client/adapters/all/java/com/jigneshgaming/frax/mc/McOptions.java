package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.platform.GameOptions;
import com.jigneshgaming.frax.platform.Option;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

/** Maps FRAX's numeric options onto vanilla's typed {@code OptionInstance}s. */
public final class McOptions implements GameOptions {
    private boolean mipmapsChanged;

    private static OptionInstance<?> of(Option option) {
        Options o = Minecraft.getInstance().options;
        return switch (option) {
            case RENDER_DISTANCE -> o.renderDistance();
            case SIMULATION_DISTANCE -> o.simulationDistance();
            case MAX_FPS -> o.framerateLimit();
            case VSYNC -> o.enableVsync();
            case GRAPHICS -> Names.graphics(o);
            case PARTICLES -> o.particles();
            case CLOUDS -> o.cloudStatus();
            case ENTITY_SHADOWS -> o.entityShadows();
            case ENTITY_DISTANCE -> o.entityDistanceScaling();
            case BIOME_BLEND -> o.biomeBlendRadius();
            case MIPMAPS -> o.mipmapLevels();
            case SMOOTH_LIGHTING -> o.ambientOcclusion();
            case CHUNK_BUILDER -> o.prioritizeChunkUpdates();
            case GUI_SCALE -> o.guiScale();
            case FOV -> o.fov();
            case FOV_EFFECTS -> o.fovEffectScale();
            case VIEW_BOBBING -> o.bobView();
            case TOGGLE_SPRINT -> o.toggleSprint();
            case TOGGLE_SNEAK -> o.toggleCrouch();
            case CHAT_OPACITY -> o.chatOpacity();
            case CHAT_SCALE -> o.chatScale();
            case TEXT_BACKGROUND_OPACITY -> o.textBackgroundOpacity();
        };
    }

    @Override
    public double get(Option option) {
        Object value = of(option).get();
        if (value instanceof Boolean b) {
            return b ? 1 : 0;
        }
        if (value instanceof Enum<?> e) {
            // A "custom" graphics preset has no level that could be restored.
            return e.name().equals("CUSTOM") ? Double.NaN : e.ordinal();
        }
        return value instanceof Number n ? n.doubleValue() : Double.NaN;
    }

    @Override
    public void set(Option option, double value) {
        if (Double.isNaN(value)) {
            return;
        }
        OptionInstance<?> instance = of(option);
        Object before = instance.get();
        put(instance, option.clamp(value));
        if (Objects.equals(before, instance.get())) {
            return;
        }
        // Vanilla applies these from its settings screen, not from the option itself.
        switch (option) {
            case GRAPHICS, BIOME_BLEND, SMOOTH_LIGHTING -> Client.rebuildChunks();
            case MIPMAPS -> mipmapsChanged = true;
            case GUI_SCALE -> Client.resizeGui();
            default -> {
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> void put(OptionInstance<T> instance, double value) {
        Object current = instance.get();
        Object next;
        if (current instanceof Boolean) {
            next = value >= 0.5;
        } else if (current instanceof Integer) {
            next = (int) Math.round(value);
        } else if (current instanceof Double) {
            next = value;
        } else if (current instanceof Enum<?> e) {
            Object[] all = e.getDeclaringClass().getEnumConstants();
            next = all[Math.max(0, Math.min(all.length - 1, (int) Math.round(value)))];
        } else {
            return;
        }
        instance.set((T) next);
    }

    @Override
    public void save() {
        Minecraft mc = Minecraft.getInstance();
        if (mipmapsChanged) {
            mipmapsChanged = false;
            mc.updateMaxMipLevel(mc.options.mipmapLevels().get());
            mc.delayTextureReload();
        }
        mc.options.save();
    }
}
