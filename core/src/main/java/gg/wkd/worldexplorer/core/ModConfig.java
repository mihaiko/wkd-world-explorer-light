package gg.wkd.worldexplorer.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class ModConfig {
    private static final String WORLD_SEPARATOR = "#";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private String openBehavior = OpenBehavior.CONFIRM.getId();
    private String viewMode = ViewMode.VIEW_3D.getId();
    private boolean autoPauseSingleplayer = true;
    private boolean autoProbeSeedCommand = true;
    private double defaultZoom2d = ModConstants.DEFAULT_ZOOM_2D;
    private double defaultDistance3d = ModConstants.DEFAULT_DISTANCE_3D;
    private String baseUrl = ModConstants.DEFAULT_BASE_URL;
    /** Keys: the server's address, or address#worldHash for a seed known to belong to that world. */
    private Map<String, SavedServerSeed> serverSeeds = new LinkedHashMap<String, SavedServerSeed>();
    /** Addresses seen moving the player between worlds without a new connection. */
    private Set<String> serverNetworks = new LinkedHashSet<String>();

    public static ModConfig defaults() {
        return new ModConfig();
    }

    public static ModConfig load(Path file) {
        if (file == null || !Files.exists(file)) {
            return defaults();
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            String json = new String(bytes, StandardCharsets.UTF_8);
            ModConfig parsed = GSON.fromJson(json, ModConfig.class);
            if (parsed == null) {
                return defaults();
            }
            parsed.sanitize();
            return parsed;
        } catch (IOException | JsonParseException | NumberFormatException e) {
            // Keep the player's file: the next save would write over it, saved seeds included.
            backUpUnreadable(file, e);
            return defaults();
        }
    }

    private static void backUpUnreadable(Path file, Exception reason) {
        String name = file.getFileName().toString();
        for (int i = 1; i <= 100; i++) {
            Path backup = file.resolveSibling(name + ".unreadable" + (i == 1 ? "" : "-" + i));
            if (Files.exists(backup)) {
                continue;
            }
            try {
                Files.copy(file, backup);
                System.err.println("[" + ModConstants.MOD_NAME + "] Could not read " + name + " (" + reason.getMessage()
                        + "). Using the default settings; your file is kept as " + backup.getFileName() + ".");
            } catch (IOException copyFailed) {
                System.err.println("[" + ModConstants.MOD_NAME + "] Could not read " + name + " or copy it: " + copyFailed);
            }
            return;
        }
    }

    public void save(Path file) throws IOException {
        if (file == null) {
            return;
        }
        sanitize();
        Path parent = file.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        String json = GSON.toJson(this) + "\n";
        // Write next to the file and swap, so a crash half way never leaves a cut-off file.
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temp, json.getBytes(StandardCharsets.UTF_8));
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    public void sanitize() {
        openBehavior = getOpenBehavior().getId();
        viewMode = getViewMode().getId();
        if (!Double.isFinite(defaultZoom2d) || defaultZoom2d < ModConstants.MIN_ZOOM_2D || defaultZoom2d > ModConstants.MAX_ZOOM_2D) {
            defaultZoom2d = ModConstants.DEFAULT_ZOOM_2D;
        }
        if (!Double.isFinite(defaultDistance3d) || defaultDistance3d < ModConstants.MIN_DISTANCE_3D || defaultDistance3d > ModConstants.MAX_DISTANCE_3D) {
            defaultDistance3d = ModConstants.DEFAULT_DISTANCE_3D;
        }
        baseUrl = WorldExplorerUrlBuilder.normalizeBaseUrl(baseUrl);
        Map<String, SavedServerSeed> normalized = new LinkedHashMap<String, SavedServerSeed>();
        if (serverSeeds != null) {
            for (Map.Entry<String, SavedServerSeed> entry : serverSeeds.entrySet()) {
                String key = WorldContext.normalizeServerKey(entry.getKey());
                SavedServerSeed value = entry.getValue();
                if (key != null && value != null) {
                    value.sanitize();
                    normalized.put(key, value);
                }
            }
        }
        serverSeeds = normalized;
        if (serverNetworks == null) {
            serverNetworks = new LinkedHashSet<String>();
        }
    }

    public OpenBehavior getOpenBehavior() {
        return OpenBehavior.fromId(openBehavior);
    }

    public void setOpenBehavior(OpenBehavior behavior) {
        this.openBehavior = (behavior != null ? behavior : OpenBehavior.CONFIRM).getId();
    }

    public ViewMode getViewMode() {
        return ViewMode.fromId(viewMode);
    }

    public void setViewMode(ViewMode mode) {
        this.viewMode = (mode != null ? mode : ViewMode.VIEW_3D).getId();
    }

    public boolean isAutoPauseSingleplayer() {
        return autoPauseSingleplayer;
    }

    public void setAutoPauseSingleplayer(boolean autoPauseSingleplayer) {
        this.autoPauseSingleplayer = autoPauseSingleplayer;
    }

    public boolean isAutoProbeSeedCommand() {
        return autoProbeSeedCommand;
    }

    public void setAutoProbeSeedCommand(boolean autoProbeSeedCommand) {
        this.autoProbeSeedCommand = autoProbeSeedCommand;
    }

    public double getDefaultZoom2d() {
        return defaultZoom2d;
    }

    public void setDefaultZoom2d(double defaultZoom2d) {
        if (Double.isFinite(defaultZoom2d)) {
            this.defaultZoom2d = Math.max(ModConstants.MIN_ZOOM_2D, Math.min(ModConstants.MAX_ZOOM_2D, defaultZoom2d));
        }
    }

    public double getDefaultDistance3d() {
        return defaultDistance3d;
    }

    public void setDefaultDistance3d(double defaultDistance3d) {
        if (Double.isFinite(defaultDistance3d)) {
            this.defaultDistance3d = Math.max(ModConstants.MIN_DISTANCE_3D, Math.min(ModConstants.MAX_DISTANCE_3D, defaultDistance3d));
        }
    }

    public String getBaseUrl() {
        return WorldExplorerUrlBuilder.normalizeBaseUrl(baseUrl);
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = WorldExplorerUrlBuilder.normalizeBaseUrl(baseUrl);
    }

    /**
     * Finds the seed saved for the world the player is in.
     *
     * @param worldHash the world's seed fingerprint, or null when the game doesn't send one.
     */
    public FoundSeed findServerSeed(String serverKey, Long worldHash) {
        String key = WorldContext.normalizeServerKey(serverKey);
        if (key == null || serverSeeds == null) {
            return null;
        }
        SavedServerSeed plain = serverSeeds.get(key);
        if (worldHash != null) {
            SavedServerSeed exact = serverSeeds.get(worldKey(key, worldHash));
            if (exact != null) {
                return new FoundSeed(exact, false);
            }
            boolean sameWorld = plain != null
                    && (worldHash.equals(plain.worldHash) || WorldHash.matches(worldHash, plain.seed));
            return sameWorld ? new FoundSeed(plain, false) : null;
        }

        int count = plain != null ? 1 : 0;
        SavedServerSeed latest = plain;
        for (Map.Entry<String, SavedServerSeed> entry : serverSeeds.entrySet()) {
            if (entry.getKey().startsWith(key + WORLD_SEPARATOR)) {
                count++;
                if (plain == null) {
                    latest = entry.getValue();
                }
            }
        }
        return latest == null ? null : new FoundSeed(latest, count > 1 || isServerNetwork(key));
    }

    public void putServerSeed(String serverKey, Long worldHash, long seed, WorldType worldType, boolean typed) {
        String key = WorldContext.normalizeServerKey(serverKey);
        if (key == null) {
            return;
        }
        if (serverSeeds == null) {
            serverSeeds = new LinkedHashMap<String, SavedServerSeed>();
        }
        SavedServerSeed entry = new SavedServerSeed(seed, worldType != null ? worldType : WorldType.DEFAULT);
        entry.typed = typed;
        if (WorldHash.matches(worldHash, seed)) {
            serverSeeds.put(worldKey(key, worldHash), entry);
        } else {
            // A server may send a made-up fingerprint: remember which one the seed was entered under.
            entry.worldHash = worldHash;
            serverSeeds.put(key, entry);
        }
    }

    /** Removes the seed saved for the world the player is in; seeds of the server's other worlds stay. */
    public boolean removeServerSeed(String serverKey, Long worldHash) {
        boolean removed = false;
        FoundSeed found = findServerSeed(serverKey, worldHash);
        while (found != null) {
            removed |= serverSeeds.values().remove(found.entry);
            FoundSeed next = findServerSeed(serverKey, worldHash);
            if (worldHash == null || (next != null && next.entry == found.entry)) {
                break;
            }
            found = next;
        }
        return removed;
    }

    public boolean isServerNetwork(String serverKey) {
        String key = WorldContext.normalizeServerKey(serverKey);
        return key != null && serverNetworks != null && serverNetworks.contains(key);
    }

    /** @return true if this address wasn't known as a network before. */
    public boolean markServerNetwork(String serverKey) {
        String key = WorldContext.normalizeServerKey(serverKey);
        if (key == null) {
            return false;
        }
        if (serverNetworks == null) {
            serverNetworks = new LinkedHashSet<String>();
        }
        return serverNetworks.add(key);
    }

    private static String worldKey(String serverKey, long worldHash) {
        return serverKey + WORLD_SEPARATOR + Long.toHexString(worldHash);
    }

    public int getSavedServerCount() {
        return serverSeeds == null ? 0 : serverSeeds.size();
    }

    /** A saved seed, and whether it could be for another world of the same server. */
    public static final class FoundSeed {
        public final SavedServerSeed entry;
        public final boolean uncertain;

        FoundSeed(SavedServerSeed entry, boolean uncertain) {
            this.entry = entry;
            this.uncertain = uncertain;
        }
    }

    public static final class SavedServerSeed {
        private long seed;
        private String worldType = WorldType.DEFAULT.getId();
        /** True when the player typed it, false when it came from /seed. */
        private boolean typed = true;
        /** The fingerprint it was entered under, when that one doesn't match the seed. */
        private Long worldHash;

        public SavedServerSeed() {
        }

        public SavedServerSeed(long seed, WorldType worldType) {
            this.seed = seed;
            this.worldType = (worldType != null ? worldType : WorldType.DEFAULT).getId();
        }

        public long getSeed() {
            return seed;
        }

        public boolean isTyped() {
            return typed;
        }

        public WorldType getWorldType() {
            return WorldType.fromId(worldType);
        }

        public void sanitize() {
            this.worldType = getWorldType().getId();
        }
    }
}
