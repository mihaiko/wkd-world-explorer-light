package gg.wkd.worldexplorer.client;

import gg.wkd.worldexplorer.core.CooldownGuard;
import gg.wkd.worldexplorer.core.ModConfig;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.OpenBehavior;
import gg.wkd.worldexplorer.core.SeedParser;
import gg.wkd.worldexplorer.core.SeedResolutionState;
import gg.wkd.worldexplorer.core.ViewMode;
import gg.wkd.worldexplorer.core.WorldContext;
import gg.wkd.worldexplorer.core.WorldExplorerUrlBuilder;
import gg.wkd.worldexplorer.core.WorldHash;
import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.file.Path;
import java.util.OptionalLong;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

/**
 * Shared client controller invoked by Fabric, NeoForge, and Forge platform entrypoints.
 */
public final class WorldExplorerClient {
    private static Path configFile;
    private static ModConfig config = ModConfig.defaults();
    private static final SeedResolutionState seedState = new SeedResolutionState();
    private static final CooldownGuard cooldown = new CooldownGuard(ModConstants.DEFAULT_COOLDOWN_MS);
    private static KeyMapping openKey;

    private static final Queue<Consumer<Minecraft>> nextTick = new ConcurrentLinkedQueue<Consumer<Minecraft>>();

    private static PendingAction pendingAction;
    private static boolean wasInWorld = false;
    private static WeakReference<Object> lastConnection = new WeakReference<Object>(null);

    private WorldExplorerClient() {
    }

    public static void init(Path configDirectory) {
        configFile = configDirectory.resolve(ModConstants.CLIENT_CONFIG_FILE);
        config = ModConfig.load(configFile);
    }

    public static ModConfig getConfig() {
        return config;
    }

    public static void saveConfig() {
        if (configFile == null) {
            return;
        }
        try {
            config.save(configFile);
        } catch (IOException ignored) {
            // Avoid crashing client if config directory is read-only.
        }
    }

    public static KeyMapping getOrCreateOpenKey() {
        if (openKey == null) {
            openKey = McCompat.createOpenKeyMapping();
        }
        return openKey;
    }

    public static SeedResolutionState getSeedState() {
        return seedState;
    }

    /** Runs the action at the end of the next tick spent in a world. */
    public static void runNextTick(Consumer<Minecraft> action) {
        nextTick.add(action);
    }

    /**
     * A server network moves the player to another world over the same connection. Remember such
     * addresses: from 26.4 on nothing else tells their worlds apart.
     */
    private static void noteServerNetwork(Minecraft mc) {
        if (mc.getSingleplayerServer() != null || mc.getConnection() == null) {
            return;
        }
        Object connection = mc.getConnection().getConnection();
        if (connection != null && connection == lastConnection.get()
                && config.markServerNetwork(WorldContextCollector.resolveServerKey(mc))) {
            saveConfig();
        }
        lastConnection = new WeakReference<Object>(connection);
    }

    public static void onClientTick(Minecraft mc) {
        if (mc == null) {
            return;
        }

        boolean inWorld = mc.level != null && mc.player != null;
        if (!inWorld) {
            if (wasInWorld) {
                wasInWorld = false;
                nextTick.clear();
                pendingAction = null;
                seedState.resetSession();
                cooldown.reset();
            }
            return;
        }
        if (!wasInWorld) {
            wasInWorld = true;
            noteServerNetwork(mc);
        }

        for (Consumer<Minecraft> action = nextTick.poll(); action != null; action = nextTick.poll()) {
            action.accept(mc);
        }

        // Check whether an in-flight /seed probe timed out.
        if (seedState.pollProbeTimeout(ModConstants.SEED_PROBE_TIMEOUT_MS)) {
            PendingAction timedOut = pendingAction;
            pendingAction = null;
            if (timedOut != null) {
                WorldContext ctx = WorldContextCollector.collect(mc);
                if (ctx != null) {
                    openModal(mc, ctx, timedOut.viewModeOverride, false);
                }
            }
        }

        if (openKey != null) {
            while (openKey.consumeClick()) {
                if (McCompat.currentScreen(mc) != null) {
                    continue;
                }
                if (!cooldown.tryAcquire()) {
                    continue;
                }
                TriggerMode mode = McCompat.hasShiftDown(mc) ? TriggerMode.COPY : TriggerMode.OPEN;
                trigger(mc, mode, null, false);
            }
        }
    }

