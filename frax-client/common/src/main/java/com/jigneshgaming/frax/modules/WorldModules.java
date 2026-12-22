package com.jigneshgaming.frax.modules;

import com.jigneshgaming.frax.gui.Draw;
import com.jigneshgaming.frax.hud.Anchor;
import com.jigneshgaming.frax.hud.Placement;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.HudModule;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.platform.GameState;
import com.jigneshgaming.frax.util.Keys;
import com.jigneshgaming.frax.world.Projection;
import com.jigneshgaming.frax.world.Waypoint;
import java.util.ArrayList;
import java.util.List;

public final class WorldModules {
    private WorldModules() {
    }

    private static double[] project(GameState s, Canvas c, double x, double y, double z) {
        return Projection.project(s.camX, s.camY, s.camZ, s.camYaw, s.camPitch, s.fov, x, y, z, c.width(), c.height());
    }

    public static class Waypoints extends Module {
        public final Setting.Key addKey = add(new Setting.Key("addKey", "Add waypoint key", Keys.B));
        private final Setting.Num range = add(new Setting.Num("range", "Hide beyond (blocks, 0 = never)", 0, 0, 20000, 100));
        private final Setting.Bool distance = add(new Setting.Bool("distance", "Show distance", true));

        public Waypoints() {
            super("waypoints", "Waypoints", "Mark places and see them on screen.", Category.WORLD, true);
        }

        public Waypoint addHere(String name) {
            GameState s = frax.state;
            return frax.waypoints.add(s.worldKey, name, s.x, s.y, s.z, s.dimension);
        }

        @Override
        public void onOverlay(Canvas c) {
            GameState s = frax.state;
            for (Waypoint w : frax.waypoints.list(s.worldKey)) {
                if (!w.visible || !w.dimension.equals(s.dimension)) {
                    continue;
                }
                double[] p = project(s, c, w.x + 0.5, w.y + 1.5, w.z + 0.5);
                if (p == null || (range.get() > 0 && p[2] > range.get())) {
                    continue;
                }
                int x = (int) p[0];
                int y = (int) p[1];
                if (x < -40 || y < -20 || x > c.width() + 40 || y > c.height() + 20) {
                    continue;
                }
                String label = distance.get() ? w.name + " " + Math.round(p[2]) + "m" : w.name;
                int tw = c.textWidth(label);
                c.fill(x - 3, y - 3, x + 3, y + 3, Draw.withAlpha(0xFF000000, 0.6f));
                c.fill(x - 2, y - 2, x + 2, y + 2, w.color);
                c.fill(x - tw / 2 - 2, y + 5, x + tw / 2 + 2, y + 16, Draw.withAlpha(0xFF000000, 0.45f));
                c.text(label, x - tw / 2, y + 7, w.color, true);
            }
        }

        @Override
        public String note() {
            return "Press the key to add one; manage them from the World tab.";
        }
    }

    public static class DeathWaypoints extends Module {
        private final Setting.Num keep = add(new Setting.Num("keep", "Deaths to keep", 3, 1, 10, 1));
        private float lastHealth = 20;
        private double lastX;
        private double lastY;
        private double lastZ;

        public DeathWaypoints() {
            super("death_waypoints", "Death Waypoints", "Mark where you died.", Category.WORLD, true);
        }

        @Override
        public void onTick() {
            GameState s = frax.state;
            if (!s.inWorld) {
                lastHealth = 20;
                return;
            }
            if (s.health > 0) {
                lastX = s.x;
                lastY = s.y;
                lastZ = s.z;
            } else if (lastHealth > 0) {
                Waypoint w = frax.waypoints.addDeath(s.worldKey, lastX, lastY, lastZ, s.dimension, keep.asInt());
                frax.game.localMessage("[FRAX] Death waypoint saved at " + w.x + " " + w.y + " " + w.z);
            }
            lastHealth = s.health;
        }
    }

    public static class LightOverlay extends Module {
        private final Setting.Num radius = add(new Setting.Num("radius", "Radius", 8, 4, 12, 1));
        private final List<int[]> spots = new ArrayList<>();
        private int cooldown;

        public LightOverlay() {
            super("light_overlay", "Light Level Display", "Mark dark spots where mobs can spawn.", Category.WORLD, false);
        }

        public int spotCount() {
            return spots.size();
        }

        @Override
        public void onTick() {
            if (!frax.state.inWorld || cooldown-- > 0) {
                return;
            }
            cooldown = 10;
            spots.clear();
            int r = radius.asInt();
            int px = (int) Math.floor(frax.state.x);
            int py = (int) Math.floor(frax.state.y);
            int pz = (int) Math.floor(frax.state.z);
            for (int x = px - r; x <= px + r && spots.size() < 160; x++) {
                for (int z = pz - r; z <= pz + r && spots.size() < 160; z++) {
                    for (int y = py - 3; y <= py + 2; y++) {
                        if (frax.game.isDarkSpawnSpot(x, y, z)) {
                            spots.add(new int[]{x, y, z});
                            break;
                        }
                    }
                }
            }
        }

        @Override
        public void onOverlay(Canvas c) {
            for (int[] p : spots) {
                double[] s = project(frax.state, c, p[0] + 0.5, p[1] + 0.05, p[2] + 0.5);
                if (s == null || s[2] > radius.get() + 4) {
                    continue;
                }
                int x = (int) s[0];
                int y = (int) s[1];
                for (int i = -2; i <= 2; i++) {
                    c.fill(x + i, y + i, x + i + 1, y + i + 1, 0xFFFF4040);
                    c.fill(x + i, y - i, x + i + 1, y - i + 1, 0xFFFF4040);
                }
            }
        }

