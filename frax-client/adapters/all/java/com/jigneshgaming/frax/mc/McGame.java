package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.gui.FraxScreen;
import com.jigneshgaming.frax.platform.EffectView;
import com.jigneshgaming.frax.platform.GameBridge;
import com.jigneshgaming.frax.platform.GameOptions;
import com.jigneshgaming.frax.platform.GameState;
import com.jigneshgaming.frax.platform.ItemView;
import com.jigneshgaming.frax.platform.Platform;
import com.jigneshgaming.frax.platform.VanillaScreen;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** The running Minecraft client, as the shared code sees it. */
public final class McGame implements GameBridge {
    private final Platform platform;
    private final McOptions options = new McOptions();
    private final Map<Item, String> itemIds = new IdentityHashMap<>();
    private Object worldKeyServer;
    private String worldName = "";

    public McGame(Platform platform) {
        this.platform = platform;
    }

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    @Override
    public void readState(GameState state) {
        Minecraft mc = mc();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        state.windowFocused = mc.isWindowActive();
        state.fps = mc.getFps();
        state.inWorld = player != null && level != null && mc.gameMode != null;
        state.hudHidden = Client.hudHidden();
        if (!state.inWorld) {
            state.worldKey = "";
            state.debugOpen = false;
            return;
        }
        state.debugOpen = Era.debugOpen(mc);
        state.singleplayer = mc.getSingleplayerServer() != null;
        state.worldKey = worldKey(mc);
        state.dimension = Names.id(level.dimension());
        state.x = player.getX();
        state.y = player.getY();
        state.z = player.getZ();
        state.yaw = player.getYRot();
        state.pitch = player.getXRot();
        readCamera(state);
        ClientPacketListener connection = mc.getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(player.getUUID());
        state.ping = info == null ? -1 : info.getLatency();
        state.health = player.getHealth();
        state.hurtTime = player.hurtTime;
        state.sprinting = player.isSprinting();
        state.sneaking = player.isShiftKeyDown();
        BlockPos pos = player.blockPosition();
        state.biome = level.getBiome(pos).unwrapKey().map(Names::id).orElse("");
        state.dayTime = Client.dayTime(level);
        state.raining = level.isRaining();
        state.thundering = level.isThundering();
        state.blockLight = level.getBrightness(LightLayer.BLOCK, pos);
        state.skyLight = level.getBrightness(LightLayer.SKY, pos);
        state.gameMode = mc.gameMode.getPlayerMode().name().toLowerCase(Locale.ROOT);
        state.clearVision = !player.hasEffect(MobEffects.BLINDNESS) && !player.hasEffect(MobEffects.DARKNESS)
                && Client.fluidInCamera() == FogType.NONE;
        state.attackStrength = player.getAttackStrengthScale(0);
        state.crosshairIndicator = ((Enum<?>) mc.options.attackIndicator().get()).name().equals("CROSSHAIR");
    }

    private String worldKey(Minecraft mc) {
        if (mc.getSingleplayerServer() != null) {
            if (worldKeyServer != mc.getSingleplayerServer()) {
                worldKeyServer = mc.getSingleplayerServer();
                Path root = mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
                worldName = String.valueOf(root.getFileName());
            }
            return "sp/" + worldName;
        }
        return mc.getCurrentServer() != null ? "mp/" + mc.getCurrentServer().ip : "mp/unknown";
    }

    @Override
    public void readCamera(GameState state) {
        Vec3 pos = Names.cameraPosition(Client.camera());
        state.camX = pos.x;
        state.camY = pos.y;
        state.camZ = pos.z;
        state.camYaw = Names.cameraYaw(Client.camera());
        state.camPitch = Names.cameraPitch(Client.camera());
        state.firstPerson = mc().options.getCameraType().isFirstPerson();
    }

    private String itemId(Item item) {
        return itemIds.computeIfAbsent(item, i -> BuiltInRegistries.ITEM.getKey(i).toString());
    }

    private ItemView view(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return new ItemView(stack, itemId(stack.getItem()), stack.getHoverName().getString(), stack.getCount(),
                stack.getDamageValue(), stack.isDamageableItem() ? stack.getMaxDamage() : 0);
    }