    public static void onServerSeedSync(Minecraft mc, long seed, WorldType worldType) {
        String serverKey = WorldContextCollector.resolveServerKey(mc);
        seedState.onServerSyncedSeed(serverKey, McCompat.getWorldHash(mc), seed, worldType);
        PendingAction pending = pendingAction;
        if (pending != null) {
            pendingAction = null;
            mc.execute(() -> trigger(mc, pending.mode, pending.viewModeOverride, true));
        }
    }

    /**
     * Handles incoming game/system chat messages for /seed probing.
     *
     * @return true if this message should be suppressed (only when triggered by our own /seed probe).
     */
    public static boolean onIncomingGameMessage(Minecraft mc, Component message) {
        if (mc == null || mc.level == null || mc.player == null) {
            return false;
        }

        boolean awaiting = seedState.isAwaitingProbeResponse();
        OptionalLong extracted = McCompat.extractSeedFromComponent(message, awaiting);
        if (extracted.isPresent()) {
            long seed = extracted.getAsLong();
            String serverKey = WorldContextCollector.resolveServerKey(mc);
            Long worldHash = McCompat.getWorldHash(mc);
            seedState.enterWorld(serverKey, worldHash);
            seedState.onSeedCommandSuccess(seed);

            // Save only what is surely this world's seed; a plain chat line may be about something else.
            if (serverKey != null && (McCompat.isSeedAnswer(message) || WorldHash.matches(worldHash, seed))) {
                saveSeedAnswer(serverKey, worldHash, seed);
            }

            if (awaiting) {
                PendingAction pending = pendingAction;
                pendingAction = null;
                if (pending != null) {
                    mc.execute(() -> trigger(mc, pending.mode, pending.viewModeOverride, true));
                }
                return true;
            }
            return false;
        }

        if (awaiting && McCompat.isSeedCommandFailure(message)) {
            seedState.onSeedCommandDenied();
            PendingAction pending = pendingAction;
            pendingAction = null;
            if (pending != null) {
                mc.execute(() -> {
                    WorldContext ctx = WorldContextCollector.collect(mc);
                    if (ctx != null) {
                        openModal(mc, ctx, pending.viewModeOverride, false);
                    }
                });
            }
            return true;
        }

        return false;
    }

    /** Replaces an older saved seed; the world type isn't in the answer, so the one already set stays. */
    private static void saveSeedAnswer(String serverKey, Long worldHash, long seed) {
        ModConfig.FoundSeed saved = config.findServerSeed(serverKey, worldHash);
        if (saved != null && saved.entry.getSeed() == seed) {
            return;
        }
        WorldType worldType = saved != null ? saved.entry.getWorldType() : WorldType.DEFAULT;
        config.putServerSeed(serverKey, worldHash, seed, worldType, false);
        saveConfig();
    }

