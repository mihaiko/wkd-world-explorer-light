package gg.wkd.worldexplorer.server;

import gg.wkd.worldexplorer.common.WorldTypeDetector;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.ServerConfig;
import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

/**
 * Optional server-side seed sync controller.
 * Strictly opt-in: shareSeed defaults to false in config/wkd-world-explorer-light-server.json.
 */
public final class WorldExplorerServer {
    private static ServerConfig config = ServerConfig.defaults();

    private WorldExplorerServer() {
    }

    public static void init(Path configDirectory) {
        if (configDirectory != null) {
            config = ServerConfig.loadOrCreate(configDirectory.resolve(ModConstants.SERVER_CONFIG_FILE));
        }
    }

    public static ServerConfig getConfig() {
        return config;
    }

    public static boolean shouldShareWith(ServerPlayer player) {
        if (player == null || !config.isShareSeed()) {
            return false;
        }
        if (config.isOpOnly()) {
            //? if >=1.21.11 {
            return player.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
            //?} else {
            /*return player.hasPermissions(2);
            *///?}
        }
        return true;
    }

    public static SeedSyncData collectServerSeed(MinecraftServer server) {
        if (server == null) {
            return null;
        }
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            return null;
        }
        return new SeedSyncData(overworld.getSeed(), WorldTypeDetector.detect(overworld));
    }

    public static final class SeedSyncData {
        public final long seed;
        public final WorldType worldType;

        public SeedSyncData(long seed, WorldType worldType) {
            this.seed = seed;
            this.worldType = worldType != null ? worldType : WorldType.DEFAULT;
        }
    }
}
