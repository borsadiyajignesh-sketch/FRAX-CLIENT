package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Configuration Backup: back up, export, restore and reset FRAX settings. */
public class ConfigScreen extends PanelScreen {
    private boolean confirmReset;

    public ConfigScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Backup & restore");
    }

    @Override
    protected int buildFooter(int y) {
        add(new Widgets.Button(px + 4, y, (pw - 11) / 2, 16, "Open folder", () -> {
            frax.saveAll();
            frax.game.openPath(frax.config.root());
        }));
        add(new Widgets.Button(px + 7 + (pw - 11) / 2, y, (pw - 11) / 2, 16,
                () -> confirmReset ? "Click again to reset" : "Reset all settings", () -> {
            if (!confirmReset) {
                confirmReset = true;
                return;
            }
            confirmReset = false;
            try {
                frax.resetAll();
                toast("Settings reset (a backup was saved first)");
            } catch (IOException e) {
                toast("Reset failed: " + e.getMessage());
            }
            requestRebuild();
        }));
        return 20;
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        body.add(new Widgets.Button(0, 0, w / 2 - 2, 15, "Back up now", () -> {
            try {
                frax.saveAll();
                Path p = frax.config.backup("manual");
                toast("Saved " + p.getFileName());
                requestRebuild();
            } catch (IOException e) {
                toast("Backup failed: " + e.getMessage());
            }
        }));
        body.add(new Widgets.Button(w / 2 + 2, 0, w / 2 - 2, 15, "Export settings", () -> {
            try {
                frax.saveAll();
                Path p = frax.config.export();
                toast("Exported to config/frax/exports/" + p.getFileName());
                requestRebuild();
            } catch (IOException e) {
                toast("Export failed: " + e.getMessage());
            }
        }));
        int y = 19;
        y = section(body, y, w, "Exports (copy a .zip here to import it)", frax.config.exports());
        y = section(body, y, w, "Backups", frax.config.backups());
        body.reserve(y);
    }

    private int section(ScrollPanel body, int y, int w, String title, List<Path> files) {
        body.add(new Widgets.Label(0, y + 2, w, () -> title).muted());
        y += 14;
        if (files.isEmpty()) {
            body.add(new Widgets.Label(6, y, w, () -> "None yet.").muted());
            return y + 14;
        }
        for (Path file : files) {
            String name = file.getFileName().toString();
            body.add(new Widgets.Label(6, y + 3, w - 60, () -> name));
            body.add(new Widgets.Button(w - 50, y, 48, 15, "Load", () -> {
                try {
                    frax.importConfig(file);
                    toast("Settings loaded from " + name);
                } catch (IOException e) {
                    toast("Could not load: " + e.getMessage());
                }
                requestRebuild();
            }));
            y += 18;
        }
        return y;
    }
}
