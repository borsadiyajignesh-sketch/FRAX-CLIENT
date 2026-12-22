package com.jigneshgaming.frax.modules;

import com.jigneshgaming.frax.hud.HudLayouts;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;

/** Switches between the PvP and Survival layouts based on recent combat. */
public class SmartHud extends Module {
    private final Setting.Num hold = add(new Setting.Num("seconds", "Stay on PvP for (s)", 15, 5, 60, 5));
    private final Setting.Bool hideOnDebug = add(new Setting.Bool("hideOnF3", "Hide HUD while F3 is open", true));
    private long lastCombatTick = Long.MIN_VALUE / 2;
    private int lastHurt;

    public SmartHud() {
        super("smart_hud", "FRAX Smart HUD", "Uses your PvP layout in fights and Survival layout otherwise.",
                Category.HUD, false);
    }

    /** Called when the player attacks a living entity. */
    public void onCombat() {
        lastCombatTick = frax.ticks;
    }

    public boolean hideForDebug() {
        return enabled() && hideOnDebug.get();
    }

    @Override
    public void onTick() {
        if (frax.state.hurtTime > lastHurt) {
            onCombat();
        }
        lastHurt = frax.state.hurtTime;
        boolean fighting = frax.ticks - lastCombatTick < hold.asInt() * 20L;
        frax.layouts.setActive(fighting ? HudLayouts.PVP : HudLayouts.SURVIVAL);
    }

    @Override
    public String note() {
        return "Edit both layouts in the HUD editor.";
    }
}
