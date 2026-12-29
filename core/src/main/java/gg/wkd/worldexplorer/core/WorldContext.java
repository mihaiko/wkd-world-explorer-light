package gg.wkd.worldexplorer.core;

public final class WorldContext {
    private final String mcVersion;
    private final DimensionType dimension;
    private final String rawDimensionId;
    private final double x;
    private final double y;
    private final double z;
    private final float playerYawDegrees;
    private final boolean singleplayer;
    private final String serverKey;
    private final Long directSeed;
    private final WorldType directWorldType;
    private final Long worldHash;
    private final boolean customWorld;

    public WorldContext(
            String mcVersion,
            DimensionType dimension,
            String rawDimensionId,
            double x,
            double y,
            double z,
            float playerYawDegrees,
            boolean singleplayer,
            String serverKey,
            Long directSeed,
            WorldType directWorldType
    ) {
        this(mcVersion, dimension, rawDimensionId, x, y, z, playerYawDegrees, singleplayer, serverKey,
                directSeed, directWorldType, null, false);
    }

    /**
     * @param worldHash   the world's seed fingerprint as the server sent it, or null when unknown.
     * @param customWorld true for worlds World Explorer can't draw: Superflat, Amplified, modded generation.
     */
    public WorldContext(
            String mcVersion,
            DimensionType dimension,
            String rawDimensionId,
            double x,
            double y,
            double z,
            float playerYawDegrees,
            boolean singleplayer,
            String serverKey,
            Long directSeed,
            WorldType directWorldType,
            Long worldHash,
            boolean customWorld
    ) {
        this.mcVersion = MinecraftVersionSupport.normalizeVersion(mcVersion);
        this.dimension = dimension != null ? dimension : DimensionType.UNSUPPORTED;
        this.rawDimensionId = rawDimensionId != null ? rawDimensionId : this.dimension.getCanonicalId();
        this.x = x;
        this.y = y;
        this.z = z;
        this.playerYawDegrees = playerYawDegrees;
        this.singleplayer = singleplayer;
        this.serverKey = normalizeServerKey(serverKey);
        this.directSeed = directSeed;
        this.directWorldType = directWorldType;
        this.worldHash = worldHash;
        this.customWorld = customWorld;
    }

    public static String normalizeServerKey(String serverKey) {
        if (serverKey == null) {
            return null;
        }
        String trimmed = serverKey.trim().toLowerCase();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public String getMcVersion() {
        return mcVersion;
    }

    public DimensionType getDimension() {
        return dimension;
    }

    public String getRawDimensionId() {
        return rawDimensionId;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public int getBlockX() {
        return (int) Math.floor(x);
    }

    public int getBlockY() {
        return (int) Math.floor(y);
    }

    public int getBlockZ() {
        return (int) Math.floor(z);
    }

    public float getPlayerYawDegrees() {
        return playerYawDegrees;
    }

    public boolean isSingleplayer() {
        return singleplayer;
    }

    public String getServerKey() {
        return serverKey;
    }

    public Long getDirectSeed() {
        return directSeed;
    }

    public WorldType getDirectWorldType() {
        return directWorldType;
    }

    public Long getWorldHash() {
        return worldHash;
    }

    public boolean isCustomWorld() {
        return customWorld;
    }

    public boolean isSupportedDimension() {
        return dimension.isSupported();
    }
}
