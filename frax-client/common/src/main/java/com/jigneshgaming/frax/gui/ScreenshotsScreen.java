package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.platform.Canvas;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Screenshot Manager: browse, view and delete screenshots. */
public class ScreenshotsScreen extends PanelScreen {
    private static final String TEXTURE = "frax:screenshot_view";
    private Path viewing;
    private int[] size;
    private Path confirmDelete;

    public ScreenshotsScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent, "Screenshots");
    }

    @Override
    protected int preferredWidth() {
        return viewing == null ? 340 : width;
    }

    @Override
    protected int preferredHeight() {
        return viewing == null ? 250 : height;
    }

    private Path folder() {
        return frax.platform.gameDir().resolve("screenshots");
    }

    private List<Path> files() {
        if (!Files.isDirectory(folder())) {
            return List.of();
        }
        try (Stream<Path> s = Files.list(folder())) {
            return s.filter(p -> p.toString().endsWith(".png"))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .limit(200)
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    @Override
    protected int buildFooter(int y) {
        if (viewing != null) {
            return footerRow(y, "Back to list", (Runnable) this::stopViewing,
                    "Open folder", (Runnable) () -> frax.game.openPath(folder()));
        }
        return footerRow(y, "Take screenshot", (Runnable) () -> {
                    frax.game.closeScreen();
                    frax.requestScreenshot();
                },
                "Open folder", (Runnable) () -> {
                    try {
                        Files.createDirectories(folder());
                    } catch (IOException ignored) {
                        // Opening will simply fail.
                    }
                    frax.game.openPath(folder());
                });
    }

    @Override
    protected void buildBody(ScrollPanel body, int w) {
        if (viewing != null) {
            body.add(new ImageView(0, 0, w, body.h));
            return;
        }
        List<Path> files = files();
        if (files.isEmpty()) {
            body.add(new Widgets.Label(0, 2, w, () -> "No screenshots yet. Press F2 in game.").muted());
        }
        int y = 0;
        for (Path file : files) {
            String name = file.getFileName().toString();
            body.add(new Widgets.Label(0, y + 3, w - 104, () -> name));
            body.add(new Widgets.Button(w - 98, y, 44, 15, "View", () -> view(file)));
            body.add(new Widgets.Button(w - 50, y, 48, 15, () -> file.equals(confirmDelete) ? "Sure?" : "Delete",
                    () -> delete(file)));
            y += 18;
        }
    }

    private void view(Path file) {
        size = frax.game.loadImage(TEXTURE, file);
        if (size == null) {
            toast("Could not read this image");
            return;
        }
        viewing = file;
        requestRebuild();
    }

    private void delete(Path file) {
        if (!file.equals(confirmDelete)) {
            confirmDelete = file;
            return;
        }
        try {
            Files.deleteIfExists(file);
            toast("Deleted");
        } catch (IOException e) {
            toast("Could not delete: " + e.getMessage());
        }
        confirmDelete = null;
        requestRebuild();
    }

    private void stopViewing() {
        viewing = null;
        frax.game.releaseTexture(TEXTURE);
        requestRebuild();
    }

    @Override
    public void removed() {
        if (viewing != null) {
            viewing = null;
            frax.game.releaseTexture(TEXTURE);
        }
    }

    private class ImageView extends Widget {
        ImageView(int x, int y, int w, int h) {
            super(x, y, w, h);
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            if (size == null || viewing == null) {
                return;
            }
            double scale = Math.min((double) w / size[0], (double) h / size[1]);
            int iw = (int) (size[0] * scale);
            int ih = (int) (size[1] * scale);
            c.image(TEXTURE, x + (w - iw) / 2, y + (h - ih) / 2, iw, ih);
        }
    }
}
