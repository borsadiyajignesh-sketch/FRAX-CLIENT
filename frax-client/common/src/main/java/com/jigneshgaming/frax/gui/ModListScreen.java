package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.platform.Platform;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Mod Manager: installed mods and their versions. */
public class ModListScreen extends PanelScreen {
    private String query = "";

    public ModListScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Installed mods");
    }

    private static boolean isLibrary(String id) {
        return id.startsWith("fabric-") || id.startsWith("fabric_") || id.equals("java") || id.equals("minecraft");
    }

    @Override
    protected int buildFooter(int y) {
        return footerRow(y, "Open mods folder", (Runnable) () ->
                frax.game.openPath(frax.platform.gameDir().resolve("mods")));
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        Widgets.TextInput search = new Widgets.TextInput(0, 0, w - 2, query, "Search mods...", 40);
        search.id = "mod-search";
        search.clipboard = () -> frax.game.getClipboard();
        search.onChange = s -> {
            query = s;
            resetScroll();
            requestRebuild();
        };
        body.add(search);
        String q = query.toLowerCase(Locale.ROOT);
        List<Platform.LoadedMod> mods = frax.platform.mods().stream()
                .filter(m -> q.isEmpty() || (m.name() + " " + m.id()).toLowerCase(Locale.ROOT).contains(q))
                .filter(m -> !q.isEmpty() || !isLibrary(m.id()))
                .sorted(Comparator.comparing(m -> m.name().toLowerCase(Locale.ROOT)))
                .toList();
        int y = 20;
        for (Platform.LoadedMod m : mods) {
            body.add(new Widgets.Label(0, y, w - 80, m::name));
            body.add(new Widgets.Label(w - 76, y, 76, m::version).muted());
            y += 12;
        }
        if (q.isEmpty()) {
            body.add(new Widgets.Label(0, y + 2, w, () -> "Fabric API modules are hidden; search to see them.")
                    .muted());
        }
    }
}