    @Override
    public List<ItemView> armor() {
        List<ItemView> list = new ArrayList<>(4);
        LocalPlayer player = mc().player;
        if (player == null) {
            return list;
        }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET}) {
            ItemView item = view(player.getItemBySlot(slot));
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    @Override
    public ItemView mainHand() {
        return mc().player == null ? null : view(mc().player.getMainHandItem());
    }

    @Override
    public ItemView offHand() {
        return mc().player == null ? null : view(mc().player.getOffhandItem());
    }

    @Override
    public int countItem(String itemId) {
        LocalPlayer player = mc().player;
        if (player == null) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && itemId(stack.getItem()).equals(itemId)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    @Override
    public List<EffectView> effects() {
        List<EffectView> list = new ArrayList<>();
        LocalPlayer player = mc().player;
        if (player == null) {
            return list;
        }
        for (MobEffectInstance instance : player.getActiveEffects()) {
            MobEffect effect = Era.effect(instance);
            list.add(new EffectView(effect.getDisplayName().getString(), instance.getAmplifier(),
                    instance.isInfiniteDuration() ? -1 : instance.getDuration(), effect.isBeneficial(),
                    effect.getColor()));
        }
        return list;
    }

    @Override
    public boolean isKeyDown(int glfwKey) {
        return glfwKey >= 0 && Input.isKeyDown(glfwKey);
    }

    @Override
    public boolean isMouseDown(int button) {
        return MouseState.down(button);
    }

    @Override
    public GameOptions options() {
        return options;
    }

    @Override
    public void openScreen(FraxScreen screen) {
        Client.setScreen(new McScreen(screen));
    }

    @Override
    public void openVanilla(VanillaScreen screen, FraxScreen parent) {
        Minecraft mc = mc();
        Screen back = parent == null ? null : new McScreen(parent);
        Screen next = switch (screen) {
            case SINGLEPLAYER -> new SelectWorldScreen(back);
            case MULTIPLAYER -> mc.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(back)
                    : new SafetyScreen(back);
            case REALMS -> new com.mojang.realmsclient.RealmsMainScreen(back);
            case OPTIONS -> Era.options(back);
            case VIDEO_SETTINGS -> Era.videoSettings(back);
            case CONTROLS -> Era.controls(back);
            case RESOURCE_PACKS -> new PackSelectionScreen(mc.getResourcePackRepository(), repository -> {
                mc.options.updateResourcePacks(repository);
                Client.setScreen(back);
            }, mc.getResourcePackDirectory(), Component.translatable("resourcePack.title"));
            case MODS -> modsScreen(back);
        };
        if (next != null) {
            Client.setScreen(next);
        }
    }

    /** Mod Menu is optional, so its screen is created reflectively. */
    private static Screen modsScreen(Screen back) {
        try {
            return (Screen) Class.forName("com.terraformersmc.modmenu.gui.ModsScreen")
                    .getConstructor(Screen.class).newInstance(back);
        } catch (ReflectiveOperationException | LinkageError e) {
            FraxClient.LOG.warn("[FRAX] could not open Mod Menu", e);
            return null;
        }
    }

    @Override
    public boolean modsScreenAvailable() {
        return platform.isModLoaded("modmenu");
    }

    @Override
    public void closeScreen() {
        Client.setScreen(null);
    }

    @Override
    public boolean screenOpen() {
        return Client.screen() != null;
    }

    @Override
    public boolean onTitleScreen() {
        return Client.screen() instanceof TitleScreen;
    }

    @Override
    public void quitGame() {
        mc().stop();
    }

    @Override
    public void localMessage(String text) {
        Client.message(Component.literal(text));
    }

    @Override
    public void setClipboard(String text) {
        mc().keyboardHandler.setClipboard(text);
    }

    @Override
    public String getClipboard() {
        return mc().keyboardHandler.getClipboard();
    }

    @Override
    public void takeScreenshot() {
        Minecraft mc = mc();
        Screenshot.grab(mc.gameDirectory, Client.renderTarget(),
                message -> mc.execute(() -> Client.message(message)));
    }

    @Override
    public void setHudHidden(boolean hidden) {
        Client.setHudHidden(hidden);
    }

    @Override
    public boolean multiplayerAllowed() {
        return mc().allowsMultiplayer();
    }

    @Override
    public void toggleChunkBorders() {
        Names.toggleChunkBorders(mc());
    }

    @Override
    public void setHurtTint(Integer argb) {
        Overlay.setHurtTint(argb);
    }

    @Override
    public void setPerspective(int perspective) {
        CameraType[] types = CameraType.values();
        mc().options.setCameraType(types[Math.max(0, Math.min(types.length - 1, perspective))]);
    }

    @Override
    public int perspective() {
        return mc().options.getCameraType().ordinal();
    }

    @Override
    public void turnPlayer(float yawDelta) {
        if (mc().player != null) {
            // Entity.turn scales its input by 0.15.
            mc().player.turn(yawDelta / 0.15, 0);
        }
    }

    @Override
    public void setTexture(String id, int width, int height, int[] argb) {
        Texture texture = TextureStore.get(id);
        NativeImage image = texture == null ? null : texture.image();
        boolean reuse = image != null && image.getWidth() == width && image.getHeight() == height;
        if (!reuse) {
            image = new NativeImage(width, height, false);
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixels.set(image, x, y, argb[y * width + x]);
            }
        }
        if (reuse) {
            texture.upload();
        } else {
            TextureStore.add(id, image);
        }
    }

    @Override
    public int[] loadImage(String id, Path png) {
        try (InputStream in = Files.newInputStream(png)) {
            NativeImage image = NativeImage.read(in);
            int[] size = {image.getWidth(), image.getHeight()};
            TextureStore.add(id, image);
            return size;
        } catch (IOException | RuntimeException e) {
            FraxClient.LOG.warn("[FRAX] could not load {}: {}", png.getFileName(), e.toString());
            return null;
        }
    }

    @Override
    public void releaseTexture(String id) {
        TextureStore.release(id);
    }

    @Override
    public int mapColor(int x, int z, int[] heightOut) {
        ClientLevel level = mc().level;
        if (level == null || !level.hasChunk(x >> 4, z >> 4)) {
            return 0;
        }
        LevelChunk chunk = level.getChunk(x >> 4, z >> 4);
        int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
        BlockPos pos = new BlockPos(x, y, z);
        heightOut[0] = y;
        int color = chunk.getBlockState(pos).getMapColor(level, pos).col;
        return color == 0 ? 0 : 0xFF000000 | color;
    }

    @Override
    public boolean isDarkSpawnSpot(int x, int y, int z) {
        ClientLevel level = mc().level;
        if (level == null) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockPos below = pos.below();
        if (!level.getBlockState(below).isValidSpawn(level, below, EntityType.ZOMBIE)) {
            return false;
        }
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        return feet.getFluidState().isEmpty() && feet.getCollisionShape(level, pos).isEmpty()
                && head.getCollisionShape(level, pos.above()).isEmpty()
                && level.getBrightness(LightLayer.BLOCK, pos) == 0;
    }

    @Override
    public void openPath(Path path) {
        Input.openPath(path);
    }

    @Override
    public void playClickSound() {
        mc().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
