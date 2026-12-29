package gg.wkd.worldexplorer.core;

import java.util.Locale;

public enum ViewMode {
    VIEW_3D("3d", "3D"),
    VIEW_2D("2d", "2D");

    private final String id;
    private final String displayName;

    ViewMode(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ViewMode next() {
        return this == VIEW_3D ? VIEW_2D : VIEW_3D;
    }

    public static ViewMode fromId(String raw) {
        if (raw == null) {
            return VIEW_3D;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if ("2d".equals(normalized) || "view_2d".equals(normalized)) {
            return VIEW_2D;
        }
        return VIEW_3D;
    }
}
