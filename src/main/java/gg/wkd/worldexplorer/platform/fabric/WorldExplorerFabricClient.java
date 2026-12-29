package gg.wkd.worldexplorer.platform.fabric;

import gg.wkd.worldexplorer.client.WorldExplorerClient;
import gg.wkd.worldexplorer.client.WorldExplorerCommands;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

//? if >=26.1 {
import gg.wkd.worldexplorer.network.SeedSyncPayload;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//?} else if >=1.20.5 {
/*import gg.wkd.worldexplorer.network.SeedSyncPayload;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
*///?} else if >=1.19.3 {
/*import gg.wkd.worldexplorer.common.ModIds;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.WorldType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
*///?} else if >=1.19 {
/*import gg.wkd.worldexplorer.common.ModIds;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.WorldType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
*///?} else if >=1.16.5 {
/*import gg.wkd.worldexplorer.common.ModIds;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.WorldType;
import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
*///?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}

public final class WorldExplorerFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WorldExplorerClient.init(FabricLoader.getInstance().getConfigDir());

        //? if >=26.1 {
        KeyMappingHelper.registerKeyMapping(WorldExplorerClient.getOrCreateOpenKey());
        //?} else {
        /*KeyBindingHelper.registerKeyBinding(WorldExplorerClient.getOrCreateOpenKey());
        *///?}

        ClientTickEvents.END_CLIENT_TICK.register(WorldExplorerClient::onClientTick);

        //? if >=1.19.3 {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                WorldExplorerCommands.register(dispatcher)
        );
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) ->
                !WorldExplorerClient.onIncomingGameMessage(Minecraft.getInstance(), message)
        );
        //?} else if >=1.19 {
        /*ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                WorldExplorerCommands.register(dispatcher)
        );
        *///?} else if >=1.16.5 {
        /*WorldExplorerCommands.register(ClientCommandManager.DISPATCHER);
        *///?}

        //? if >=1.20.5 {
        ClientPlayNetworking.registerGlobalReceiver(SeedSyncPayload.TYPE, (payload, context) ->
                WorldExplorerClient.onServerSeedSync(Minecraft.getInstance(), payload.seed(), payload.worldType())
        );
        //?} else if >=1.16.5 {
        /*ClientPlayNetworking.registerGlobalReceiver(
                ModIds.id(ModConstants.NETWORK_CHANNEL_PATH),
                (client, handler, buf, responseSender) -> {
                    long seed = buf.readLong();
                    boolean largeBiomes = buf.readBoolean();
                    // This runs on the network thread, before the player has joined: wait for the game to catch up.
                    client.execute(() -> WorldExplorerClient.onServerSeedSync(
                            client, seed, largeBiomes ? WorldType.LARGE_BIOMES : WorldType.DEFAULT));
                }
        );
        *///?}
    }
}
