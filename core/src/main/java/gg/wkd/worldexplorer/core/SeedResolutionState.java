package gg.wkd.worldexplorer.core;

import java.util.function.LongSupplier;

/**
 * Tracks session-scoped multiplayer seed state and resolves the active world seed in priority order:
 * singleplayer world, server sync packet, saved per-server cache, then /seed chat output.
 */
public final class SeedResolutionState {
    private final LongSupplier clockMs;

    private String activeServerKey;
    private Long serverSyncedSeed;
    private WorldType serverSyncedWorldType;
    private Long probedSeed;
    private boolean seedCommandAttempted;
    private boolean seedCommandDenied;
    private boolean awaitingProbeResponse;
    private long probeStartedAtMs;

    public SeedResolutionState() {
        this(System::currentTimeMillis);
    }

    public SeedResolutionState(LongSupplier clockMs) {
        this.clockMs = clockMs;
    }

    public void resetSession() {
        activeServerKey = null;
        serverSyncedSeed = null;
        serverSyncedWorldType = null;
        probedSeed = null;
        seedCommandAttempted = false;
        seedCommandDenied = false;
        awaitingProbeResponse = false;
        probeStartedAtMs = 0L;
    }

    public void ensureServerKey(String serverKey) {
        String normalized = WorldContext.normalizeServerKey(serverKey);
        if ((normalized == null && activeServerKey != null)
                || (normalized != null && !normalized.equals(activeServerKey))) {
            resetSession();
            activeServerKey = normalized;
        }
    }

    public void onServerSyncedSeed(String serverKey, long seed, WorldType worldType) {
        ensureServerKey(serverKey);
        this.serverSyncedSeed = seed;
        this.serverSyncedWorldType = worldType != null ? worldType : WorldType.DEFAULT;
        this.awaitingProbeResponse = false;
    }

    public void onSeedCommandSuccess(long seed) {
        this.probedSeed = seed;
        this.seedCommandAttempted = true;
        this.seedCommandDenied = false;
        this.awaitingProbeResponse = false;
    }

    public void onSeedCommandDenied() {
        this.seedCommandAttempted = true;
        this.seedCommandDenied = true;
        this.awaitingProbeResponse = false;
    }

    public boolean canAutoProbe(ModConfig config) {
        return config != null
                && config.isAutoProbeSeedCommand()
                && !seedCommandAttempted
                && !seedCommandDenied
                && !awaitingProbeResponse;
    }

    public boolean isAwaitingProbeResponse() {
        return awaitingProbeResponse;
    }

    public boolean isSeedCommandDenied() {
        return seedCommandDenied;
    }

    public void markProbeStarted() {
        this.seedCommandAttempted = true;
        this.awaitingProbeResponse = true;
        this.probeStartedAtMs = clockMs.getAsLong();
    }

    /**
     * Checks if an in-flight /seed probe timed out (e.g., server silently swallowed the command).
     */
    public boolean pollProbeTimeout(long timeoutMs) {
        if (!awaitingProbeResponse) {
            return false;
        }
        if (clockMs.getAsLong() - probeStartedAtMs >= timeoutMs) {
            this.awaitingProbeResponse = false;
            this.seedCommandDenied = true;
            return true;
        }
        return false;
    }

    public ResolvedSeed resolve(WorldContext ctx, ModConfig config) {
        if (ctx == null) {
            return ResolvedSeed.unknown();
        }

        if (ctx.isSingleplayer() && ctx.getDirectSeed() != null) {
            WorldType wt = ctx.getDirectWorldType() != null ? ctx.getDirectWorldType() : WorldType.DEFAULT;
            return new ResolvedSeed(SeedSource.SINGLEPLAYER, ctx.getDirectSeed(), wt);
        }

        ensureServerKey(ctx.getServerKey());

        if (serverSyncedSeed != null) {
            WorldType wt = serverSyncedWorldType != null ? serverSyncedWorldType : WorldType.DEFAULT;
            return new ResolvedSeed(SeedSource.SERVER_SYNC, serverSyncedSeed, wt);
        }

        if (config != null && ctx.getServerKey() != null) {
            ModConfig.SavedServerSeed saved = config.getServerSeed(ctx.getServerKey());
            if (saved != null) {
                return new ResolvedSeed(SeedSource.SAVED_CACHE, saved.getSeed(), saved.getWorldType());
            }
        }

        if (probedSeed != null) {
            return new ResolvedSeed(SeedSource.SEED_COMMAND, probedSeed, WorldType.DEFAULT);
        }

        return ResolvedSeed.unknown();
    }

    public enum SeedSource {
        SINGLEPLAYER("Singleplayer"),
        SERVER_SYNC("Server Sync"),
        SAVED_CACHE("Saved for Server"),
        SEED_COMMAND("/seed Command"),
        UNKNOWN("Unknown");

        private final String label;

        SeedSource(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public static final class ResolvedSeed {
        private final SeedSource source;
        private final Long seed;
        private final WorldType worldType;

        public ResolvedSeed(SeedSource source, Long seed, WorldType worldType) {
            this.source = source;
            this.seed = seed;
            this.worldType = worldType != null ? worldType : WorldType.DEFAULT;
        }

        public static ResolvedSeed unknown() {
            return new ResolvedSeed(SeedSource.UNKNOWN, null, WorldType.DEFAULT);
        }

        public boolean isKnown() {
            return seed != null;
        }

        public SeedSource getSource() {
            return source;
        }

        public Long getSeed() {
            return seed;
        }

        public WorldType getWorldType() {
            return worldType;
        }
    }
}
