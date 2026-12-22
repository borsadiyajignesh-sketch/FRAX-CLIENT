package com.jigneshgaming.frax.modules;

import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.util.Keys;

/** Takes a screenshot with the HUD hidden, then restores it. */
public class ScreenshotTool extends Module {
    public final Setting.Key key = add(new Setting.Key("cleanKey", "Clean screenshot key", Keys.NONE));
    private int countdown = -1;
    private boolean wasHidden;

    public ScreenshotTool() {
        super("screenshot_tool", "Screenshot Tool", "One key for screenshots without the HUD.", Category.UTILITY, true);
    }

    public void capture() {
        if (countdown >= 0 || !enabled() || !frax.state.inWorld) {
            return;
        }
        wasHidden = frax.state.hudHidden;
        frax.game.setHudHidden(true);
        countdown = 3;
    }

    @Override
    public void onTick() {
        if (countdown < 0) {
            return;
        }
        countdown--;
        if (countdown == 1) {
            frax.game.takeScreenshot();
        } else if (countdown == 0) {
            frax.game.setHudHidden(wasHidden);
            countdown = -1;
        }
    }

    @Override
    protected void onDisable() {
        if (countdown >= 0) {
            frax.game.setHudHidden(wasHidden);
            countdown = -1;
        }
    }

    @Override
    public String note() {
        return "Bind a key below. F2 still takes normal screenshots.";
    }
}
