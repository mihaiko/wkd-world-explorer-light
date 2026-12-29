package gg.wkd.worldexplorer.platform.fabric;

import gg.wkd.worldexplorer.server.WorldExplorerServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

//? if >=1.20.5 {
import gg.wkd.worldexplorer.network.SeedSyncPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//?} else if >=1.16.5 {
/*import gg.wkd.worldexplorer.common.ModIds;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.WorldType;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
*///?}

public final class WorldExplorerFabricMain implements ModInitializer {
    @Override
    public void onInitialize() {
        WorldExplorerServer.init(FabricLoader.getInstance().getConfigDir());

        //? if >=26.1 {
        PayloadTypeRegistry.clientboundPlay().register(SeedSyncPayload.TYPE, SeedSyncPayload.STREAM_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!WorldExplorerServer.shouldShareWith(handler.player)) {
                return;
            }
            if (!ServerPlayNetworking.canSend(handler.player, SeedSyncPayload.TYPE)) {
                return;
            }
            WorldExplorerServer.SeedSyncData data = WorldExplorerServer.collectServerSeed(server);
            if (data != null) {
                ServerPlayNetworking.send(handler.player, SeedSyncPayload.of(data.seed, data.worldType));
            }
        });
        //?} else if >=1.20.5 {
        /*PayloadTypeRegistry.playS2C().register(SeedSyncPayload.TYPE, SeedSyncPayload.STREAM_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!WorldExplorerServer.shouldShareWith(handler.player)) {
                return;
            }
            if (!ServerPlayNetworking.canSend(handler.player, SeedSyncPayload.TYPE)) {
                return;
            }
            WorldExplorerServer.SeedSyncData data = WorldExplorerServer.collectServerSeed(server);
            if (data != null) {
                ServerPlayNetworking.send(handler.player, SeedSyncPayload.of(data.seed, data.worldType));
            }
        });
        *///?} else if >=1.16.5 {
        /*ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!WorldExplorerServer.shouldShareWith(handler.player)) {
                return;
            }
            if (!ServerPlayNetworking.canSend(handler.player, ModIds.id(ModConstants.NETWORK_CHANNEL_PATH))) {
                return;
            }
            WorldExplorerServer.SeedSyncData data = WorldExplorerServer.collectServerSeed(server);
            if (data != null) {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeLong(data.seed);
                buf.writeBoolean(data.worldType == WorldType.LARGE_BIOMES);
                ServerPlayNetworking.send(handler.player, ModIds.id(ModConstants.NETWORK_CHANNEL_PATH), buf);
            }
        });
        *///?}
    }
}
