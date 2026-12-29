package gg.wkd.worldexplorer.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Server-side configuration for optional seed synchronization.
 * shareSeed defaults to false so accidentally installing this JAR on a dedicated server
 * never leaks the server seed unless an administrator explicitly opts in.
 */
public final class ServerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private boolean shareSeed = false;
    private boolean opOnly = false;

    public static ServerConfig defaults() {
        return new ServerConfig();
    }

    public static ServerConfig loadOrCreate(Path file) {
        if (file == null) {
            return defaults();
        }
        if (!Files.exists(file)) {
            ServerConfig config = defaults();
            try {
                config.save(file);
            } catch (IOException ignored) {
                // Keep defaults in memory if filesystem is read-only.
            }
            return config;
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            String json = new String(bytes, StandardCharsets.UTF_8);
            ServerConfig parsed = GSON.fromJson(json, ServerConfig.class);
            return parsed != null ? parsed : defaults();
        } catch (IOException | JsonParseException ignored) {
            return defaults();
        }
    }

    public void save(Path file) throws IOException {
        if (file == null) {
            return;
        }
        Path parent = file.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        String json = GSON.toJson(this) + "\n";
        Files.write(file, json.getBytes(StandardCharsets.UTF_8));
    }

    public boolean isShareSeed() {
        return shareSeed;
    }

    public void setShareSeed(boolean shareSeed) {
        this.shareSeed = shareSeed;
    }

    public boolean isOpOnly() {
        return opOnly;
    }

    public void setOpOnly(boolean opOnly) {
        this.opOnly = opOnly;
    }
}