    public static void trigger(Minecraft mc, TriggerMode mode, ViewMode viewModeOverride, boolean skipProbe) {
        WorldContext ctx = WorldContextCollector.collect(mc);
        if (ctx == null) {
            return;
        }

        SeedResolutionState.ResolvedSeed resolved = seedState.resolve(ctx, config);

        // Try /seed once per session on multiplayer servers if enabled.
        if (!resolved.isKnown() && !ctx.isSingleplayer() && !skipProbe && seedState.canAutoProbe(config)) {
            if (startSeedProbe(mc, mode, viewModeOverride)) {
                return;
            }
        }

        // Never open a world link without a known seed; ask the player instead.
        if (!resolved.isKnown()) {
            openModal(mc, ctx, viewModeOverride, false);
            return;
        }

        // Show notice and Overworld fallback for modded dimensions.
        if (!ctx.isSupportedDimension()) {
            McCompat.sendActionBar(mc, McCompat.translatable("message." + ModConstants.MOD_ID + ".unsupported_dim_toast"));
            openModal(mc, ctx, viewModeOverride, false);
            return;
        }

        // On a server with several worlds, let the player check that the saved seed is for this one.
        if (resolved.isUncertain()) {
            openModal(mc, ctx, viewModeOverride, false);
            return;
        }

        ViewMode effectiveViewMode = viewModeOverride != null ? viewModeOverride : config.getViewMode();
        String url = buildUrl(ctx, resolved.getSeed(), resolved.getWorldType(), effectiveViewMode, false);

        if (mode == TriggerMode.COPY) {
            copyUrlWithFeedback(mc, ctx, url);
            return;
        }

        if (mode == TriggerMode.OPEN && config.getOpenBehavior() == OpenBehavior.DIRECT && viewModeOverride == null) {
            openContextUrlInBrowser(mc, ctx, url, false);
            return;
        }

        openModal(mc, ctx, viewModeOverride, false);
    }

    public static boolean startSeedProbe(Minecraft mc, TriggerMode mode, ViewMode viewModeOverride) {
        if (!McCompat.sendSeedCommand(mc)) {
            return false;
        }
        seedState.markProbeStarted();
        pendingAction = new PendingAction(mode, viewModeOverride);
        McCompat.sendActionBar(mc, McCompat.translatable("message." + ModConstants.MOD_ID + ".probing_seed"));
        return true;
    }

    public static void openModal(Minecraft mc, WorldContext ctx, ViewMode viewModeOverride, boolean forceEditSeed) {
        SeedResolutionState.ResolvedSeed resolved = seedState.resolve(ctx, config);
        McCompat.setScreen(mc, new WorldExplorerScreen(ctx, resolved, viewModeOverride, forceEditSeed));
    }

    public static void openConfigScreen(Minecraft mc, net.minecraft.client.gui.screens.Screen parent) {
        McCompat.setScreen(mc, new WorldExplorerConfigScreen(parent));
    }

    public static String buildUrl(
            WorldContext ctx,
            long seed,
            WorldType worldType,
            ViewMode viewMode,
            boolean fallbackToOverworld
    ) {
        return WorldExplorerUrlBuilder.buildContextUrl(new WorldExplorerUrlBuilder.UrlBuildRequest(
                config.getBaseUrl(),
                ctx,
                seed,
                worldType,
                viewMode != null ? viewMode : config.getViewMode(),
                config.getDefaultZoom2d(),
                config.getDefaultDistance3d(),
                fallbackToOverworld
        ));
    }

    public static String buildBareUrl() {
        return WorldExplorerUrlBuilder.buildBareUrl(config.getBaseUrl());
    }

    public static void openContextUrlInBrowser(Minecraft mc, WorldContext ctx, String url, boolean fallbackToOverworld) {
        Component toast = fallbackToOverworld
                ? McCompat.translatable("message." + ModConstants.MOD_ID + ".opened_overworld")
                : McCompat.translatable(
                        "message." + ModConstants.MOD_ID + (ctx.isCustomWorld() ? ".opened_custom" : ".opened"),
                        ctx.getDimension().getDisplayName(),
                        ctx.getBlockX(),
                        ctx.getBlockZ()
                );
        openUriInBrowser(mc, url, toast);
    }

    public static void openBareUrlInBrowser(Minecraft mc) {
        openUriInBrowser(
                mc,
                buildBareUrl(),
                McCompat.translatable("message." + ModConstants.MOD_ID + ".opened_bare")
        );
    }

