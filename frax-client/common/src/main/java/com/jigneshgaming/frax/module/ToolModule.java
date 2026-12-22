package com.jigneshgaming.frax.module;

import com.jigneshgaming.frax.gui.FraxScreen;
import java.util.function.Consumer;

/** A menu entry that opens a screen instead of being switched on and off. */
public final class ToolModule extends Module {
    private final Consumer<FraxScreen> action;

    public ToolModule(String id, String name, String description, Category category, Consumer<FraxScreen> action) {
        super(id, name, description, category, false);
        this.action = action;
    }

    @Override
    public void setEnabled(boolean value) {
        // Tools have no on/off state.
    }

    public void open(FraxScreen from) {
        action.accept(from);
    }
}
