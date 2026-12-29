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

        config.putServerSeed("smp.example.com", 333L, WorldType.LARGE_BIOMES);
        SeedResolutionState.ResolvedSeed cachedRes = state.resolve(mpCtx, config);
        assertEquals(SeedResolutionState.SeedSource.SAVED_CACHE, cachedRes.getSource());
        assertEquals(333L, cachedRes.getSeed());
        assertEquals(WorldType.LARGE_BIOMES, cachedRes.getWorldType());

        state.onServerSyncedSeed("smp.example.com", 222L, WorldType.DEFAULT);
        SeedResolutionState.ResolvedSeed syncRes = state.resolve(mpCtx, config);
        assertEquals(SeedResolutionState.SeedSource.SERVER_SYNC, syncRes.getSource());
        assertEquals(222L, syncRes.getSeed());
        assertEquals(WorldType.DEFAULT, syncRes.getWorldType());
    }

    @Test
    void probeTimeoutMarksDeniedForSessionAndResetsOnServerSwitch() {
        AtomicLong clock = new AtomicLong(5000L);
        SeedResolutionState state = new SeedResolutionState(clock::get);
        ModConfig config = ModConfig.defaults();

        state.ensureServerKey("server-a.net");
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
        state.ensureServerKey("server-b.net");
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