    public static void copyUrlWithFeedback(Minecraft mc, WorldContext ctx, String url) {
        McCompat.setClipboard(mc, url);
        McCompat.sendActionBar(mc, McCompat.translatable(
                "message." + ModConstants.MOD_ID + (ctx.isCustomWorld() ? ".copied_custom" : ".copied")));
    }

    private static void openUriInBrowser(Minecraft mc, String url, Component successToast) {
        if (mc.isLocalServer() && config.isAutoPauseSingleplayer() && McCompat.currentScreen(mc) == null) {
            mc.pauseGame(false);
        }
        try {
            McCompat.openUri(url);
            McCompat.sendActionBar(mc, successToast);
        } catch (Throwable ignored) {
            McCompat.setClipboard(mc, url);
            McCompat.sendActionBar(mc, McCompat.translatable("message." + ModConstants.MOD_ID + ".open_failed"));
        }
    }

    public static Component saveManualServerSeed(Minecraft mc, String rawSeed, WorldType worldType) {
        WorldContext ctx = WorldContextCollector.collect(mc);
        if (ctx == null) {
            return McCompat.translatable("message." + ModConstants.MOD_ID + ".not_in_world");
        }
        if (ctx.isSingleplayer()) {
            return McCompat.translatable("message." + ModConstants.MOD_ID + ".seed_singleplayer_only_mp");
        }
        OptionalLong parsed = SeedParser.parse(rawSeed);
        if (!parsed.isPresent()) {
            return McCompat.translatable("screen." + ModConstants.MOD_ID + ".invalid_seed");
        }
        long seed = parsed.getAsLong();
        WorldType wt = worldType != null ? worldType : WorldType.DEFAULT;
        useTypedSeed(ctx, seed, wt, true);
        return McCompat.translatable("message." + ModConstants.MOD_ID + ".seed_saved", Long.toString(seed), wt.getDisplayName());
    }

    /** Uses a seed the player entered or confirmed from now on, and saves it if asked to. */
    public static void useTypedSeed(WorldContext ctx, long seed, WorldType worldType, boolean save) {
        if (save && ctx.getServerKey() != null) {
            config.putServerSeed(ctx.getServerKey(), ctx.getWorldHash(), seed, worldType, true);
            saveConfig();
        }
        seedState.enterWorld(ctx.getServerKey(), ctx.getWorldHash());
        seedState.onTypedSeed(seed, worldType);
    }

    public static boolean hasSavedServerSeed(Minecraft mc) {
        return config.findServerSeed(WorldContextCollector.resolveServerKey(mc), McCompat.getWorldHash(mc)) != null;
    }

    public static Component clearManualServerSeed(Minecraft mc) {
        WorldContext ctx = WorldContextCollector.collect(mc);
        if (ctx == null || ctx.isSingleplayer() || ctx.getServerKey() == null) {
            return McCompat.translatable("message." + ModConstants.MOD_ID + ".seed_singleplayer_only_mp");
        }
        boolean removed = config.removeServerSeed(ctx.getServerKey(), ctx.getWorldHash());
        if (removed) {
            saveConfig();
        }
        seedState.enterWorld(ctx.getServerKey(), ctx.getWorldHash());
        seedState.clearPlayerSeeds();
        return removed
                ? McCompat.translatable("message." + ModConstants.MOD_ID + ".seed_cleared")
                : McCompat.translatable("message." + ModConstants.MOD_ID + ".seed_none_saved");
    }

    public enum TriggerMode {
        OPEN,
        COPY,
        MODAL
    }

    private static final class PendingAction {
        final TriggerMode mode;
        final ViewMode viewModeOverride;

        PendingAction(TriggerMode mode, ViewMode viewModeOverride) {
            this.mode = mode;
            this.viewModeOverride = viewModeOverride;
        }
    }
}
