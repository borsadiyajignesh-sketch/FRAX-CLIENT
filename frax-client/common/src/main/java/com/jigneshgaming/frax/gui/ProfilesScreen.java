package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.perf.Profile;
import com.jigneshgaming.frax.platform.Option;

/** Built-in and custom performance profiles. */
public class ProfilesScreen extends PanelScreen {
    private String newName = "";

    public ProfilesScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Performance profiles");
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        int y = 0;
        for (Profile p : frax.profiles.all()) {
            boolean active = p.id().equals(frax.profiles.active());
            body.add(new Widgets.Label(0, y + 1, w - 110, () -> (active ? "● " : "") + p.name()));
            body.add(new Widgets.Label(0, y + 11, w - 56, () -> describe(p)).muted());
            body.add(new Widgets.Button(w - 52, y + 3, 50, 15, "Apply", () -> {
                frax.profiles.apply(p);
                toast("Applied " + p.name());
                requestRebuild();
            })).selected(active);
            if (!p.builtin()) {
                body.add(new Widgets.Button(w - 104, y + 3, 48, 15, "Delete", () -> {
                    frax.profiles.delete(p.id());
                    requestRebuild();
                }));
            }
            y += 24;
        }
        y += 6;
        body.add(new Widgets.Label(0, y, w, () -> "Save your current settings as a profile:"));
        y += 12;
        Widgets.TextInput name = new Widgets.TextInput(0, y, w - 60, newName, "Profile name", 24);
        name.id = "profile-name";
        name.clipboard = () -> frax.game.getClipboard();
        name.onChange = s -> newName = s;
        name.onSubmit = s -> save();
        body.add(name);
        body.add(new Widgets.Button(w - 56, y, 54, 16, "Save", this::save));
        body.reserve(y + 20);
    }

    private static String describe(Profile p) {
        Double rd = p.options().get(Option.RENDER_DISTANCE);
        return p.description() + (rd == null ? "" : " (" + rd.intValue() + " chunks)");
    }

    private void save() {
        Profile p = frax.profiles.capture(newName);
        newName = "";
        toast("Saved profile " + p.name());
        requestRebuild();
    }
}
