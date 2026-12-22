package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.platform.Canvas;

/**
 * The FRAX mark: a slanted "F" with a speed cut, drawn from rectangles so it
 * works before any resources are loaded. tools/make_assets.py renders the same
 * bitmap for the mod icon and website.
 */
public final class Logo {
    public static final String[] MARK = {
            "................",
            "................",
            "....############",
            "...###########..",
            "...###..........",
            "..###...........",
            "..###...........",
            "..#########.....",
            ".#########......",
            ".###............",
            ".##....##.......",
            "###...##........",
            "##...##.........",
            "#...##..........",
            "................",
            "................",
    };

    private Logo() {
    }

    public static void draw(Canvas c, int x, int y, int size, int color) {
        c.push();
        c.translate(x, y);
        c.scale(size / 16f);
        for (int row = 0; row < MARK.length; row++) {
            String line = MARK[row];
            int col = 0;
            while (col < line.length()) {
                if (line.charAt(col) != '#') {
                    col++;
                    continue;
                }
                int start = col;
                while (col < line.length() && line.charAt(col) == '#') {
                    col++;
                }
                c.fill(start, row, col, row + 1, color);
            }
        }
        c.pop();
    }
}
