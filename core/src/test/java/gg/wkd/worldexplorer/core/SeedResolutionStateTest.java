package gg.wkd.worldexplorer.core;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class SeedResolutionStateTest {

    @Test
    void followsSeedPriorityOrder() {
        AtomicLong clock = new AtomicLong(1000L);
        SeedResolutionState state = new SeedResolutionState(clock::get);
        ModConfig config = ModConfig.defaults();

        WorldContext spCtx = new WorldContext(
                "1.21.1", DimensionType.OVERWORLD, "minecraft:overworld",
                0, 64, 0, 0f, true, null, 111L, WorldType.LARGE_BIOMES
        );
        SeedResolutionState.ResolvedSeed spRes = state.resolve(spCtx, config);
        assertTrue(spRes.isKnown());
        assertEquals(SeedResolutionState.SeedSource.SINGLEPLAYER, spRes.getSource());
        assertEquals(111L, spRes.getSeed());
        assertEquals(WorldType.LARGE_BIOMES, spRes.getWorldType());

        WorldContext mpCtx = new WorldContext(
                "1.21.1", DimensionType.OVERWORLD, "minecraft:overworld",
                0, 64, 0, 0f, false, "smp.example.com", null, null
        );
        assertFalse(state.resolve(mpCtx, config).isKnown());

        state.onSeedCommandSuccess(444L);
        assertEquals(SeedResolutionState.SeedSource.SEED_COMMAND, state.resolve(mpCtx, config).getSource());
        assertEquals(444L, state.resolve(mpCtx, config).getSeed());

        config.putServerSeed("smp.example.com", null, 333L, WorldType.LARGE_BIOMES, false);
        SeedResolutionState.ResolvedSeed cachedRes = state.resolve(mpCtx, config);
        assertEquals(SeedResolutionState.SeedSource.SAVED_CACHE, cachedRes.getSource());
        assertEquals(333L, cachedRes.getSeed());
        assertEquals(WorldType.LARGE_BIOMES, cachedRes.getWorldType());

        state.onServerSyncedSeed("smp.example.com", null, 222L, WorldType.DEFAULT);
        SeedResolutionState.ResolvedSeed syncRes = state.resolve(mpCtx, config);
        assertEquals(SeedResolutionState.SeedSource.SERVER_SYNC, syncRes.getSource());
        assertEquals(222L, syncRes.getSeed());

        // What the player typed comes first, with its world type, saved or not.
        config.putServerSeed("smp.example.com", null, 555L, WorldType.LARGE_BIOMES, true);
        assertEquals(555L, state.resolve(mpCtx, config).getSeed());
        state.onTypedSeed(666L, WorldType.LARGE_BIOMES);
        for (int press = 0; press < 2; press++) {
            SeedResolutionState.ResolvedSeed typed = state.resolve(mpCtx, config);
            assertEquals(SeedResolutionState.SeedSource.TYPED, typed.getSource());
            assertEquals(666L, typed.getSeed());
            assertEquals(WorldType.LARGE_BIOMES, typed.getWorldType());
        }
    }

    @Test
    void newSeedAnswerReplacesATypedSeedAndClearingKeepsTheSharedOne() {
        SeedResolutionState state = new SeedResolutionState();
        ModConfig config = ModConfig.defaults();
        WorldContext ctx = onServer("smp.example.com", null);
        state.resolve(ctx, config);
        state.onTypedSeed(1L, WorldType.LARGE_BIOMES);
        state.onSeedCommandSuccess(1L);
        assertEquals(WorldType.LARGE_BIOMES, state.resolve(ctx, config).getWorldType());
        state.onSeedCommandSuccess(2L);
        assertEquals(2L, state.resolve(ctx, config).getSeed());

        state.onServerSyncedSeed("smp.example.com", null, 3L, WorldType.DEFAULT);
        state.onTypedSeed(4L, WorldType.DEFAULT);
        state.clearPlayerSeeds();
        assertEquals(3L, state.resolve(ctx, config).getSeed());
        assertTrue(state.canAutoProbe(config));
    }

    @Test
    void worldsOfANetworkKeepTheirOwnSeeds() {
        SeedResolutionState state = new SeedResolutionState();
        ModConfig config = ModConfig.defaults();
        WorldContext survival = onServer("net.example", WorldHash.of(1L));
        WorldContext creative = onServer("net.example", WorldHash.of(2L));
        state.onServerSyncedSeed("net.example", WorldHash.of(1L), 1L, WorldType.DEFAULT);
        assertEquals(1L, state.resolve(survival, config).getSeed());
        assertFalse(state.resolve(creative, config).isKnown());
        assertTrue(state.canAutoProbe(config));
        state.markProbeStarted();
        assertEquals(1L, state.resolve(survival, config).getSeed());
        // The answer that was on its way was about the other world.
        assertFalse(state.isAwaitingProbeResponse());

        // 26.4 and later: a saved seed on a network is offered, not trusted, until the player confirms it.
        config.putServerSeed("net.example", null, 9L, WorldType.DEFAULT, true);
        config.markServerNetwork("net.example");
        WorldContext unknown = onServer("net.example", null);
        assertTrue(state.resolve(unknown, config).isUncertain());
        state.onTypedSeed(9L, WorldType.DEFAULT);
        assertFalse(state.resolve(unknown, config).isUncertain());
    }

    @Test
    void sharedSeedSurvivesAnAddressLearnedLater() {
        SeedResolutionState state = new SeedResolutionState();
        state.onServerSyncedSeed(null, null, 7L, WorldType.DEFAULT);
        assertEquals(7L, state.resolve(onServer("smp.example.com", null), ModConfig.defaults()).getSeed());
        assertFalse(state.resolve(onServer("other.example.com", null), ModConfig.defaults()).isKnown());
    }

    @Test
    void worldHashMatchesTheGame() {
        // From BiomeManager.obfuscateSeed of Minecraft 1.21.1.
        assertEquals(8794265229978523055L, WorldHash.of(0L));
        assertEquals(4501129595916095452L, WorldHash.of(-1234567890123456789L));
        assertFalse(WorldHash.matches(null, 0L));
    }

    private static WorldContext onServer(String address, Long worldHash) {
        return new WorldContext(
                "1.21.1", DimensionType.OVERWORLD, "minecraft:overworld",
                0, 64, 0, 0f, false, address, null, null, worldHash, false
        );
    }

    @Test
    void probeTimeoutMarksDeniedForSessionAndResetsOnServerSwitch() {
        AtomicLong clock = new AtomicLong(5000L);
        SeedResolutionState state = new SeedResolutionState(clock::get);
        ModConfig config = ModConfig.defaults();

        state.enterWorld("server-a.net", null);
        assertTrue(state.canAutoProbe(config));
        state.markProbeStarted();
        assertFalse(state.canAutoProbe(config));

        clock.addAndGet(500L);
        assertFalse(state.pollProbeTimeout(ModConstants.SEED_PROBE_TIMEOUT_MS));

        clock.addAndGet(1200L);
        assertTrue(state.pollProbeTimeout(ModConstants.SEED_PROBE_TIMEOUT_MS));
        assertTrue(state.isSeedCommandDenied());
        assertFalse(state.canAutoProbe(config));

        // Switching servers resets probe memory
        state.enterWorld("server-b.net", null);
        assertFalse(state.isSeedCommandDenied());
        assertTrue(state.canAutoProbe(config));
    }

    @Test
    void cooldownGuardDebouncesDoubleTaps() {
        AtomicLong clock = new AtomicLong(1000L);
        CooldownGuard guard = new CooldownGuard(1500L, clock::get);

        assertTrue(guard.tryAcquire());
        assertFalse(guard.tryAcquire());
        clock.addAndGet(1499L);
        assertFalse(guard.tryAcquire());
        clock.addAndGet(1L);
        assertTrue(guard.tryAcquire());
    }
}
