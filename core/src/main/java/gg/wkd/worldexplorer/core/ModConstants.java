package gg.wkd.worldexplorer.core;

public final class ModConstants {
    public static final String MOD_ID = "wkd_world_explorer_light";
    public static final String MOD_NAME = "WKD World Explorer Light";
    public static final String DEFAULT_BASE_URL = "https://wkd.gg/minecraft/world-explorer/";
    public static final String NETWORK_CHANNEL_PATH = "seed_sync";

    /** Fixed tag on every link, so wkd.gg can count visits that come from the mod. Says nothing about the player or world. */
    public static final String LINK_TAG = "utm_source=wkd-mod&utm_medium=referral";

    public static final String CLIENT_CONFIG_FILE = "wkd-world-explorer-light.json";
    public static final String SERVER_CONFIG_FILE = "wkd-world-explorer-light-server.json";

    public static final double DEFAULT_ZOOM_2D = 0.5;
    public static final double MIN_ZOOM_2D = 0.000001;
    public static final double MAX_ZOOM_2D = 32.0;

    public static final double DEFAULT_DISTANCE_3D = 60.0;
    public static final double MIN_DISTANCE_3D = 1.0;
    public static final double MAX_DISTANCE_3D = 899.999;

    public static final long DEFAULT_COOLDOWN_MS = 1500L;
    public static final long SEED_PROBE_TIMEOUT_MS = 1500L;

    public static final double WORLD_BORDER = 29_999_984.0;
    public static final int MIN_BLOCK_Y = -2048;
    public static final int MAX_BLOCK_Y = 2048;

    private ModConstants() {
    }
}
