package gg.wkd.worldexplorer.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ModConfigTest {

    @Test
    void clientConfigPersistsPreferencesAndPerServerSeeds(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve(ModConstants.CLIENT_CONFIG_FILE);

        ModConfig config = ModConfig.defaults();
        assertEquals(OpenBehavior.CONFIRM, config.getOpenBehavior());
        assertEquals("Confirmation Dialog", config.getOpenBehavior().getDisplayName());
        assertEquals(ViewMode.VIEW_3D, config.getViewMode());
        assertEquals(ViewMode.VIEW_3D, ViewMode.fromId("auto"));
        assertEquals(60.0, config.getDefaultDistance3d(), 1e-6);
        assertTrue(config.isAutoPauseSingleplayer());
        assertTrue(config.isAutoProbeSeedCommand());

        config.setOpenBehavior(OpenBehavior.DIRECT);
        config.setViewMode(ViewMode.VIEW_2D);
        config.setDefaultZoom2d(1.25);
        config.setDefaultDistance3d(240.0);
        config.putServerSeed("Play.Example.Net:25565", null, -998877665544L, WorldType.LARGE_BIOMES, true);
        config.save(file);

        ModConfig reloaded = ModConfig.load(file);
        assertEquals(OpenBehavior.DIRECT, reloaded.getOpenBehavior());
        assertEquals(ViewMode.VIEW_2D, reloaded.getViewMode());
        assertEquals(1.25, reloaded.getDefaultZoom2d(), 1e-6);
        assertEquals(240.0, reloaded.getDefaultDistance3d(), 1e-6);

        ModConfig.FoundSeed found = reloaded.findServerSeed("play.example.net:25565", null);
        assertNotNull(found);
        assertFalse(found.uncertain);
        ModConfig.SavedServerSeed saved = found.entry;
        assertEquals(-998877665544L, saved.getSeed());
        assertEquals(WorldType.LARGE_BIOMES, saved.getWorldType());
    }

    @Test
    void savedSeedsAreKeptPerWorldOfAServer() {
        ModConfig config = ModConfig.defaults();
        config.putServerSeed("net.example", WorldHash.of(1L), 1L, WorldType.DEFAULT, true);
        config.putServerSeed("net.example", WorldHash.of(2L), 2L, WorldType.LARGE_BIOMES, true);

        assertEquals(1L, config.findServerSeed("net.example", WorldHash.of(1L)).entry.getSeed());
        assertEquals(2L, config.findServerSeed("net.example", WorldHash.of(2L)).entry.getSeed());
        assertFalse(config.findServerSeed("net.example", WorldHash.of(2L)).uncertain);
        // A third world on the same address: no seed rather than a wrong one.
        assertNull(config.findServerSeed("net.example", WorldHash.of(3L)));
        // Without a fingerprint (26.4 and later) it can only guess, and says so.
        assertTrue(config.findServerSeed("net.example", null).uncertain);

        assertTrue(config.removeServerSeed("net.example", WorldHash.of(1L)));
        assertNull(config.findServerSeed("net.example", WorldHash.of(1L)));
        assertNotNull(config.findServerSeed("net.example", WorldHash.of(2L)));
        assertFalse(config.removeServerSeed("net.example", WorldHash.of(1L)));
    }

    @Test
    void seedsSavedByAddressAreUsedOnlyWhereTheyFit() {
        ModConfig config = ModConfig.defaults();
        config.putServerSeed("smp.example", null, 7L, WorldType.DEFAULT, true);
        assertEquals(7L, config.findServerSeed("smp.example", WorldHash.of(7L)).entry.getSeed());
        assertNull(config.findServerSeed("smp.example", WorldHash.of(8L)));
        assertFalse(config.findServerSeed("smp.example", null).uncertain);
        assertTrue(config.markServerNetwork("SMP.example"));
        assertFalse(config.markServerNetwork("smp.example"));
        assertTrue(config.findServerSeed("smp.example", null).uncertain);

        // A server that sends a made-up fingerprint still finds the seed typed under it.
        config.putServerSeed("masked.example", 12345L, 9L, WorldType.DEFAULT, true);
        assertEquals(9L, config.findServerSeed("masked.example", 12345L).entry.getSeed());
        assertNull(config.findServerSeed("masked.example", 54321L));
    }

    @Test
    void readsTheFirstReleasesSettingsFile(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve(ModConstants.CLIENT_CONFIG_FILE);
        Files.write(file, ("{\"openBehavior\":\"direct\",\"viewMode\":\"2d\",\"serverSeeds\":"
                + "{\"smp.example\":{\"seed\":7,\"worldType\":\"large-biomes\"}}}").getBytes(StandardCharsets.UTF_8));
        ModConfig config = ModConfig.load(file);
        assertEquals(OpenBehavior.DIRECT, config.getOpenBehavior());
        assertEquals(WorldType.LARGE_BIOMES, config.findServerSeed("smp.example", null).entry.getWorldType());
        assertFalse(config.isServerNetwork("smp.example"));
    }

    @Test
    void unreadableSettingsAreKeptAside(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve(ModConstants.CLIENT_CONFIG_FILE);
        ModConfig config = ModConfig.defaults();
        config.putServerSeed("smp.example", null, 7L, WorldType.DEFAULT, true);
        config.save(file);
        String good = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);

        String[] damaged = {
                good.replace("\"viewMode\": \"3d\",", "\"viewMode\": \"3d\""),
                good.substring(0, good.length() / 2),
                good.replace("\"defaultZoom2d\": 0.5", "\"defaultZoom2d\": \"0,5\"")
        };
        for (int i = 0; i < damaged.length; i++) {
            assertNotEquals(good, damaged[i]);
            Files.write(file, damaged[i].getBytes(StandardCharsets.UTF_8));
            ModConfig loaded = ModConfig.load(file);
            assertEquals(0, loaded.getSavedServerCount());
            loaded.save(file);
            Path backup = tempDir.resolve(ModConstants.CLIENT_CONFIG_FILE + ".unreadable" + (i == 0 ? "" : "-" + (i + 1)));
            assertEquals(damaged[i], new String(Files.readAllBytes(backup), StandardCharsets.UTF_8));
        }
        assertFalse(Files.exists(tempDir.resolve(ModConstants.CLIENT_CONFIG_FILE + ".tmp")));
    }

    @Test
    void serverConfigDefaultsToOptInFalse(@TempDir Path tempDir) {
        Path file = tempDir.resolve(ModConstants.SERVER_CONFIG_FILE);
        ServerConfig created = ServerConfig.loadOrCreate(file);
        assertFalse(created.isShareSeed());
        assertFalse(created.isOpOnly());
    }
}
