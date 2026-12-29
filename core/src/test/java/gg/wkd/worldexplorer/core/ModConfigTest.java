package gg.wkd.worldexplorer.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
        config.putServerSeed("Play.Example.Net:25565", -998877665544L, WorldType.LARGE_BIOMES);
        config.save(file);

        ModConfig reloaded = ModConfig.load(file);
        assertEquals(OpenBehavior.DIRECT, reloaded.getOpenBehavior());
        assertEquals(ViewMode.VIEW_2D, reloaded.getViewMode());
        assertEquals(1.25, reloaded.getDefaultZoom2d(), 1e-6);
        assertEquals(240.0, reloaded.getDefaultDistance3d(), 1e-6);

        ModConfig.SavedServerSeed saved = reloaded.getServerSeed("play.example.net:25565");
        assertNotNull(saved);
        assertEquals(-998877665544L, saved.getSeed());
        assertEquals(WorldType.LARGE_BIOMES, saved.getWorldType());
    }

    @Test
    void serverConfigDefaultsToOptInFalse(@TempDir Path tempDir) {
        Path file = tempDir.resolve(ModConstants.SERVER_CONFIG_FILE);
        ServerConfig created = ServerConfig.loadOrCreate(file);
        assertFalse(created.isShareSeed());
        assertFalse(created.isOpOnly());
    }
}
