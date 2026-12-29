package gg.wkd.worldexplorer.core;

import java.util.Locale;

public enum DimensionType {
    OVERWORLD(0, "minecraft:overworld", "Overworld", true),
    NETHER(-1, "minecraft:the_nether", "The Nether", true),
    END(1, "minecraft:the_end", "The End", true),
    UNSUPPORTED(0, "unsupported", "Unsupported Dimension", false);

    private final int urlId;
    private final String canonicalId;
    private final String displayName;
    private final boolean supported;

    DimensionType(int urlId, String canonicalId, String displayName, boolean supported) {
        this.urlId = urlId;
        this.canonicalId = canonicalId;
        this.displayName = displayName;
        this.supported = supported;
    }

    public int getUrlId() {
        return urlId;
    }

    public String getCanonicalId() {
        return canonicalId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isSupported() {
        return supported;
    }

    public static DimensionType fromIdentifier(String rawId) {
        if (rawId == null) {
            return UNSUPPORTED;
        }
        String normalized = rawId.trim().toLowerCase(Locale.ROOT);
        if ("minecraft:overworld".equals(normalized) || "overworld".equals(normalized)) {
            return OVERWORLD;
        }
        if ("minecraft:the_nether".equals(normalized) || "the_nether".equals(normalized) || "nether".equals(normalized)) {
            return NETHER;
        }
        if ("minecraft:the_end".equals(normalized) || "the_end".equals(normalized) || "end".equals(normalized)) {
            return END;
        }
        return UNSUPPORTED;
    }
}
