package gg.wkd.worldexplorer.client;

import gg.wkd.worldexplorer.common.WorldTypeDetector;
import gg.wkd.worldexplorer.core.DimensionType;
import gg.wkd.worldexplorer.core.WorldContext;
import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;

/**
 * Captures the player's current Minecraft world state into an immutable core WorldContext.
 */
public final class WorldContextCollector {
    private WorldContextCollector() {
    }

    public static WorldContext collect(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null) {
            return null;
        }

        LocalPlayer player = mc.player;
        String mcVersion = McCompat.getMcVersionString();
        String rawDim = McCompat.getDimensionId(player);
        DimensionType dim = DimensionType.fromIdentifier(rawDim);

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        float yaw = McCompat.getPlayerYRot(player);

        IntegratedServer integrated = mc.getSingleplayerServer();
        if (integrated != null) {
            Long seed = null;
            WorldType worldType = WorldType.DEFAULT;
            boolean custom = false;
            try {
                seed = integrated.overworld().getSeed();
                worldType = McCompat.detectIntegratedWorldType(integrated);
                custom = WorldTypeDetector.isCustom(integrated.overworld());
            } catch (Throwable ignored) {
                // Keep null seed if integrated server is still shutting down.
            }
            return new WorldContext(
                    mcVersion, dim, rawDim,
                    x, y, z, yaw,
                    true, null, seed, worldType,
                    null, custom
            );
        }

        String serverKey = resolveServerKey(mc);
        return new WorldContext(
                mcVersion, dim, rawDim,
                x, y, z, yaw,
                false, serverKey, null, null,
                McCompat.getWorldHash(mc), McCompat.hasModdedBiomes(mc)
        );
    }

    public static String resolveServerKey(Minecraft mc) {
        if (mc == null) {
            return null;
        }
        ServerData data = mc.getCurrentServer();
        if (data != null) {
            if (data.ip != null && !data.ip.trim().isEmpty()) {
                return WorldContext.normalizeServerKey(data.ip);
            }
            if (data.name != null && !data.name.trim().isEmpty()) {
                return WorldContext.normalizeServerKey("server:" + data.name);
            }
        }
        if (mc.getConnection() != null && mc.getConnection().getConnection() != null) {
            Object addr = mc.getConnection().getConnection().getRemoteAddress();
            if (addr != null) {
                return WorldContext.normalizeServerKey(addr.toString());
            }
        }
        return null;
    }
}
