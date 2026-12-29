package gg.wkd.worldexplorer.core;

import java.util.Locale;

public enum WorldType {
    DEFAULT("default", "Default"),
    LARGE_BIOMES("large-biomes", "Large Biomes");

    private final String id;
    private final String displayName;

    WorldType(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public WorldType toggle() {
        return this == DEFAULT ? LARGE_BIOMES : DEFAULT;
    }

    public static WorldType fromId(String raw) {
        if (raw == null) {
            return DEFAULT;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if ("large-biomes".equals(normalized)
                || "large_biomes".equals(normalized)
                || "largebiomes".equals(normalized)
                || "lb".equals(normalized)) {
            return LARGE_BIOMES;
        }
        return DEFAULT;
    }
}
