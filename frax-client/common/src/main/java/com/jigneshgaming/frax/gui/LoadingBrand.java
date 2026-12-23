package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.platform.Canvas;

/**
 * FRAX branding for the loading screen. Fonts are not available while the game
 * first loads, so the wordmark is drawn from rectangles.
 */
public final class LoadingBrand {
    private static final String WORDS = "FRAX CLIENT";
    private static final String LETTERS = "FRAXCLIENT";
    /** 5x7 glyphs for the letters in {@link #LETTERS}, one row per entry. */
    private static final String[][] GLYPHS = {
            {"#####", "#....", "#....", "####.", "#....", "#....", "#...."},
            {"####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#"},
            {".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            {"#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#"},
            {".####", "#....", "#....", "#....", "#....", "#....", ".####"},
            {"#....", "#....", "#....", "#....", "#....", "#....", "#####"},
            {"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "#####"},
            {"#####", "#....", "#....", "####.", "#....", "#....", "#####"},
            {"#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#"},
            {"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."},
    };

    private LoadingBrand() {
    }

    public static void draw(Canvas c) {
        int scale = Math.max(1, Math.min(4, c.width() / 200));
        int logo = 14 * scale;
        int gap = 3 * scale;
        int wordWidth = WORDS.length() * 6 * scale - scale;
        int x = (c.width() - logo - gap - wordWidth) / 2;
        int y = Math.max(6, c.height() / 10);
        Logo.draw(c, x, y, logo, 0xFFFFFFFF);
        word(c, x + logo + gap, y + (logo - 7 * scale) / 2, scale);
    }

    private static void word(Canvas c, int x, int y, int scale) {
        for (int i = 0; i < WORDS.length(); i++) {
            int glyph = LETTERS.indexOf(WORDS.charAt(i));
            if (glyph < 0) {
                continue;
            }
            for (int row = 0; row < 7; row++) {
                for (int col = 0; col < 5; col++) {
                    if (GLYPHS[glyph][row].charAt(col) == '#') {
                        int px = x + (i * 6 + col) * scale;
                        c.fill(px, y + row * scale, px + scale, y + (row + 1) * scale, 0xFFFFFFFF);
                    }
                }
            }
        }
    }
}
