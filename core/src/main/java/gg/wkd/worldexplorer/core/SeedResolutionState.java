package gg.wkd.worldexplorer.core;

import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Tracks what is known about seeds while the player is on a server and picks the one to use:
 * singleplayer world, then a seed the player typed (now or saved earlier), then the seed the
 * server shares, then a /seed answer saved earlier, then a /seed answer from this session.
 *
 * Everything is kept per world, because a server network can move the player between worlds
 * with different seeds behind one address.
 */
public final class SeedResolutionState {
    private final LongSupplier clockMs;

    private String activeServerKey;
    private final Map<Long, WorldSeeds> worlds = new HashMap<Long, WorldSeeds>();
    private WorldSeeds current = new WorldSeeds();
    private boolean awaitingProbeResponse;
    private long probeStartedAtMs;

    public SeedResolutionState() {
        this(System::currentTimeMillis);
    }

    public SeedResolutionState(LongSupplier clockMs) {
        this.clockMs = clockMs;
        resetSession();
    }

    public void resetSession() {
        activeServerKey = null;
        worlds.clear();
        current = new WorldSeeds();
        worlds.put(null, current);
        awaitingProbeResponse = false;
        probeStartedAtMs = 0L;
    }

    /**
     * Switches to the world the player is in now.
     *
     * @param worldHash the world's seed fingerprint, or null when the game doesn't send one.
     */
    public void enterWorld(String serverKey, Long worldHash) {
        String normalized = WorldContext.normalizeServerKey(serverKey);
        if (activeServerKey != null && !activeServerKey.equals(normalized)) {
            resetSession();
        }
        activeServerKey = normalized;

        WorldSeeds world = worlds.get(worldHash);
        if (world == null) {
            world = new WorldSeeds();
            worlds.put(worldHash, world);
        }
        if (world != current) {
            current = world;
            // An answer still on its way belongs to the world the player just left.
            awaitingProbeResponse = false;
        }
    }

    public void onServerSyncedSeed(String serverKey, Long worldHash, long seed, WorldType worldType) {
        enterWorld(serverKey, worldHash);
        current.syncedSeed = seed;
        current.syncedWorldType = worldType != null ? worldType : WorldType.DEFAULT;
        this.awaitingProbeResponse = false;
    }

    /** The player typed this seed, or confirmed it in the dialog. */
    public void onTypedSeed(long seed, WorldType worldType) {
        current.typedSeed = seed;
        current.typedWorldType = worldType != null ? worldType : WorldType.DEFAULT;
        this.awaitingProbeResponse = false;
    }

    public void onSeedCommandSuccess(long seed) {
        current.probedSeed = seed;
        current.seedCommandAttempted = true;
        current.seedCommandDenied = false;
        if (current.typedSeed != null && current.typedSeed != seed) {
            // The server's own answer is newer and right.
            current.typedSeed = null;
        }
        this.awaitingProbeResponse = false;
    }

    public void onSeedCommandDenied() {
        current.seedCommandAttempted = true;
        current.seedCommandDenied = true;
        this.awaitingProbeResponse = false;
    }

    /** Forgets what the player typed or asked for here. The seed the server shares stays: it is sent only on joining. */
    public void clearPlayerSeeds() {
        current.typedSeed = null;
        current.probedSeed = null;
        current.seedCommandAttempted = false;
        current.seedCommandDenied = false;
        this.awaitingProbeResponse = false;
    }

    public boolean canAutoProbe(ModConfig config) {
        return config != null
                && config.isAutoProbeSeedCommand()
                && !current.seedCommandAttempted
                && !current.seedCommandDenied
                && !awaitingProbeResponse;
    }

    public boolean isAwaitingProbeResponse() {
        return awaitingProbeResponse;
    }

    public boolean isSeedCommandDenied() {
        return current.seedCommandDenied;
    }

    public void markProbeStarted() {
        current.seedCommandAttempted = true;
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
            current.seedCommandDenied = true;
            return true;
        }
        return false;
    }

    public ResolvedSeed resolve(WorldContext ctx, ModConfig config) {
        if (ctx == null) {
            return ResolvedSeed.unknown();
        }

        if (ctx.isSingleplayer() && ctx.getDirectSeed() != null) {
            return new ResolvedSeed(SeedSource.SINGLEPLAYER, ctx.getDirectSeed(), ctx.getDirectWorldType());
        }

        enterWorld(ctx.getServerKey(), ctx.getWorldHash());

        if (current.typedSeed != null) {
            return new ResolvedSeed(SeedSource.TYPED, current.typedSeed, current.typedWorldType);
        }

        ModConfig.FoundSeed saved = config != null ? config.findServerSeed(ctx.getServerKey(), ctx.getWorldHash()) : null;
        if (saved != null && saved.entry.isTyped() && !(saved.uncertain && current.syncedSeed != null)) {
            return fromSaved(saved);
        }

        if (current.syncedSeed != null) {
            return new ResolvedSeed(SeedSource.SERVER_SYNC, current.syncedSeed, current.syncedWorldType);
        }

        if (saved != null && !(saved.uncertain && current.probedSeed != null)) {
            return fromSaved(saved);
        }

        if (current.probedSeed != null) {
            return new ResolvedSeed(SeedSource.SEED_COMMAND, current.probedSeed, WorldType.DEFAULT);
        }

        return ResolvedSeed.unknown();
    }

    private static ResolvedSeed fromSaved(ModConfig.FoundSeed saved) {
        return new ResolvedSeed(SeedSource.SAVED_CACHE, saved.entry.getSeed(), saved.entry.getWorldType(), saved.uncertain);
    }

    /** What is known about one world of the server the player is on. */
    private static final class WorldSeeds {
        private Long syncedSeed;
        private WorldType syncedWorldType;
        private Long typedSeed;
        private WorldType typedWorldType;
        private Long probedSeed;
        private boolean seedCommandAttempted;
        private boolean seedCommandDenied;
    }

    public enum SeedSource {
        SINGLEPLAYER("Singleplayer"),
        TYPED("Entered by You"),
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
        private final boolean uncertain;

        public ResolvedSeed(SeedSource source, Long seed, WorldType worldType) {
            this(source, seed, worldType, false);
        }

        public ResolvedSeed(SeedSource source, Long seed, WorldType worldType, boolean uncertain) {
            this.source = source;
            this.seed = seed;
            this.worldType = worldType != null ? worldType : WorldType.DEFAULT;
            this.uncertain = uncertain;
        }

        public static ResolvedSeed unknown() {
            return new ResolvedSeed(SeedSource.UNKNOWN, null, WorldType.DEFAULT);
        }

        public boolean isKnown() {
            return seed != null;
        }

        /** The server has several worlds and nothing tells which of them this saved seed is for. */
        public boolean isUncertain() {
            return uncertain;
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
