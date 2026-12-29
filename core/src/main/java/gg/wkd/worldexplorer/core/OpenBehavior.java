package gg.wkd.worldexplorer.core;

import java.util.Locale;

public enum OpenBehavior {
    CONFIRM("confirm", "Confirmation Dialog"),
    DIRECT("direct", "Direct Open");

    private final String id;
    private final String displayName;

    OpenBehavior(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public OpenBehavior next() {
        return this == CONFIRM ? DIRECT : CONFIRM;
    }

    public static OpenBehavior fromId(String raw) {
        if (raw == null) {
            return CONFIRM;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if ("direct".equals(normalized)) {
            return DIRECT;
        }
        return CONFIRM;
    }
}
