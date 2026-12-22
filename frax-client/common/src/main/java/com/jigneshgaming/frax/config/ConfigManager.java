package com.jigneshgaming.frax.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Owns config/frax. Settings are kept per Minecraft version; AI settings, crash
 * history and playtime are shared. The API key file is never exported.
 */
public final class ConfigManager {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final long MAX_FILE = 2_000_000;
    private static final int KEEP_BACKUPS = 20;
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    /** Files inside the per-version folder that may be exported or imported. */
    private static final Set<String> VERSION_FILES = Set.of("config.json", "hud.json", "profiles.json", "waypoints.json");
    private static final Set<String> SHARED_FILES = Set.of("ai.json", "modprofiles.json");

    private final Path root;
    private final Path versionDir;
    private final List<String> warnings = new ArrayList<>();

    public ConfigManager(Path configDir, String minecraftVersion) {
        this.root = configDir.resolve("frax");
        this.versionDir = root.resolve(minecraftVersion.replaceAll("[^A-Za-z0-9._-]", "_"));
    }

    public Path root() {
        return root;
    }

    public Path versionFile(String name) {
        return versionDir.resolve(name);
    }

    public Path sharedFile(String name) {
        return root.resolve(name);
    }

    public Path backupsDir() {
        return root.resolve("backups");
    }

    public Path exportsDir() {
        return root.resolve("exports");
    }

    public List<String> warnings() {
        return warnings;
    }

    /** Reads a JSON object; a missing file yields an empty object, a broken one is set aside. */
    public JsonObject read(Path file) {
        if (!Files.exists(file)) {
            return new JsonObject();
        }
        try {
            if (Files.size(file) > MAX_FILE) {
                throw new IOException("file too large");
            }
            JsonElement e = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            if (!e.isJsonObject()) {
                throw new IOException("not a JSON object");
            }
            return e.getAsJsonObject();
        } catch (IOException | RuntimeException ex) {
            Path aside = file.resolveSibling(file.getFileName() + ".broken-" + LocalDateTime.now().format(STAMP));
            try {
                Files.move(file, aside);
            } catch (IOException ignored) {
                // Leave it; defaults are used either way.
            }
            warnings.add(file.getFileName() + " was unreadable and has been reset (old copy: " + aside.getFileName() + ")");
            return new JsonObject();
        }
    }

    public void write(Path file, JsonElement json) {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(tmp, GSON.toJson(json), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            warnings.add("Could not save " + file.getFileName() + ": " + e.getMessage());
        }
    }

    private Path zip(Path target) throws IOException {
        Files.createDirectories(target.getParent());
        try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(target))) {
            for (String name : VERSION_FILES.stream().sorted().toList()) {
                add(out, "version/" + name, versionFile(name));
            }
            for (String name : SHARED_FILES.stream().sorted().toList()) {
                add(out, "shared/" + name, sharedFile(name));
            }
        }
        return target;
    }

    private static void add(ZipOutputStream out, String name, Path file) throws IOException {
        if (Files.isRegularFile(file)) {
            out.putNextEntry(new ZipEntry(name));
            Files.copy(file, out);
            out.closeEntry();
        }
    }

    public Path backup(String label) throws IOException {
        String safe = label.replaceAll("[^A-Za-z0-9_-]", "");
        Path zip = zip(backupsDir().resolve("backup-" + LocalDateTime.now().format(STAMP) + "-" + safe + ".zip"));
        List<Path> all = backups();
        for (int i = KEEP_BACKUPS; i < all.size(); i++) {
            Files.deleteIfExists(all.get(i));
        }
        return zip;
    }

    public Path export() throws IOException {
        return zip(exportsDir().resolve("frax-config-" + LocalDateTime.now().format(STAMP) + ".zip"));
    }

    private static List<Path> zipsIn(Path dir) {
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> s = Files.list(dir)) {
            return s.filter(p -> p.toString().endsWith(".zip"))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    public List<Path> backups() {
        return zipsIn(backupsDir());
    }

    public List<Path> exports() {
        return zipsIn(exportsDir());
    }

    /**
     * Replaces settings with the contents of an export or backup. Only known
     * JSON files are accepted, and the current settings are backed up first.
     */
    public int importZip(Path zip) throws IOException {
        List<Path> targets = new ArrayList<>();
        List<byte[]> contents = new ArrayList<>();
        try (ZipInputStream in = new ZipInputStream(Files.newInputStream(zip))) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                String name = entry.getName();
                Path target = null;
                if (name.startsWith("version/") && VERSION_FILES.contains(name.substring(8))) {
                    target = versionFile(name.substring(8));
                } else if (name.startsWith("shared/") && SHARED_FILES.contains(name.substring(7))) {
                    target = sharedFile(name.substring(7));
                }
                if (target == null) {
                    continue;
                }
                byte[] data = readLimited(in);
                JsonElement parsed = JsonParser.parseString(new String(data, StandardCharsets.UTF_8));
                if (!parsed.isJsonObject()) {
                    throw new IOException(name + " is not a JSON object");
                }
                targets.add(target);
                contents.add(data);
            }
        } catch (RuntimeException e) {
            throw new IOException("Invalid config archive: " + e.getMessage(), e);
        }
        if (targets.isEmpty()) {
            throw new IOException("No FRAX settings found in " + zip.getFileName());
        }
        backup("pre-import");
        for (int i = 0; i < targets.size(); i++) {
            Files.createDirectories(targets.get(i).getParent());
            Files.write(targets.get(i), contents.get(i));
        }
        return targets.size();
    }

    private static byte[] readLimited(InputStream in) throws IOException {
        byte[] data = in.readNBytes((int) MAX_FILE + 1);
        if (data.length > MAX_FILE) {
            throw new IOException("entry too large");
        }
        return data;
    }

    /** Backs up, then deletes this version's settings so defaults apply. */
    public void resetAll() throws IOException {
        backup("pre-reset");
        for (String name : VERSION_FILES) {
            Files.deleteIfExists(versionFile(name));
        }
    }

    public static void writeText(Path file, String text) throws IOException {
        Files.createDirectories(file.getParent());
        try (OutputStream out = Files.newOutputStream(file)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        }
    }
}
