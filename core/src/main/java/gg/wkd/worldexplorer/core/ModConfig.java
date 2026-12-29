package gg.wkd.worldexplorer.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private String openBehavior = OpenBehavior.CONFIRM.getId();
    private String viewMode = ViewMode.VIEW_3D.getId();
    private boolean autoPauseSingleplayer = true;
    private boolean autoProbeSeedCommand = true;
    private double defaultZoom2d = ModConstants.DEFAULT_ZOOM_2D;
    private double defaultDistance3d = ModConstants.DEFAULT_DISTANCE_3D;
    private String baseUrl = ModConstants.DEFAULT_BASE_URL;
    private Map<String, SavedServerSeed> serverSeeds = new LinkedHashMap<String, SavedServerSeed>();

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
        } catch (IOException | JsonParseException ignored) {
            return defaults();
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
        Files.write(file, json.getBytes(StandardCharsets.UTF_8));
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

    public SavedServerSeed getServerSeed(String serverKey) {
        String key = WorldContext.normalizeServerKey(serverKey);
        if (key == null || serverSeeds == null) {
            return null;
        }
        return serverSeeds.get(key);
    }

    public void putServerSeed(String serverKey, long seed, WorldType worldType) {
        String key = WorldContext.normalizeServerKey(serverKey);
        if (key == null) {
            return;
        }
        if (serverSeeds == null) {
            serverSeeds = new LinkedHashMap<String, SavedServerSeed>();
        }
        serverSeeds.put(key, new SavedServerSeed(seed, worldType != null ? worldType : WorldType.DEFAULT));
    }

    public boolean removeServerSeed(String serverKey) {
        String key = WorldContext.normalizeServerKey(serverKey);
        if (key == null || serverSeeds == null) {
            return false;
        }
        return serverSeeds.remove(key) != null;
    }

    public int getSavedServerCount() {
        return serverSeeds == null ? 0 : serverSeeds.size();
    }

    public static final class SavedServerSeed {
        private long seed;
        private String worldType = WorldType.DEFAULT.getId();

        public SavedServerSeed() {
        }

        public SavedServerSeed(long seed, WorldType worldType) {
            this.seed = seed;
            this.worldType = (worldType != null ? worldType : WorldType.DEFAULT).getId();
        }

        public long getSeed() {
            return seed;
        }

        public WorldType getWorldType() {
            return WorldType.fromId(worldType);
        }

        public void sanitize() {
            this.worldType = getWorldType().getId();
        }
    }
}
