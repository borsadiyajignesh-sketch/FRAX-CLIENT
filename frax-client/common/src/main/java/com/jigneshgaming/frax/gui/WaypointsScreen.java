package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.util.Format;
import com.jigneshgaming.frax.world.Waypoint;
import java.util.List;

/** Add, hide and delete waypoints of the current world. */
public class WaypointsScreen extends PanelScreen {
    private String name = "";

    public WaypointsScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Waypoints");
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        if (!frax.state.inWorld) {
            body.add(new Widgets.Label(0, 2, w, () -> "Join a world or server to manage waypoints.").muted());
            return;
        }
        Widgets.TextInput input = new Widgets.TextInput(0, 0, w - 74, name, "Name (optional)", 32);
        input.id = "waypoint-name";
        input.clipboard = () -> frax.game.getClipboard();
        input.onChange = s -> name = s;
        input.onSubmit = s -> addHere();
        body.add(input);
        body.add(new Widgets.Button(w - 70, 0, 68, 16, "Add here", this::addHere));
        int y = 20;
        List<Waypoint> list = frax.waypoints.list(frax.state.worldKey);
        if (list.isEmpty()) {
            body.add(new Widgets.Label(0, y + 2, w, () -> "No waypoints in this world yet.").muted());
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            Waypoint wp = list.get(i);
            body.add(new Swatch(0, y + 3, wp));
            body.add(new Widgets.Label(14, y, w - 110, () -> wp.name));
            body.add(new Widgets.Label(14, y + 10, w - 110,
                    () -> wp.x + " " + wp.y + " " + wp.z + "  " + Format.title(wp.dimension)).muted());
            body.add(new Widgets.Button(w - 92, y + 2, 44, 15, () -> wp.visible ? "Shown" : "Hidden", () -> {
                wp.visible = !wp.visible;
                frax.waypoints.save();
            })).selected(false);
            body.add(new Widgets.Button(w - 46, y + 2, 44, 15, "Delete", () -> {
                frax.waypoints.remove(frax.state.worldKey, wp);
                requestRebuild();
            }));
            y += 22;
        }
    }

    private void addHere() {
        frax.waypoints.add(frax.state.worldKey, name, frax.state.x, frax.state.y, frax.state.z, frax.state.dimension);
        name = "";
        toast("Waypoint added");
        requestRebuild();
    }

    private static class Swatch extends Widget {
        private final Waypoint waypoint;

        Swatch(int x, int y, Waypoint waypoint) {
            super(x, y, 9, 9);
            this.waypoint = waypoint;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            c.fill(x, y, x + w, y + h, waypoint.color);
            Draw.border(c, x, y, w, h, t.border());
        }
    }
}
