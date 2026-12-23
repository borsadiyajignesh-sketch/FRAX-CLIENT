package com.jigneshgaming.frax.platform;

import com.jigneshgaming.frax.gui.FraxScreen;
import java.nio.file.Path;
import java.util.List;

/** Everything the shared code needs from a running Minecraft client. */
public interface GameBridge {
    void readState(GameState state);

    /** Updates only the camera fields; cheap enough to call every frame. */
    void readCamera(GameState state);

    /** Helmet, chestplate, leggings, boots; empty slots are omitted. */
    List<ItemView> armor();

    /** Main hand stack or {@code null} when empty. */
    ItemView mainHand();

    ItemView offHand();

    /** Total count of an item in the player's inventory, e.g. {@code minecraft:arrow}. */
    int countItem(String itemId);

    List<EffectView> effects();

    boolean isKeyDown(int glfwKey);

    boolean isMouseDown(int button);

    GameOptions options();

    void openScreen(FraxScreen screen);

    /** Opens a vanilla screen; closing it returns to {@code parent}. */
    void openVanilla(VanillaScreen screen, FraxScreen parent);

    boolean modsScreenAvailable();

    void closeScreen();

    /** True while any screen (chat, inventory, menu) is open. */
    boolean screenOpen();

    /** True while vanilla's own title screen is shown (not FRAX's). */
    boolean onTitleScreen();

    void quitGame();

    /** Shows a client-only chat message. */
    void localMessage(String text);

    void setClipboard(String text);

    String getClipboard();

    void takeScreenshot();

    void setHudHidden(boolean hidden);

    boolean multiplayerAllowed();

    void setChunkBorders(boolean shown);

    /** ARGB tint drawn over hurt entities, or {@code null} for vanilla red. */
    void setHurtTint(Integer argb);

    void setPerspective(int perspective);

    int perspective();

    /** Rotates the player; used by the benchmark to sweep the view. */
    void turnPlayer(float yawDelta);

    void setTexture(String id, int width, int height, int[] argb);

    /** Loads a PNG file as a texture. Returns {width, height} or {@code null}. */
    int[] loadImage(String id, Path png);

    void releaseTexture(String id);

    /** ARGB map colour of the top block in a column, or 0 if not loaded. Height goes into out[0]. */
    int mapColor(int x, int z, int[] heightOut);

    /** True if a mob could spawn on top of the block below (x, y, z) and block light is 0. */
    boolean isDarkSpawnSpot(int x, int y, int z);

    void openPath(Path path);

    void playClickSound();
}