        @Override
        protected void onDisable() {
            spots.clear();
        }
    }

    public static class ChunkBorders extends Module {
        private boolean shown;

        public ChunkBorders() {
            super("chunk_borders", "Chunk Borders", "Draw the vanilla chunk border grid.", Category.WORLD, false);
        }

        @Override
        public void onTick() {
            if (frax.state.inWorld && !shown) {
                frax.game.toggleChunkBorders();
                shown = true;
            } else if (!frax.state.inWorld) {
                shown = false;
            }
        }

        @Override
        protected void onDisable() {
            if (shown && frax.state.inWorld) {
                frax.game.toggleChunkBorders();
            }
            shown = false;
        }
    }

    /** A top-down map drawn from map colours, refreshed a few rows per tick. */
    public static class Minimap extends HudModule {
        public static final int CELLS = 64;
        public static final String TEXTURE = "frax:minimap";
        private final Setting.Num size = add(new Setting.Num("size", "Size (px)", 72, 48, 128, 8));
        private final Setting.Choice zoom = add(new Setting.Choice("zoom", "Blocks per pixel", "1", "1", "2", "4"));
        private final Setting.Num rows = add(new Setting.Num("rows", "Rows updated per tick", 8, 2, 16, 2));
        private final int[] colors = new int[CELLS * CELLS];
        private final int[] heights = new int[CELLS * CELLS];
        private final int[] pixels = new int[CELLS * CELLS];
        private int nextRow;
        private boolean uploaded;

        public Minimap() {
            super("minimap", "Minimap", "A lightweight top-down map with waypoints.", Category.WORLD, false,
                    Anchor.TOP_RIGHT, -4, 4);
        }

        private int step() {
            return Integer.parseInt(zoom.get());
        }

        @Override
        public void onTick() {
            if (!frax.state.inWorld) {
                uploaded = false;
                return;
            }
            int step = step();
            int originX = (int) Math.floor(frax.state.x) - CELLS / 2 * step;
            int originZ = (int) Math.floor(frax.state.z) - CELLS / 2 * step;
            int[] height = new int[1];
            for (int n = 0; n < rows.asInt(); n++) {
                int row = nextRow;
                for (int col = 0; col < CELLS; col++) {
                    colors[row * CELLS + col] = frax.game.mapColor(originX + col * step, originZ + row * step, height);
                    heights[row * CELLS + col] = height[0];
                }
                nextRow = (nextRow + 1) % CELLS;
                if (nextRow == 0) {
                    upload();
                }
            }
        }

        private void upload() {
            for (int i = 0; i < pixels.length; i++) {
                int color = colors[i];
                if (color == 0) {
                    pixels[i] = 0xFF101010;
                    continue;
                }
                // Vanilla-style relief: brighter when higher than the block to the north.
                float shade = 0.86f;
                if (i >= CELLS && colors[i - CELLS] != 0) {
                    shade = heights[i] > heights[i - CELLS] ? 1.0f : heights[i] < heights[i - CELLS] ? 0.71f : 0.86f;
                }
                int r = (int) (((color >> 16) & 0xFF) * shade);
                int g = (int) (((color >> 8) & 0xFF) * shade);
                int b = (int) ((color & 0xFF) * shade);
                pixels[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
            frax.game.setTexture(TEXTURE, CELLS, CELLS, pixels);
            uploaded = true;
        }

        @Override
        public boolean hasContent(boolean preview) {
            return preview || frax.state.inWorld;
        }

        @Override
        public int width(Canvas c, boolean preview) {
            return size.asInt() + 2;
        }

        @Override
        public int height(Canvas c, boolean preview) {
            return size.asInt() + 2;
        }

        @Override
        public void draw(Canvas c, Placement style, boolean preview) {
            int s = size.asInt();
            c.fill(0, 0, s + 2, s + 2, Draw.withAlpha(0xFF000000, 0.8f * style.opacity));
            if (uploaded) {
                c.image(TEXTURE, 1, 1, s, s);
            }
            GameState state = frax.state;
            double scale = (double) s / (CELLS * step());
            for (Waypoint w : frax.waypoints.list(state.worldKey)) {
                if (!w.visible || !w.dimension.equals(state.dimension)) {
                    continue;
                }
                int x = (int) Math.round(1 + s / 2.0 + (w.x + 0.5 - state.x) * scale);
                int y = (int) Math.round(1 + s / 2.0 + (w.z + 0.5 - state.z) * scale);
                x = Math.max(2, Math.min(s - 1, x));
                y = Math.max(2, Math.min(s - 1, y));
                c.fill(x - 1, y - 1, x + 2, y + 2, w.color);
            }
            // Player arrow: a short line in the facing direction from a centre dot.
            int cx = 1 + s / 2;
            double rad = Math.toRadians(state.yaw);
            for (int i = 0; i <= 5; i++) {
                int x = (int) Math.round(cx - Math.sin(rad) * i);
                int y = (int) Math.round(cx + Math.cos(rad) * i);
                c.fill(x, y, x + 1, y + 1, 0xFFFF4040);
            }
            c.fill(cx - 1, cx - 1, cx + 2, cx + 2, 0xFFFFFFFF);
            c.text("N", cx - 2, 3, style.color, true);
        }
    }
}
